package com.js.anipull

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

// 2.0-dev2.34 ENGINE — Server 11 (new, gated by the race).
// AniVault (anivault.tv): a genuine hard-sub backup leg,
// 1080p only, ~296 MB (verified live 2026-12-16, height by
// ffprobe). Resolve is SLOW — the episode POST took ~11-20 s —
// so the race only includes this server in hard-sub/smallest
// modes; the resolver just carries honest timeouts (25 s POST,
// 30 s deadline) and fails cleanly when they fire. Flow: search
// by title (AniList ID matched off the cover URL), open the
// watch page to mint the playback cookie + grant, POST for the
// episode tracks. Track "sub" is hard-subbed (no captions),
// "ssub" soft, "dub" dubbed. Playlists/segments are AES-128
// HLS needing Origin+Referer https://strm.cx (403 without);
// HlsDownloader handles the keys. Master BANDWIDTH is nominal
// and carries no RESOLUTION, so height is the verified 1080
// and size is estimated by sampling segments, Server 9 style.
// No episode-list endpoint is verified, so loadEpisodes fails
// honestly — resolveEpisode (media-index list) is the path.

internal class AniVaultEpisodeSource : BaseEpisodeSource(
    serverNumber = 11,
    serverDescription = ServerRegistry.description(11),
    sourceName = "AniVault",
) {
    companion object {
        private const val BASE = "https://anivault.tv"
        private const val PLAYER_ORIGIN = "https://strm.cx"

        // Search hit per AniList ID (or normalized title),
        // shared across instances: the search is the cheap step
        // but races repeat it for every quality/audio warm.
        private val hitCache = ConcurrentHashMap<String, SearchHit>()
    }

    private data class SearchHit(val id: String, val watchCode: String)

    // One attempt, bounded — same reasoning as Server 9, except
    // the episode POST gets its long budget via the params.
    private suspend fun fetch(
        url: String,
        headers: Map<String, String> = emptyMap(),
        method: String = "GET",
        body: ByteArray? = null,
        timeoutMs: Int = 8_000,
        totalDeadlineMs: Int = 10_000,
    ): HttpResponse = withContext(Dispatchers.IO) {
        EngineHttp.requestWithRetry(
            url,
            method = method,
            headers = headers,
            body = body,
            timeoutMs = timeoutMs,
            followRedirects = true,
            maxAttempts = 1,
            totalDeadlineMs = totalDeadlineMs,
        )
    }

    private suspend fun findHit(title: ApiTitle, anilistId: Long?): SearchHit? {
        val cacheKey = anilistId?.toString() ?: normalize(title.title)
        hitCache[cacheKey]?.let { return it }
        val q = URLEncoder.encode(title.title, "UTF-8").replace("+", "%20")
        paceFor("anivault-search", 200)
        val resp = fetch("$BASE/api/search?keyword=$q", headers = mapOf("Accept" to "application/json"))
        if (resp.code != 200) return null
        val results = runCatching { JSONArray(resp.text) }.getOrNull() ?: return null
        data class Candidate(val hit: SearchHit, val cover: String, val titles: List<String>)
        val candidates = mutableListOf<Candidate>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
            val watchCode = obj.optString("watchCode").takeIf { it.isNotBlank() } ?: continue
            val titles = listOf(obj.optString("name"), obj.optString("romanizedName"))
                .filter { it.isNotBlank() }
            candidates += Candidate(SearchHit(id, watchCode), obj.optString("cover"), titles)
        }
        // AniList cover URLs embed the ID as bx{id}-… — an exact
        // identity match beats any title guess.
        var picked: SearchHit? = null
        if (anilistId != null) {
            picked = candidates.firstOrNull {
                it.cover.contains("bx$anilistId-") || it.cover.contains("/$anilistId-")
            }?.hit
        }
        if (picked == null) {
            val want = normalize(title.title)
            var bestScore = Int.MAX_VALUE
            for (candidate in candidates) {
                if (candidate.titles.isEmpty()) continue
                val s = candidate.titles.minOf { score(normalize(it), want) }
                if (s < bestScore) {
                    bestScore = s
                    picked = candidate.hit
                }
            }
            if (bestScore >= 3) picked = null
        }
        picked?.let { hitCache[cacheKey] = it }
        return picked
    }

    override suspend fun loadEpisodes(title: ApiTitle, anilistId: Long?): EpisodeResult =
        EpisodeResult.Failed("Episode list comes from the main list on this server.")

    override suspend fun resolveDownload(episode: EpisodeInfo, quality: String): ResolvedLink =
        ResolvedLink.Failed("This episode can't be resolved on this server.")

    override suspend fun resolveEpisode(
        title: ApiTitle,
        anilistId: Long?,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        return try {
            val hit = findHit(title, anilistId)
                ?: return ResolvedLink.Failed("No matching title on this server for \"${title.title}\".")
            resolveHit(hit, number, audio, quality)
        } catch (e: Exception) {
            ResolvedLink.Failed(friendlyDownloadError(e))
        }
    }

    private suspend fun resolveHit(
        hit: SearchHit,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        val watchUrl = "$BASE/watch/${hit.watchCode}/ep-$number"
        paceFor("anivault-watch", 200)
        val watch = fetch(watchUrl)
        if (watch.code != 200) {
            return ResolvedLink.Failed("No stream found for this episode on this server.")
        }
        val grant = Regex("""playbackGrant:"([^"]+)"""").find(watch.text)
            ?.groupValues?.getOrNull(1)
            ?: return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
        val cookie = watch.setCookies()
            .map { it.substringBefore(";").trim() }
            .filter { it.isNotBlank() }
            .joinToString("; ")
        val headers = mutableMapOf(
            "X-Playback-Grant" to grant,
            "Origin" to BASE,
            "Referer" to watchUrl,
            "Content-Type" to "application/json",
            "Accept" to "application/json",
        )
        if (cookie.isNotBlank()) headers["Cookie"] = cookie
        paceFor("anivault-episode", 200)
        // The slow step (~11-20 s live): long honest budget, the
        // race decides whether this server is worth waiting for.
        val resp = fetch(
            "$BASE/api/titles/${hit.id}/episodes/$number",
            headers = headers,
            method = "POST",
            body = "{}".toByteArray(Charsets.UTF_8),
            timeoutMs = 25_000,
            totalDeadlineMs = 30_000,
        )
        if (resp.code != 200) {
            DownloadLogs.log("RESOLVE", "Server 11 (AniVault): episode POST HTTP ${resp.code}")
            return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
        }
        val root = runCatching { JSONObject(resp.text) }.getOrNull()
            ?: return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
        val tracks = root.optJSONArray("tracks")
            ?: return ResolvedLink.Failed("No stream found for this episode on this server.")
        val dub = audioCode(audio) == "eng"
        // Dub wants the dub track; sub wants hard-sub first,
        // soft as the honest fallback.
        val wanted = if (dub) listOf("dub") else listOf("sub", "ssub")
        var pickedTrack: String? = null
        var stream: JSONObject? = null
        for (name in wanted) {
            for (i in 0 until tracks.length()) {
                val track = tracks.optJSONObject(i) ?: continue
                if (track.optString("track") != name) continue
                val first = track.optJSONArray("streams")?.optJSONObject(0)
                if (first != null && first.optString("url").isNotBlank()) {
                    pickedTrack = name
                    stream = first
                    break
                }
            }
            if (stream != null) break
        }
        if (pickedTrack == null || stream == null) {
            return ResolvedLink.Failed(
                if (dub) "No dubbed version on this server."
                else "No stream found for this episode on this server.",
            )
        }
        val url = stream.optString("url")
        val hardSubbed = pickedTrack == "sub"
        val subtitles = if (hardSubbed) emptyList() else mapCaptions(stream)
        val size = estimateSize(url)
        DownloadLogs.log(
            "RESOLVE",
            "Server 11 (AniVault): $pickedTrack extracted — offered 1080p " +
                "(asked ${qualityHeight(quality)}p), hardsub=$hardSubbed, subs=${subtitles.size}, " +
                "size=${size?.let { formatSizeBytes(it, true) } ?: "unknown"}",
        )
        return ResolvedLink.Hls(
            masterPlaylistUrl = url,
            subtitles = subtitles,
            referer = "$PLAYER_ORIGIN/",
            origin = PLAYER_ORIGIN,
            actualQuality = 1080,
            estimatedSizeBytes = size,
            sizeIsEstimate = size != null,
            masterHasNoVariants = false,
            hardSubbed = hardSubbed,
        )
    }

    // English caption only — the embedder's gate is English,
    // and extra tracks only slow the finish. The URL ends in
    // .jpeg (disguised); kept as-is, the downloader sniffs the
    // content rather than trusting the extension.
    private fun mapCaptions(stream: JSONObject): List<SubtitleTrack> {
        val captions = stream.optJSONArray("captions") ?: return emptyList()
        for (i in 0 until captions.length()) {
            val caption = captions.optJSONObject(i) ?: continue
            val language = caption.optString("language")
            val label = caption.optString("label")
            val isEnglish = language.startsWith("en", ignoreCase = true) ||
                label.startsWith("English", ignoreCase = true)
            if (!isEnglish) continue
            val src = caption.optString("src").takeIf { it.isNotBlank() } ?: continue
            return listOf(SubtitleTrack(language = "en", url = src, label = "English"))
        }
        return emptyList()
    }

    // Master BANDWIDTH is nominal, so size comes from sampling
    // segments (Server 9's estimatePlaylistSize, copied small).
    // Playlists and segments need the strm Origin+Referer.
    // Any failure leaves size unknown — never a guessed number.
    private suspend fun estimateSize(masterUrl: String): Long? {
        return try {
            val headers = mapOf("Referer" to "$PLAYER_ORIGIN/", "Origin" to PLAYER_ORIGIN)
            paceFor("anivault-playlist", 100)
            val masterResp = fetch(masterUrl, headers = headers)
            if (masterResp.code != 200 || !masterResp.text.trimStart().startsWith("#EXTM3U")) {
                return null
            }
            var mediaText = masterResp.text
            var mediaUrl = masterUrl
            if (!mediaText.lineSequence().any { it.trim().startsWith("#EXTINF:") }) {
                val variantUri = mediaText.lineSequence().map { it.trim() }
                    .firstOrNull { it.isNotEmpty() && !it.startsWith("#") } ?: return null
                mediaUrl = resolveUrl(masterUrl, variantUri)
                val variantResp = fetch(mediaUrl, headers = headers)
                if (variantResp.code != 200) return null
                mediaText = variantResp.text
            }
            estimatePlaylistSize(mediaText, mediaUrl, headers)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun estimatePlaylistSize(
        mediaText: String,
        mediaUrl: String,
        headers: Map<String, String>,
    ): Long? {
        val durations = mutableListOf<Double>()
        val segmentUris = mutableListOf<String>()
        var pendingDuration: Double? = null
        for (line in mediaText.lineSequence()) {
            val trimmed = line.trim()
            when {
                trimmed.startsWith("#EXTINF:") ->
                    pendingDuration = trimmed.removePrefix("#EXTINF:").substringBefore(",").toDoubleOrNull()
                trimmed.isNotEmpty() && !trimmed.startsWith("#") -> {
                    segmentUris += trimmed
                    durations += pendingDuration ?: 0.0
                    pendingDuration = null
                }
            }
        }
        val totalDuration = durations.sum()
        if (segmentUris.isEmpty() || totalDuration <= 0) return null
        val n = segmentUris.size
        val sampleIdx = sortedSetOf(0, n / 2, n - 1)
        var sampledBytes = 0L
        var sampledDuration = 0.0
        for (idx in sampleIdx) {
            if (durations[idx] <= 0) continue
            val size = segmentSize(resolveUrl(mediaUrl, segmentUris[idx]), headers) ?: continue
            sampledBytes += size
            sampledDuration += durations[idx]
        }
        if (sampledBytes <= 0 || sampledDuration <= 0) return null
        return (sampledBytes.toDouble() / sampledDuration * totalDuration).toLong()
            .takeIf { it > 0 }
    }

    private suspend fun segmentSize(url: String, headers: Map<String, String>): Long? {
        return try {
            paceFor("anivault-segment", 100)
            val head = fetch(url, headers = headers, method = "HEAD")
            val length = head.header("Content-Length")?.toLongOrNull()
            if (head.code in 200..299 && length != null && length > 0) return length
            val ranged = fetch(url, headers = headers + ("Range" to "bytes=0-0"))
            val total = ranged.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
            if (total != null && total > 0) total else null
        } catch (_: Exception) {
            null
        }
    }
}
