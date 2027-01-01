package com.js.anipull

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.util.Collections
import java.util.concurrent.atomic.AtomicLong
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest

// ---- 1.9-dev5.0: in-app updater ---------------------------------------
// Sideloaded app, so Play's in-app update API can't update it —
// this is a self-built mini-updater (AnymeX-style sheet, Nuvio
// channel picker), with no new server, account or dependency:
// a public version JSON on anipull.vercel.app (the repo is public
// now, so no token is baked into the APK anywhere), per channel:
//   { "versionCode": 42, "versionName": "1.9",
//     "apkUrl": "https://github.com/JSxtrme/AniPull-App/releases/download/v1.9/anipull-1.9.apk",
//     "sha256": "<hex, optional>",
//     "features": ["..."], "fixes": ["..."] }
// Only versionCode > installed counts (no downgrade, dev builds
// never offered to Stable users even though their versionCodes
// are higher than stable 1.8's). NO silent auto-update: the final
// step is always Android's own "Do you want to update this app?"
// dialog, and the user taps Update there.
// If updates.json doesn't exist yet (or has no entry for the
// channel), the check honestly reports "no update" — nothing is
// faked, and JS tests the real flow against the next published
// build.

// 1.9-dev5.4: the version JSON moved from the website repo to
// the app repo itself, so one push to dev/1.9 carries both the
// code and the update entry — no second repo, no Vercel redeploy
// wait. Primary source is the raw file on dev/1.9; the old Vercel
// URL is kept ONLY as a fallback while 5.3-and-earlier builds
// (which fetch Vercel only) are still in use. 5.4+ fetches raw
// first and falls back to Vercel if raw fails or 404s.
const val UPDATE_JSON_URL = "https://raw.githubusercontent.com/JSxtrme/AniPull-App/dev/1.9/updates.json"
const val UPDATE_JSON_URL_LEGACY = "https://anipull.vercel.app/updates.json"

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sha256: String?,
    val features: List<String>,
    val fixes: List<String>,
)

sealed class UpdateCheckResult {
    object UpToDate : UpdateCheckResult()
    class Available(val info: UpdateInfo) : UpdateCheckResult()
    object NoNetwork : UpdateCheckResult()
    class Failed(val message: String) : UpdateCheckResult()
}

fun installedVersionCode(context: Context): Int = try {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode.toInt()
    else @Suppress("DEPRECATION") info.versionCode
} catch (_: Exception) { 0 }

fun installedVersionName(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
} catch (_: Exception) { "" }

/** Update channel. Default follows the downloaded build type on
 *  first launch (pref not yet set): "-dev" in the versionName ->
 *  Dev, clean versionName (1.8 / 1.9 / 2.0) -> Stable. Sticky
 *  after that unless changed in About — so a dev user updating
 *  to stable via the updater stays on the Dev track. */
fun updateChannel(context: Context): String {
    val prefs = context.getSharedPreferences("anipull_settings", Context.MODE_PRIVATE)
    return prefs.getString("update_channel", null) ?: if ("-dev" in installedVersionName(context)) "dev" else "stable"
}

fun setUpdateChannel(context: Context, channel: String) {
    context.getSharedPreferences("anipull_settings", Context.MODE_PRIVATE).edit().putString("update_channel", channel).apply()
}

/** Fetches the version JSON from one URL. Ok(text) on HTTP
 *  200, NotFound on 404, ServerError on any other code,
 *  NetworkError when the request itself fails. */
private sealed interface FetchResult {
    class Ok(val text: String) : FetchResult
    object NotFound : FetchResult
    class ServerError(val code: Int) : FetchResult
    object NetworkError : FetchResult
}

private fun fetchUpdateJson(url: String): FetchResult {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        when (val code = conn.responseCode) {
            200 -> FetchResult.Ok(conn.inputStream.bufferedReader().use { it.readText() })
            404 -> FetchResult.NotFound
            else -> FetchResult.ServerError(code)
        }
    } catch (_: UnknownHostException) {
        FetchResult.NetworkError
    } catch (_: IOException) {
        FetchResult.NetworkError
    } catch (_: Exception) {
        FetchResult.ServerError(-1)
    } finally {
        conn?.disconnect()
    }
}

/** Parses one fetched version JSON for the given channel. */
private fun parseUpdateJson(text: String, channel: String, context: Context): UpdateCheckResult {
    val root = JSONObject(text)
    if (!root.has(channel)) return UpdateCheckResult.UpToDate
    val obj = root.getJSONObject(channel)
    val versionCode = obj.optInt("versionCode", 0)
    if (versionCode <= 0 || versionCode <= installedVersionCode(context)) return UpdateCheckResult.UpToDate
    val apkUrl = obj.optString("apkUrl", "")
    if (apkUrl.isBlank()) return UpdateCheckResult.UpToDate
    fun strList(key: String): List<String> {
        val arr = obj.optJSONArray(key) ?: return emptyList()
        return List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
    }
    var features = strList("features")
    var fixes = strList("fixes")
    if (features.isEmpty() && fixes.isEmpty()) features = strList("changelog")
    return UpdateCheckResult.Available(
        UpdateInfo(
            versionCode = versionCode,
            versionName = obj.optString("versionName", ""),
            apkUrl = apkUrl,
            sha256 = obj.optString("sha256", null)?.takeIf { it.isNotBlank() },
            features = features,
            fixes = fixes,
        )
    )
}

suspend fun checkForUpdate(context: Context, channel: String = updateChannel(context)): UpdateCheckResult = withContext(Dispatchers.IO) {
    try {
        // 1.9-dev5.4: try the app-repo raw JSON first, fall back
        // to the Vercel copy if raw fails or 404s. A 404 on BOTH
        // means the JSON isn't published yet (no update to offer).
        // Any other non-200 is a server problem, not "up to date".
        when (val primary = fetchUpdateJson(UPDATE_JSON_URL)) {
            is FetchResult.Ok -> return@withContext parseUpdateJson(primary.text, channel, context)
            is FetchResult.ServerError -> {
                when (val legacy = fetchUpdateJson(UPDATE_JSON_URL_LEGACY)) {
                    is FetchResult.Ok -> return@withContext parseUpdateJson(legacy.text, channel, context)
                    is FetchResult.NotFound -> return@withContext UpdateCheckResult.UpToDate
                    is FetchResult.ServerError -> return@withContext UpdateCheckResult.Failed("Server returned HTTP ${primary.code}")
                    is FetchResult.NetworkError -> return@withContext UpdateCheckResult.NoNetwork
                }
            }
            is FetchResult.NotFound -> {
                when (val legacy = fetchUpdateJson(UPDATE_JSON_URL_LEGACY)) {
                    is FetchResult.Ok -> return@withContext parseUpdateJson(legacy.text, channel, context)
                    is FetchResult.NotFound -> return@withContext UpdateCheckResult.UpToDate
                    is FetchResult.ServerError -> return@withContext UpdateCheckResult.Failed("Server returned HTTP ${legacy.code}")
                    is FetchResult.NetworkError -> return@withContext UpdateCheckResult.NoNetwork
                }
            }
            is FetchResult.NetworkError -> {
                when (val legacy = fetchUpdateJson(UPDATE_JSON_URL_LEGACY)) {
                    is FetchResult.Ok -> return@withContext parseUpdateJson(legacy.text, channel, context)
                    else -> return@withContext UpdateCheckResult.NoNetwork
                }
            }
        }
    } catch (_: UnknownHostException) { UpdateCheckResult.NoNetwork }
    catch (_: IOException) { UpdateCheckResult.NoNetwork }
    catch (e: Exception) { UpdateCheckResult.Failed(e.message ?: "Check failed") }
}

// ---- 2.0-dev2.34: parallel chunks + sheet-proof state ------------
// JS's update download crawled: one connection to GitHub's
// release-assets host throttles (~1.9 MB/s measured) even on a
// fast line, and Range requests ARE supported there (206
// verified), so the APK now downloads in 4 parallel range
// chunks when the server allows it. And the download state
// used to live in UpdateSheet's composition — dismissing the
// sheet orphaned the download with no progress anywhere, and
// reopening forced a re-check + restart from scratch. State
// now lives in UpdateDownloader (process-wide, StateFlow —
// the same pattern as DownloadEngine.jobs), the work runs in
// an application scope that survives sheet dismissal, and
// reopening the sheet just reattaches to the live state.

sealed class UpdateDownloadState {
    object Idle : UpdateDownloadState()
    /** phase = honest connection label ("Contacting GitHub…" /
     *  "Redirecting to download server…" / "Starting download…"
     *  / "Retrying…") shown until bytes flow; totalBytes = -1
     *  while unknown. */
    data class Downloading(
        val info: UpdateInfo,
        val phase: String,
        val bytesDone: Long,
        val totalBytes: Long,
    ) : UpdateDownloadState() {
        val progress: Float
            get() = if (totalBytes > 0) (bytesDone.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
    }
    data class Verifying(val info: UpdateInfo) : UpdateDownloadState()
    data class Ready(val info: UpdateInfo, val file: File) : UpdateDownloadState()
    data class Failed(val info: UpdateInfo, val message: String) : UpdateDownloadState()
}

object UpdateDownloader {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val state: StateFlow<UpdateDownloadState> = _state.asStateFlow()

    private var job: Job? = null
    private var lastContext: Context? = null
    // Bumped on every start/cancel so a superseded run can
    // never publish state or delete the new run's file.
    private var generation = 0
    // Live connections, so cancel() can unblock reads stuck in
    // a socket read (coroutine cancellation alone can't).
    private val activeConns = Collections.synchronizedSet(mutableSetOf<HttpURLConnection>())

    /** Starts downloading [info]'s APK, or does nothing if that
     *  exact version is already downloading / verifying / ready
     *  (the caller just observes [state]). A different version
     *  supersedes whatever was running. Safe to call from any
     *  thread; the download outlives the calling sheet. */
    @Synchronized
    fun start(context: Context, info: UpdateInfo) {
        val current = _state.value
        val sameVersion = when (current) {
            is UpdateDownloadState.Downloading -> current.info.versionCode == info.versionCode
            is UpdateDownloadState.Verifying -> current.info.versionCode == info.versionCode
            is UpdateDownloadState.Ready -> current.info.versionCode == info.versionCode && current.file.exists()
            else -> false
        }
        if (sameVersion) return
        val previous = cancelLocked()
        val gen = ++generation
        val appContext = context.applicationContext
        lastContext = appContext
        _state.value = UpdateDownloadState.Downloading(info, "Contacting GitHub…", 0L, -1L)
        job = scope.launch {
            // Let a superseded run fully stop writing before
            // this one touches the same output file.
            previous?.join()
            run(appContext, info, gen)
        }
    }

    /** Cancels the running download (if any), deletes the
     *  partial file and returns to Idle. A Ready file is kept —
     *  it is SHA-verified and reusable (usableDownloadedUpdate). */
    @Synchronized
    fun cancel() {
        if (_state.value is UpdateDownloadState.Ready) return
        val old = cancelLocked()
        val gen = ++generation
        _state.value = UpdateDownloadState.Idle
        // Delete the partial file once the run has actually
        // stopped writing — unless a newer run has since
        // taken over the same file (generation moved on).
        old?.invokeOnCompletion {
            synchronized(this) {
                if (gen == generation) lastContext?.let { downloadedUpdateFile(it).delete() }
            }
        }
    }

    /** Clears a Failed (or Ready) state back to Idle, e.g. when
     *  the sheet is dismissed after an error. No-op while a
     *  download is running. Never deletes files. */
    @Synchronized
    fun reset() {
        val s = _state.value
        if (s is UpdateDownloadState.Failed || s is UpdateDownloadState.Ready) {
            _state.value = UpdateDownloadState.Idle
        }
    }

    /** Cancels the current run, returning its job so the
     *  caller can wait for it to stop writing. */
    private fun cancelLocked(): Job? {
        val old = job ?: return null
        job = null
        // Disconnect first: chunk reads block in socket IO and
        // only notice cancellation between reads.
        synchronized(activeConns) { activeConns.forEach { runCatching { it.disconnect() } } }
        old.cancel()
        return old
    }

    private fun publish(gen: Int, state: UpdateDownloadState) {
        synchronized(this) { if (gen == generation) _state.value = state }
    }

    private suspend fun run(context: Context, info: UpdateInfo, gen: Int) {
        val out = downloadedUpdateFile(context)
        try {
            File(context.cacheDir, "updates").apply { mkdirs() }
            // Attempt 1: parallel chunks when ranges work.
            // Attempt 2 (only on a transient IO failure, as
            // before): plain single connection from scratch.
            var lastError: Exception? = null
            repeat(2) { attempt ->
                try {
                    val ok = downloadOnce(context, info, out, gen, allowParallel = attempt == 0)
                    if (!ok) {
                        // HTTP error or SHA mismatch: retrying the
                        // same URL would fail the same way.
                        out.delete()
                        publish(gen, UpdateDownloadState.Failed(info, "Download failed — check your connection and try again."))
                        return
                    }
                    publish(gen, UpdateDownloadState.Ready(info, out))
                    return
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    out.delete()
                    if (attempt == 0) {
                        publish(gen, UpdateDownloadState.Downloading(info, "Retrying…", 0L, -1L))
                    }
                }
            }
            publish(gen, UpdateDownloadState.Failed(info, "Download failed — check your connection and try again."))
        } catch (e: CancellationException) {
            // Cancelled or superseded: remove the partial file
            // only if no newer run owns it now.
            synchronized(this) { if (gen == generation) out.delete() }
            throw e
        }
    }

    /** One attempt. Returns false on HTTP error / SHA mismatch
     *  (no retry), throws on IO failure (caller retries once,
     *  single-connection). Redirects are followed manually
     *  (max 5) so the phase can say "Redirecting…" instead of
     *  the UI sitting on one word while HttpURLConnection
     *  silently hops hosts — the github.com link 302s to
     *  release-assets.githubusercontent.com, and that hop is
     *  the slowest part of the whole update (~1 s of GitHub
     *  server time minting the signed URL, measured
     *  2026-11-11). The download prefers the URL pre-resolved
     *  when the sheet opened (see resolveApkAssetUrl). */
    private suspend fun downloadOnce(
        context: Context,
        info: UpdateInfo,
        out: File,
        gen: Int,
        allowParallel: Boolean,
    ): Boolean {
        val startUrl = cachedResolvedApkUrl(info.apkUrl) ?: info.apkUrl
        publish(
            gen,
            UpdateDownloadState.Downloading(
                info,
                if (startUrl == info.apkUrl) "Contacting GitHub…" else "Connecting to download server…",
                0L, -1L,
            ),
        )
        // 2.0-dev2.34: probe with a 1-byte Range GET. 206 +
        // Content-Range gives the total size and proves ranges
        // work; a 200 means ranges are ignored and this very
        // connection already streams the whole file, so it
        // becomes the single-connection download directly —
        // no wasted request either way.
        val probe = openFollowingRedirects(info, gen, startUrl, range = "bytes=0-0")
            ?: return false
        val total: Long
        when (probe.responseCode) {
            206 -> {
                total = probe.getHeaderField("Content-Range")
                    ?.substringAfter('/', "")?.toLongOrNull() ?: -1L
                // The probe already followed the redirect —
                // chunks go straight to the final asset host
                // instead of re-minting a signed URL each.
                val finalUrl = probe.url.toString()
                probe.disconnect()
                activeConns.remove(probe)
                if (total <= 0) return false
                if (allowParallel && total > PARALLEL_MIN_BYTES) {
                    downloadParallel(info, out, gen, finalUrl, total)
                } else {
                    val conn = openFollowingRedirects(info, gen, finalUrl, range = null)
                        ?: return false
                    try {
                        if (conn.responseCode != 200) return false
                        downloadSingle(info, out, gen, conn, total)
                    } finally {
                        conn.disconnect(); activeConns.remove(conn)
                    }
                }
            }
            200 -> {
                total = probe.contentLengthLong
                try {
                    downloadSingle(info, out, gen, probe, total)
                } finally {
                    probe.disconnect(); activeConns.remove(probe)
                }
            }
            else -> {
                probe.disconnect(); activeConns.remove(probe)
                return false
            }
        }
        // Verify the finished file exactly as before: SHA-256
        // from the JSON when present, mismatch deletes + fails.
        // (Parallel chunks can't digest while writing, so this
        // is one pass over the file for both paths.)
        publish(gen, UpdateDownloadState.Verifying(info))
        if (info.sha256 != null) {
            val hex = sha256Of(out)
            if (hex == null || !hex.equals(info.sha256, ignoreCase = true)) {
                out.delete()
                return false
            }
        }
        return out.exists() && out.length() > 0
    }

    /** Opens [startUrl] (optionally with a Range header),
     *  following redirects manually. Returns the final
     *  connection (registered for cancel), or null on a bad
     *  redirect chain. Throws on IO failure. The signed asset
     *  URL is never logged. */
    private fun openFollowingRedirects(
        info: UpdateInfo,
        gen: Int,
        startUrl: String,
        range: String?,
    ): HttpURLConnection? {
        var url = URL(startUrl)
        var redirects = 0
        while (true) {
            val conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 10000
                readTimeout = 30000
                setRequestProperty("User-Agent", "Anipull-Android")
                if (range != null) setRequestProperty("Range", range)
            }
            activeConns.add(conn)
            try {
                val code = conn.responseCode
                if (code in 301..308) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    activeConns.remove(conn)
                    if (location.isNullOrBlank() || redirects >= 5) return null
                    // Only name the redirect before bytes flow —
                    // a chunk retry re-following it must not
                    // reset the visible progress to zero.
                    val s = _state.value
                    if (s !is UpdateDownloadState.Downloading || s.bytesDone == 0L) {
                        publish(gen, UpdateDownloadState.Downloading(info, "Redirecting to download server…", 0L, -1L))
                    }
                    url = URL(url, location)
                    redirects++
                    continue
                }
                return conn
            } catch (e: Exception) {
                conn.disconnect()
                activeConns.remove(conn)
                throw e
            }
        }
    }

    /** Single-connection download from an already-open 200
     *  connection (the pre-2.34 path, and the fallback when
     *  ranges are unsupported or the file is small). */
    private suspend fun downloadSingle(
        info: UpdateInfo,
        out: File,
        gen: Int,
        conn: HttpURLConnection,
        total: Long,
    ) {
        publish(gen, UpdateDownloadState.Downloading(info, "Starting download…", 0L, total))
        var downloaded = 0L
        var lastEmit = 0L
        conn.inputStream.use { input ->
            FileOutputStream(out).use { output ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val n = input.read(buf)
                    if (n <= 0) break
                    output.write(buf, 0, n)
                    downloaded += n
                    if (downloaded - lastEmit >= 256 * 1024 || downloaded == total) {
                        lastEmit = downloaded
                        publish(gen, UpdateDownloadState.Downloading(info, "Downloading…", downloaded, total))
                    }
                }
            }
        }
        if (total > 0 && downloaded != total) throw IOException("Short download: $downloaded/$total")
        publish(gen, UpdateDownloadState.Downloading(info, "Downloading…", downloaded, total))
    }

    /** 2.0-dev2.34: 4 parallel range chunks, each writing at
     *  its own offset in the output file, each retrying up to
     *  3 times resuming from the bytes it already wrote. One
     *  throttled connection was the whole bottleneck; four
     *  finish in roughly a quarter of the time on the same
     *  line. Any chunk ultimately failing throws, and the
     *  caller falls back to one single-connection attempt. */
    private suspend fun downloadParallel(
        info: UpdateInfo,
        out: File,
        gen: Int,
        startUrl: String,
        total: Long,
    ) {
        publish(gen, UpdateDownloadState.Downloading(info, "Starting download…", 0L, total))
        RandomAccessFile(out, "rw").use { it.setLength(total) }
        val bytesDone = AtomicLong(0)
        val lastEmit = AtomicLong(0)
        val chunkSize = (total + PARALLEL_CHUNKS - 1) / PARALLEL_CHUNKS
        coroutineScope {
            (0 until PARALLEL_CHUNKS).map { i ->
                async(Dispatchers.IO) {
                    val start = i * chunkSize
                    val end = minOf(start + chunkSize, total) - 1
                    if (start <= end) {
                        downloadChunk(info, gen, out, startUrl, start, end) { n ->
                            val done = bytesDone.addAndGet(n)
                            // Throttle state writes: 4 chunks x
                            // 64 KB reads would recompose the
                            // sheet hundreds of times a second.
                            val prev = lastEmit.get()
                            if (done - prev >= 256 * 1024 && lastEmit.compareAndSet(prev, done)) {
                                publish(gen, UpdateDownloadState.Downloading(info, "Downloading…", done, total))
                            }
                        }
                    }
                }
            }.awaitAll()
        }
        if (bytesDone.get() != total) throw IOException("Short download: ${bytesDone.get()}/$total")
        publish(gen, UpdateDownloadState.Downloading(info, "Downloading…", total, total))
    }

    /** One range chunk [start]..[end] (inclusive) with up to 3
     *  attempts; a retry resumes at start + bytes already
     *  written for this chunk, never re-downloading them. */
    private suspend fun downloadChunk(
        info: UpdateInfo,
        gen: Int,
        out: File,
        startUrl: String,
        start: Long,
        end: Long,
        onBytes: (Long) -> Unit,
    ) {
        var written = 0L
        var lastError: Exception? = null
        repeat(3) {
            try {
                val from = start + written
                val conn = openFollowingRedirects(info, gen, startUrl, range = "bytes=$from-$end")
                    ?: throw IOException("Chunk redirect failed")
                try {
                    // A 200 here means the server ignored the
                    // Range header — writing that body at an
                    // offset would corrupt the file. Fail the
                    // chunk; the caller falls back to single.
                    if (conn.responseCode != 206) throw IOException("Range not honoured: HTTP ${conn.responseCode}")
                    RandomAccessFile(out, "rw").use { raf ->
                        raf.seek(from)
                        conn.inputStream.use { input ->
                            val buf = ByteArray(64 * 1024)
                            while (written < end - start + 1) {
                                currentCoroutineContext().ensureActive()
                                val want = minOf(buf.size.toLong(), end - start + 1 - written).toInt()
                                val n = input.read(buf, 0, want)
                                if (n <= 0) break
                                raf.write(buf, 0, n)
                                written += n
                                onBytes(n.toLong())
                            }
                        }
                    }
                } finally {
                    conn.disconnect(); activeConns.remove(conn)
                }
                if (written == end - start + 1) return
                throw IOException("Chunk short: $written/${end - start + 1}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IOException("Chunk failed")
    }

    private const val PARALLEL_CHUNKS = 4
    private const val PARALLEL_MIN_BYTES = 4L * 1024 * 1024
}

/** Downloads the update APK to cacheDir/updates/, reporting
 *  progress. Kept for existing callers: it now just starts
 *  (or attaches to) the process-wide UpdateDownloader and
 *  mirrors its state into the callbacks, so dismissing the
 *  sheet no longer orphans anything — the download keeps
 *  running and a reopened sheet reattaches via
 *  UpdateDownloader.state. Returns the verified file, or
 *  null on failure. New UI should observe UpdateDownloader
 *  directly instead of using these callbacks. */
suspend fun downloadUpdate(
    context: Context,
    info: UpdateInfo,
    onPhase: (String) -> Unit = {},
    onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
): File? {
    UpdateDownloader.start(context, info)
    return coroutineScope {
        val forwarding = launch {
            UpdateDownloader.state.collect { s ->
                when (s) {
                    is UpdateDownloadState.Downloading -> {
                        onPhase(s.phase)
                        if (s.bytesDone > 0) onProgress(s.bytesDone, s.totalBytes)
                    }
                    is UpdateDownloadState.Verifying -> onPhase("Verifying…")
                    else -> {}
                }
            }
        }
        try {
            when (val terminal = UpdateDownloader.state.first {
                (it is UpdateDownloadState.Ready && it.info.versionCode == info.versionCode) ||
                    (it is UpdateDownloadState.Failed && it.info.versionCode == info.versionCode)
            }) {
                is UpdateDownloadState.Ready -> terminal.file
                else -> null
            }
        } finally {
            forwarding.cancel()
        }
    }
}

// ---- 2.0-dev2.12: pre-resolved asset URL --------------------------
// A github.com release link 302s to a signed
// release-assets.githubusercontent.com URL (~1 h expiry, ~1 s
// of GitHub server time to mint it). Resolving that redirect
// when the update sheet opens moves the slowest hop out of the
// Download tap's path: the tap then connects straight to the
// asset host. In-memory only, 30 min TTL (half the signed-URL
// life), keyed by the github.com URL. A stale or failed resolve
// just means the download falls back to the original link and
// follows the redirect live — never worse than before.
private var resolvedApkUrl: String? = null
private var resolvedApkUrlFor: String? = null
private var resolvedApkUrlAtMs: Long = 0L
private const val RESOLVED_APK_URL_TTL_MS = 30 * 60 * 1000L

private fun cachedResolvedApkUrl(apkUrl: String): String? {
    if (resolvedApkUrlFor != apkUrl) return null
    if (System.currentTimeMillis() - resolvedApkUrlAtMs > RESOLVED_APK_URL_TTL_MS) return null
    return resolvedApkUrl
}

/** Follows the github.com release redirect once (headers only,
 *  body never read) and returns the final asset URL, caching it.
 *  Null when the link doesn't redirect or the request fails —
 *  the caller then uses the original URL. */
suspend fun resolveApkAssetUrl(apkUrl: String): String? = withContext(Dispatchers.IO) {
    cachedResolvedApkUrl(apkUrl)?.let { return@withContext it }
    var conn: HttpURLConnection? = null
    try {
        conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 8000
            readTimeout = 8000
        }
        val code = conn.responseCode
        val location = conn.getHeaderField("Location")
        val resolved = if (code in 301..308 && !location.isNullOrBlank()) {
            URL(URL(apkUrl), location).toString()
        } else null
        if (resolved != null) {
            resolvedApkUrl = resolved
            resolvedApkUrlFor = apkUrl
            resolvedApkUrlAtMs = System.currentTimeMillis()
        }
        resolved
    } catch (_: Exception) {
        null
    } finally {
        conn?.disconnect()
    }
}

/** The single file a downloaded update APK lives in
 *  (cacheDir/updates/anipull-update.apk). One file, one
 *  version at a time — a new download overwrites it. */
fun downloadedUpdateFile(context: Context): File =
    File(File(context.cacheDir, "updates"), "anipull-update.apk")

/** SHA-256 hex of a file, or null if it can't be read. */
fun sha256Of(file: File): String? = try {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            digest.update(buf, 0, n)
        }
    }
    digest.digest().joinToString("") { "%02x".format(it) }
} catch (_: Exception) { null }

/** 1.9-dev5.2: is there already a downloaded APK on disk for
 *  THIS exact update (same version, SHA-256 matches the JSON)?
 *  Returns it if yes, null if no. This is what stops the
 *  updater downloading the same APK twice: after the
 *  permission screen, after a dismissed sheet, even after
 *  the app was killed while the user was in settings — the
 *  file is still there and still verified, so the next tap
 *  installs it instead of re-downloading it. Without a SHA
 *  in the JSON there is nothing to verify identity against,
 *  so no cross-session reuse (the in-sheet pending file,
 *  whose origin is known, is still reused — see
 *  UpdateSheet). A mismatched file is deleted, never
 *  installed. */
fun usableDownloadedUpdate(context: Context, info: UpdateInfo): File? {
    val expected = info.sha256 ?: return null
    val file = downloadedUpdateFile(context)
    if (!file.exists() || file.length() <= 0) return null
    return if (sha256Of(file)?.equals(expected, ignoreCase = true) == true) file
    else { file.delete(); null }
}

/** Fires Android's system install dialog for the downloaded APK
 *  (FileProvider + ACTION_VIEW). Returns true if the dialog was
 *  fired. Returns false if Anipull isn't allowed to install
 *  unknown apps yet — the caller should open the settings
 *  screen (openUnknownSourcesSettings) and tell the user to
 *  allow it, then retry. REQUEST_INSTALL_PACKAGES is declared
 *  in the manifest for this. */
fun installUpdate(context: Context, apk: File): Boolean {
    if (!context.packageManager.canRequestPackageInstalls()) return false
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    return true
}

/** Intent for the per-app "install unknown apps" screen.
 *  1.9-dev5.2: deliberately NO FLAG_ACTIVITY_NEW_TASK here —
 *  UpdateSheet launches it through an ActivityResultLauncher,
 *  and a NEW_TASK flag would break result delivery (the
 *  return callback would never fire). */
fun unknownSourcesIntent(context: Context): Intent =
    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
        data = Uri.parse("package:${context.packageName}")
    }

fun openUnknownSourcesSettings(context: Context) {
    context.startActivity(unknownSourcesIntent(context).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    })
}

// ---- Share ------------------------------------------------------------
// Plain Android share sheet, no account, no tracking.

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share"))
}

/** Locked share message (JS, 2026-11-06) — repo link, now public. */
const val SHARE_ANIPULL_MESSAGE =
    "Anipull — Download anime, no streaming, no tracking, upto 1080p, sub + dub. Check it out now\nhttps://github.com/JSxtrme/AniPull-App"

fun shareAnipull(context: Context) = shareText(context, SHARE_ANIPULL_MESSAGE)

/** dev2.43: share a title as poster image + prefilled text (name +
 * locked message). Reuses the poster disk cache
 * (cacheDir/posters/<url.hashCode>.jpg, loadPoster populates it on
 * miss) via the existing FileProvider — no new dependency, no size
 * cost. Falls back to text-only if the poster can't be fetched.
 * Note: some target apps ignore EXTRA_TEXT with an image stream;
 * that is the receiving app's choice, nothing more we can do. */
fun shareTitle(context: Context, title: ApiTitle) {
    val text = title.title + "\n" + SHARE_ANIPULL_MESSAGE
    val poster = title.poster
    if (poster.isNullOrBlank()) { shareText(context, text); return }
    CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
        val file = withContext(Dispatchers.IO) {
            val f = File(File(context.cacheDir, "posters"), "${poster.hashCode()}.jpg")
            if (!f.exists() || f.length() == 0L) loadPoster(poster, context)
            f.takeIf { it.exists() && it.length() > 0 }
        }
        if (file == null) { shareText(context, text); return@launch }
        try {
            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (_: Exception) {
            shareText(context, text)
        }
    }
}
