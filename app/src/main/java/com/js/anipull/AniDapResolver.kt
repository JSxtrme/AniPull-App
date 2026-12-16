package com.js.anipull

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

// 2.0-dev2.34 ENGINE — Server 4 (replaces ani.pm).
// AniDap (anidap.lol): open JSON API keyed by AniList ID, no
// Cloudflare/auth (verified live 2026-12-16). Every API call
// needs Referer https://anidap.lol/ — without it the detail
// endpoint answers 403. Of its provider legs only "nero" is
// used: yuki/zuna/sora duplicate servers already in the lineup,
// while nero is a single-variant 1080p HLS with subtitles
// BAKED IN (verified visually — hard-subbed, ~1.29 Mbps,
// ~170-220 MB, the smallest 1080p leg we have). The master is
// plain text (not encoded), segments are .jpg-disguised TS
// needing Referer https://animex.one/. BANDWIDTH proved sane
// here (unlike FlixCloud), so size = BANDWIDTH/8 x duration,
// no segment sampling. Coverage is title-dependent: nero can
// be absent for a title/audio — that fails honestly.
// Episode session encoding:
//   episodeSession = "anidap|<slug>|<number>", animeSession = slug.

internal class AniDapEpisodeSource : BaseEpisodeSource(
    serverNumber = 4,
    serverDescription = ServerRegistry.description(4),
    sourceName = "AniDap",
) {
    companion object {
        private const val BASE = "https://anidap.lol"
        private const val CHAD = "https://chad.anidap.lol"
        private const val API_REFERER = "https://anidap.lol/"
        private const val STREAM_REFERER = "https://animex.one/"

        // Slug per AniList ID, shared across instances: races
        // resolve the same title many times (quality x audio
        // warms) and the slug never changes within a session.
        private val slugCache = ConcurrentHashMap<Long, String>()
    }

    // One attempt, bounded — same reasoning as Server 9: the
    // race caps the resolve, retries blow the budget, a failed
    // fetch fails this server honestly.
    private suspend fun fetch(
        url: String,
        headers: Map<String, String> = mapOf("Referer" to API_REFERER),
    ): HttpResponse = withContext(Dispatchers.IO) {
        EngineHttp.requestWithRetry(
            url,
            headers = headers,
            timeoutMs = 8_000,
            followRedirects = true,
            maxAttempts = 1,
            totalDeadlineMs = 10_000,
        )
    }

    private data class SearchHit(val anilistId: Long?, val titles: List<String>)

    private suspend fun search(title: ApiTitle): List<SearchHit> {
        val q = URLEncoder.encode(title.title, "UTF-8").replace("+", "%20")
        paceFor("anidap-search", 200)
        val resp = fetch("$BASE/api/anime/search?q=$q")
        if (resp.code != 200) return emptyList()
        val root = runCatching { JSONObject(resp.text) }.getOrNull() ?: return emptyList()
        val results = root.optJSONArray("results") ?: return emptyList()
        val hits = mutableListOf<SearchHit>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val titles = mutableListOf<String>()
            val titlesObj = obj.optJSONObject("title")
            if (titlesObj != null) {
                for (key in listOf("romaji", "english", "userPreferred")) {
                    titlesObj.optString(key).takeIf { it.isNotBlank() }?.let { titles += it }
                }
            }
            hits += SearchHit(
                anilistId = obj.optString("id").toLongOrNull()?.takeIf { it > 0 },
                titles = titles,
            )
        }
        return hits
    }

    private fun pickHit(hits: List<SearchHit>, title: ApiTitle, anilistId: Long?): SearchHit? {
        if (anilistId != null) hits.firstOrNull { it.anilistId == anilistId }?.let { return it }
        val want = normalize(title.title)
        var best: SearchHit? = null
        var bestScore = Int.MAX_VALUE
        for (hit in hits) {
            if (hit.titles.isEmpty()) continue
            val s = hit.titles.minOf { score(normalize(it), want) }
            if (s < bestScore) {
                bestScore = s
                best = hit
            }
        }
        return if (bestScore >= 3) null else best
    }

    // AniList ID -> slug via the detail endpoint; title search
    // first when the ID is unknown. Null = no match on server.
    private suspend fun slugFor(title: ApiTitle, anilistId: Long?): String? {
        val id = anilistId ?: pickHit(search(title), title, null)?.anilistId ?: return null
        slugCache[id]?.let { return it }
        paceFor("anidap-detail", 200)
        val resp = fetch("$BASE/api/anime/$id")
        if (resp.code != 200) return null
        val root = runCatching { JSONObject(resp.text) }.getOrNull() ?: return null
        val slug = root.optJSONObject("data")?.optString("id")?.takeIf { it.isNotBlank() }
            ?: return null
        slugCache[id] = slug
        return slug
    }

    override suspend fun loadEpisodes(title: ApiTitle, anilistId: Long?): EpisodeResult {
        return try {
            val slug = slugFor(title, anilistId)
                ?: return EpisodeResult.Failed("No matching title on this server for \"${title.title}\".")
            paceFor("anidap-episodes", 200)
            val resp = fetch("$CHAD/rest/api/episodes?id=$slug")
            if (resp.code != 200) return EpisodeResult.Failed("Couldn't load the episode list — tap Retry.")
            val eps = runCatching { JSONArray(resp.text) }.getOrNull()
                ?: return EpisodeResult.Failed("Couldn't read the episode list — tap Retry.")
            val episodes = mutableListOf<EpisodeInfo>()
            for (i in 0 until eps.length()) {
                val obj = eps.optJSONObject(i) ?: continue
                val num = jsonEpisodeNumber(obj.opt("number")) ?: continue
                val epTitle = obj.optJSONObject("titles")?.optString("en")?.takeIf { it.isNotBlank() }
                val session = "anidap|$slug|$num"
                // Nero carries sub and dub; resolve fails honestly
                // per-episode when a dub leg is missing.
                episodes += EpisodeInfo(num, epTitle, null, "jpn", null, session, slug)
                episodes += EpisodeInfo(num, epTitle, null, "eng", null, session, slug)
            }
            if (episodes.isEmpty()) return EpisodeResult.Failed("Couldn't read the episode list — tap Retry.")
            EpisodeResult.Loaded(episodes.sortedWith(compareBy({ it.number }, { it.audio })))
        } catch (e: Exception) {
            EpisodeResult.Failed(friendlyEpisodeListError(e))
        }
    }

    private suspend fun resolveBySlug(
        slug: String,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        val dub = audioCode(audio) == "eng"
        val type = if (dub) "dub" else "sub"
        paceFor("anidap-servers", 200)
        val serversResp = fetch("$CHAD/rest/api/servers?id=$slug&epNum=$number")
        if (serversResp.code != 200) {
            return ResolvedLink.Failed("No stream found for this episode on this server.")
        }
        val servers = runCatching { JSONObject(serversResp.text) }.getOrNull()
            ?: return ResolvedLink.Failed("No stream found for this episode on this server.")
        val providers = servers.optJSONArray(if (dub) "dubProviders" else "subProviders")
        var hasNero = false
        if (providers != null) {
            for (i in 0 until providers.length()) {
                if (providers.optJSONObject(i)?.optString("id") == "nero") hasNero = true
            }
        }
        if (!hasNero) {
            return ResolvedLink.Failed(
                if (dub) "No dubbed version on this server."
                else "No stream found for this episode on this server.",
            )
        }
        paceFor("anidap-sources", 200)
        val sourcesResp = fetch("$CHAD/rest/api/sources?id=$slug&epNum=$number&type=$type&providerId=nero")
        if (sourcesResp.code != 200) {
            return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
        }
        val root = runCatching { JSONObject(sourcesResp.text) }.getOrNull()
            ?: return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
        val url = root.optJSONArray("sources")?.optJSONObject(0)?.optString("url")
            ?.takeIf { it.isNotBlank() }
            ?: return ResolvedLink.Failed("No stream found for this episode on this server.")
        val referer = root.optJSONObject("headers")?.optString("Referer")
            ?.takeIf { it.isNotBlank() } ?: STREAM_REFERER
        val probe = probeMaster(url, referer)
        DownloadLogs.log(
            "RESOLVE",
            "Server 4 (AniDap): nero/$type extracted — offered ${probe.height}p " +
                "(asked ${qualityHeight(quality)}p), hardsub=true, " +
                "size=${probe.sizeBytes?.let { formatSizeBytes(it, true) } ?: "unknown"}",
        )
        return ResolvedLink.Hls(
            masterPlaylistUrl = url,
            subtitles = emptyList(),
            referer = referer,
            origin = null,
            actualQuality = probe.height,
            estimatedSizeBytes = probe.sizeBytes,
            sizeIsEstimate = probe.sizeBytes != null,
            hardSubbed = true,
        )
    }

    private data class MasterProbe(val height: Int, val sizeBytes: Long?)

    // Nero is a single 1080p variant; prove the height from
    // RESOLUTION when the master states it (never assume past
    // what it says) and size from BANDWIDTH x variant duration.
    // Any failure leaves size unknown — the race estimates —
    // and height at the verified 1080.
    private suspend fun probeMaster(masterUrl: String, referer: String): MasterProbe {
        return try {
            val headers = mapOf("Referer" to referer)
            paceFor("anidap-playlist", 100)
            val masterResp = fetch(masterUrl, headers = headers)
            if (masterResp.code != 200 || !masterResp.text.trimStart().startsWith("#EXTM3U")) {
                return MasterProbe(1080, null)
            }
            var bandwidth: Long? = null
            var height = 1080
            var variantUri: String? = null
            var mediaText: String? = null
            val lines = masterResp.text.lineSequence().map { it.trim() }.toList()
            if (lines.any { it.startsWith("#EXTINF:") }) {
                mediaText = masterResp.text
            } else {
                for ((idx, line) in lines.withIndex()) {
                    if (!line.startsWith("#EXT-X-STREAM-INF:")) continue
                    bandwidth = Regex("""BANDWIDTH=(\d+)""").find(line)
                        ?.groupValues?.getOrNull(1)?.toLongOrNull()
                    Regex("""RESOLUTION=\d+x(\d+)""").find(line)
                        ?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { height = it }
                    variantUri = lines.drop(idx + 1).firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
                    break
                }
            }
            if (mediaText == null && variantUri != null) {
                val variantResp = fetch(resolveUrl(masterUrl, variantUri), headers = headers)
                if (variantResp.code == 200) mediaText = variantResp.text
            }
            val duration = mediaText?.let { text ->
                text.lineSequence()
                    .filter { it.trim().startsWith("#EXTINF:") }
                    .sumOf { it.trim().removePrefix("#EXTINF:").substringBefore(",").toDoubleOrNull() ?: 0.0 }
            } ?: 0.0
            val size = if (bandwidth != null && bandwidth > 0 && duration > 0) {
                (bandwidth / 8.0 * duration).toLong().takeIf { it > 0 }
            } else null
            MasterProbe(height, size)
        } catch (_: Exception) {
            MasterProbe(1080, null)
        }
    }

    override suspend fun resolveEpisode(
        title: ApiTitle,
        anilistId: Long?,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        return try {
            val slug = slugFor(title, anilistId)
                ?: return ResolvedLink.Failed("No matching title on this server for \"${title.title}\".")
            resolveBySlug(slug, number, audio, quality)
        } catch (e: Exception) {
            ResolvedLink.Failed(friendlyDownloadError(e))
        }
    }

    override suspend fun resolveDownload(episode: EpisodeInfo, quality: String): ResolvedLink {
        val parts = episode.episodeSession.split("|")
        if (parts.size >= 3 && parts[0] == "anidap" && parts[1].isNotBlank()) {
            return try {
                resolveBySlug(parts[1], parts[2].toIntOrNull() ?: episode.number, episode.audio, quality)
            } catch (e: Exception) {
                ResolvedLink.Failed(friendlyDownloadError(e))
            }
        }
        return ResolvedLink.Failed("This episode can't be resolved on this server.")
    }
}
