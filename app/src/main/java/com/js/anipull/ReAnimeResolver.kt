package com.js.anipull

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder

// 2.0-dev2.32 ENGINE — Server 9 (replaces anv.to).
// ReAnime (reanime.cz): open JSON API keyed by AniList ID, no
// Cloudflare anywhere in the chain (verified live 2026-12-15:
// search, episodes, server list, embed, token API, playlists
// and segments all 200 to plain requests). Overgeared carried
// 12/12 sub+dub including an explicit H-SUB hard-sub server
// (~315 MiB at 1080p — the smallest hard-sub encode in the
// lineup). Streams sit behind FlixCloud embeds; extraction is
// FlixCloudExtractor (the fragile step). Playlists arrive
// Base64+XOR-encoded — the link carries the playlist key and
// HlsDownloader decodes. Segments are AES-128 TS needing
// Referer+Origin https://flixcloud.cc. BANDWIDTH in the master
// is bogus (nominal kbps), so size is estimated by sampling
// segment sizes, never from the ladder.
// Server pick: dub -> HD-1/HD-2 dub; sub + soft preference ->
// HD-1/HD-2 soft (ASS/SRT subtitle tracks); sub otherwise ->
// H-SUB hard-sub first. `preferSoft` is threaded from App.kt
// through ServerRegistry.build — the resolver never reads prefs.
// Episode session encoding:
//   episodeSession = "reanime|<anilistId>|<number>", animeSession = anime_id.

internal class ReAnimeEpisodeSource(
    private val preferSoft: Boolean = false,
) : BaseEpisodeSource(
    serverNumber = 9,
    serverDescription = ServerRegistry.description(9),
    sourceName = "ReAnime",
) {
    companion object {
        private const val BASE = "https://reanime.cz"
        private const val FLIX = "https://flixcloud.cc"
    }

    // One attempt, bounded: the race caps the whole resolve at
    // 15 s and this resolver makes ~6 fetches, so per-fetch
    // retries would blow the budget for no gain — a failed fetch
    // fails this server honestly and the race moves on.
    private suspend fun fetch(
        url: String,
        headers: Map<String, String> = emptyMap(),
        method: String = "GET",
    ): HttpResponse = withContext(Dispatchers.IO) {
        EngineHttp.requestWithRetry(
            url,
            method = method,
            headers = headers,
            timeoutMs = 8_000,
            followRedirects = true,
            maxAttempts = 1,
            totalDeadlineMs = 10_000,
        )
    }

    private data class SearchHit(val animeId: String, val anilistId: Long?, val titles: List<String>)

    private suspend fun search(title: ApiTitle): List<SearchHit> {
        val q = URLEncoder.encode(title.title, "UTF-8").replace("+", "%20")
        paceFor("reanime-search", 200)
        val resp = fetch("$BASE/api/v1/search?q=$q&limit=10", headers = mapOf("Accept" to "application/json"))
        if (resp.code != 200) return emptyList()
        val root = runCatching { JSONObject(resp.text) }.getOrNull() ?: return emptyList()
        val results = root.optJSONArray("results") ?: root.optJSONArray("data") ?: return emptyList()
        val hits = mutableListOf<SearchHit>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val animeId = obj.optString("anime_id").takeIf { it.isNotBlank() } ?: continue
            val titles = mutableListOf<String>()
            for (key in listOf("title", "name", "english", "romaji", "title_english", "title_romaji")) {
                obj.optString(key).takeIf { it.isNotBlank() }?.let { titles += it }
            }
            val titlesObj = obj.optJSONObject("titles")
            if (titlesObj != null) {
                val keys = titlesObj.keys()
                while (keys.hasNext()) {
                    titlesObj.optString(keys.next()).takeIf { it.isNotBlank() }?.let { titles += it }
                }
            }
            hits += SearchHit(
                animeId = animeId,
                anilistId = obj.optLong("anilist_id", 0).takeIf { it > 0 },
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

    override suspend fun loadEpisodes(title: ApiTitle, anilistId: Long?): EpisodeResult {
        return try {
            val hit = pickHit(search(title), title, anilistId)
                ?: return EpisodeResult.Failed("No matching title on this server for \"${title.title}\".")
            paceFor("reanime-episodes", 200)
            val resp = fetch(
                "$BASE/api/v1/anime/${hit.animeId}/episodes?limit=2000",
                headers = mapOf("Accept" to "application/json"),
            )
            if (resp.code != 200) return EpisodeResult.Failed("Couldn't load the episode list — tap Retry.")
            val root = runCatching { JSONObject(resp.text) }.getOrNull()
                ?: return EpisodeResult.Failed("Couldn't read the episode list — tap Retry.")
            val eps = root.optJSONArray("episodes") ?: root.optJSONArray("data")
                ?: return EpisodeResult.Failed("Couldn't read the episode list — tap Retry.")
            val episodes = mutableListOf<EpisodeInfo>()
            for (i in 0 until eps.length()) {
                val obj = eps.optJSONObject(i) ?: continue
                val num = jsonEpisodeNumber(obj.opt("number")) ?: jsonEpisodeNumber(obj.opt("episode")) ?: continue
                if (obj.has("playable") && !obj.optBoolean("playable", true)) continue
                val epTitle = obj.optString("title").takeIf { it.isNotBlank() }
                val session = "reanime|${hit.anilistId ?: anilistId ?: 0}|$num"
                if (!obj.has("subbed") || obj.optBoolean("subbed", false)) {
                    episodes += EpisodeInfo(num, epTitle, null, "jpn", null, session, hit.animeId)
                }
                if (obj.optBoolean("dubbed", false)) {
                    episodes += EpisodeInfo(num, epTitle, null, "eng", null, session, hit.animeId)
                }
            }
            if (episodes.isEmpty()) return EpisodeResult.Failed("Couldn't read the episode list — tap Retry.")
            EpisodeResult.Loaded(episodes.sortedWith(compareBy({ it.number }, { it.audio })))
        } catch (e: Exception) {
            EpisodeResult.Failed(friendlyEpisodeListError(e))
        }
    }

    private data class FlixServer(
        val name: String,
        val dataType: String,
        val dataLink: String,
        val hardsub: Boolean,
    )

    private suspend fun flixServers(anilistId: Long, number: Int): List<FlixServer> {
        paceFor("reanime-flix", 200)
        val resp = fetch("$BASE/api/flix/$anilistId/$number", headers = mapOf("Accept" to "application/json"))
        if (resp.code != 200) return emptyList()
        val root = runCatching { JSONObject(resp.text) }.getOrNull() ?: return emptyList()
        val servers = root.optJSONArray("servers") ?: return emptyList()
        val out = mutableListOf<FlixServer>()
        for (i in 0 until servers.length()) {
            val obj = servers.optJSONObject(i) ?: continue
            val link = obj.optString("dataLink").takeIf { it.isNotBlank() } ?: continue
            out += FlixServer(
                name = obj.optString("serverName"),
                dataType = obj.optString("dataType").lowercase(),
                dataLink = link,
                hardsub = obj.optBoolean("hardsub", false),
            )
        }
        return out
    }

    // Ordered candidates for this resolve: hard-sub first for
    // sub (unless soft is preferred), HD soft/dub otherwise.
    // The resolver tries them in order until one extracts.
    private fun pickServers(servers: List<FlixServer>, audio: String): List<FlixServer> {
        val dub = audioCode(audio) == "eng"
        fun rank(s: FlixServer): Int = when {
            dub -> when {
                s.dataType == "dub" && s.name == "HD-1" -> 0
                s.dataType == "dub" -> 1
                else -> 9
            }
            preferSoft -> when {
                (s.dataType == "sub" || s.dataType == "s-sub") && s.name == "HD-1" -> 0
                (s.dataType == "sub" || s.dataType == "s-sub") && s.name == "HD-2" -> 1
                s.dataType == "sub" || s.dataType == "s-sub" -> 2
                else -> 9
            }
            else -> when {
                s.hardsub || s.name == "H-SUB" -> 0
                (s.dataType == "sub" || s.dataType == "s-sub") && s.name == "HD-1" -> 1
                s.dataType == "sub" || s.dataType == "s-sub" -> 2
                else -> 9
            }
        }
        return servers.map { it to rank(it) }
            .filter { it.second < 9 }
            .sortedBy { it.second }
            .map { it.first }
    }

    private suspend fun resolveByAnilist(
        anilistId: Long,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        val servers = flixServers(anilistId, number)
        if (servers.isEmpty()) {
            return ResolvedLink.Failed("No stream found for this episode on this server.")
        }
        val picks = pickServers(servers, audio)
        if (picks.isEmpty()) {
            return ResolvedLink.Failed(
                if (audioCode(audio) == "eng") "No dubbed version on this server."
                else "No stream found for this episode on this server.",
            )
        }
        var lastError: String? = null
        for (server in picks) {
            try {
                return resolveServer(server, audio, quality)
            } catch (e: Exception) {
                lastError = e.message
                DownloadLogs.log(
                    "RESOLVE",
                    "Server 9 (ReAnime): ${server.name}/${server.dataType} extraction failed — ${e.javaClass.simpleName}: ${e.message ?: ""}",
                )
            }
        }
        return ResolvedLink.Failed("Couldn't reach the stream for this episode — tap Retry.")
    }

    private suspend fun resolveServer(server: FlixServer, audio: String, quality: String): ResolvedLink {
        paceFor("flix-embed", 200)
        val embed = fetch(server.dataLink, headers = mapOf("Referer" to "$BASE/"))
        if (embed.code != 200) throw IllegalStateException("embed HTTP ${embed.code}")
        val result = FlixCloudExtractor.extract(embed.text) { token ->
            paceFor("flix-token", 200)
            val resp = fetch(
                "$FLIX/api/m3u8/$token",
                headers = mapOf("Referer" to "$BASE/", "Accept" to "application/json"),
            )
            if (resp.code == 200) resp.text else null
        }
        val hardSubbed = server.hardsub || server.name == "H-SUB"
        // Prove quality + estimate size from the decoded master:
        // enrichLink's probe can't read an encoded playlist, and
        // BANDWIDTH is bogus, so both ride on the link itself.
        val probe = probeMaster(result.masterUrl, result.playlistKeyB64, quality, audio)
        val subtitles = if (hardSubbed) emptyList() else mapSubtitles(result.subtitles)
        DownloadLogs.log(
            "RESOLVE",
            "Server 9 (ReAnime): ${server.name}/${server.dataType} extracted — offered ${probe.height ?: "?"}p, " +
                "hardsub=$hardSubbed, subs=${subtitles.size}, size=${probe.sizeBytes?.let { formatSizeBytes(it, true) } ?: "unknown"}",
        )
        return ResolvedLink.Hls(
            masterPlaylistUrl = result.masterUrl,
            subtitles = subtitles,
            referer = "$FLIX/",
            origin = FLIX,
            actualQuality = probe.height,
            estimatedSizeBytes = probe.sizeBytes,
            sizeIsEstimate = probe.sizeBytes != null,
            masterHasNoVariants = probe.height == null,
            hardSubbed = hardSubbed,
            playlistKeyB64 = result.playlistKeyB64,
        )
    }

    // Embed subtitle entries -> tracks the downloader can embed.
    // ASS is skipped by the embedder, so SRT/VTT sort first and
    // English leads — the English gate then finds a parseable
    // track instead of dying on an ASS file.
    private fun mapSubtitles(raw: List<Map<String, Any?>>): List<SubtitleTrack> {
        val tracks = raw.mapNotNull { entry ->
            val url = (entry["url"] as? String)?.takeIf { it.isNotBlank() }
                ?: (entry["file"] as? String)?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val language = (entry["language"] as? String)?.takeIf { it.isNotBlank() } ?: "en"
            val format = (entry["format"] as? String)?.lowercase().orEmpty()
            Triple(
                SubtitleTrack(
                    language = languageCodeFromLabel(language),
                    url = url,
                    label = language,
                ),
                format,
                entry["default"] == true,
            )
        }
        return tracks.sortedWith(
            compareBy(
                { if (it.first.language == "en") 0 else 1 },
                { if (it.second == "srt" || it.second == "vtt") 0 else 1 },
                { if (it.third) 0 else 1 },
            ),
        ).map { it.first }.distinctBy { it.url }
    }

    private data class MasterProbe(val height: Int?, val sizeBytes: Long?)

    // Fetch + decode the master, prove the max variant height,
    // and estimate the picked variant's size by sampling
    // segment sizes (HEAD, Range fallback) across the episode.
    // Any failure leaves height/size unknown — the race's
    // parking rules decide, never a guessed number.
    private suspend fun probeMaster(
        masterUrl: String,
        playlistKeyB64: String?,
        quality: String,
        audio: String,
    ): MasterProbe {
        return try {
            val headers = mapOf("Referer" to "$FLIX/", "Origin" to FLIX)
            val masterResp = fetch(masterUrl, headers = headers)
            if (masterResp.code != 200) return MasterProbe(null, null)
            val masterText = FlixCloudExtractor.decodeManifest(masterResp.text, playlistKeyB64)
            if (!masterText.trimStart().startsWith("#EXTM3U")) return MasterProbe(null, null)
            val picked = HlsDownloader.parseMasterPlaylist(masterText, masterUrl, quality, audio)
            val height = picked.height
            // Size of the variant the downloader will pick, plus
            // its audio rendition when separate.
            var size: Long? = null
            val mediaResp = if (picked.url == masterUrl) masterResp else fetch(picked.url, headers = headers)
            if (mediaResp.code == 200) {
                val mediaText = FlixCloudExtractor.decodeManifest(mediaResp.text, playlistKeyB64)
                size = estimatePlaylistSize(mediaText, picked.url, headers)
                val audioGroup = picked.audioGroup
                if (size != null && audioGroup != null) {
                    val audioUrl = audioRenditionUrl(masterText, masterUrl, audioGroup, audio)
                    if (audioUrl != null) {
                        val audioResp = fetch(audioUrl, headers = headers)
                        if (audioResp.code == 200) {
                            val audioText = FlixCloudExtractor.decodeManifest(audioResp.text, playlistKeyB64)
                            estimatePlaylistSize(audioText, audioUrl, headers)?.let { size += it }
                        }
                    }
                }
            }
            MasterProbe(height, size)
        } catch (_: Exception) {
            MasterProbe(null, null)
        }
    }

    private fun audioRenditionUrl(
        masterText: String,
        masterUrl: String,
        groupId: String,
        audio: String,
    ): String? {
        val wantLang = if (audioCode(audio) == "eng") "en" else "ja"
        var fallback: String? = null
        for (line in masterText.lineSequence()) {
            val trimmed = line.trim()
            if (!trimmed.startsWith("#EXT-X-MEDIA:") || !trimmed.contains("TYPE=AUDIO")) continue
            if (!trimmed.contains("GROUP-ID=\"$groupId\"")) continue
            val uri = Regex("""URI="([^"]+)"""").find(trimmed)?.groupValues?.getOrNull(1) ?: continue
            val lang = Regex("""LANGUAGE="([^"]+)"""").find(trimmed)?.groupValues?.getOrNull(1).orEmpty()
            val resolved = resolveUrl(masterUrl, uri)
            if (lang.startsWith(wantLang)) return resolved
            if (fallback == null) fallback = resolved
        }
        return fallback
    }

    // Sample up to 3 segments spread across the playlist and
    // extrapolate bytes/second x total duration. Segment sizes
    // come from HEAD Content-Length, falling back to a 1-byte
    // Range GET's Content-Range total.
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
        val sampleIdx = sortedSetOf(0, n / 2, n - 1).filter { durations[it] > 0 }
        // 2.0-dev2.34: sample in PARALLEL — sequential HEADs
        // (each up to the 8 s fetch timeout, Range fallback
        // doubling it) ate the whole attempt budget and the
        // H-SUB leg got cancelled size-unknown (dev2.33 phone
        // test). Three concurrent probes cost one round-trip.
        val sizes = coroutineScope {
            sampleIdx.map { idx ->
                async {
                    Pair(idx, segmentSize(resolveUrl(mediaUrl, segmentUris[idx]), headers))
                }
            }.map { it.await() }
        }
        var sampledBytes = 0L
        var sampledDuration = 0.0
        for ((idx, size) in sizes) {
            if (size == null) continue
            sampledBytes += size
            sampledDuration += durations[idx]
        }
        if (sampledBytes <= 0 || sampledDuration <= 0) return null
        return (sampledBytes.toDouble() / sampledDuration * totalDuration).toLong()
            .takeIf { it > 0 }
    }

    private suspend fun segmentSize(url: String, headers: Map<String, String>): Long? {
        return try {
            paceFor("flix-segment", 100)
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

    override suspend fun resolveEpisode(
        title: ApiTitle,
        anilistId: Long?,
        number: Int,
        audio: String,
        quality: String,
    ): ResolvedLink {
        return try {
            val id = anilistId ?: pickHit(search(title), title, null)?.anilistId
                ?: return ResolvedLink.Failed("No matching title on this server for \"${title.title}\".")
            resolveByAnilist(id, number, audio, quality)
        } catch (e: Exception) {
            ResolvedLink.Failed(friendlyDownloadError(e))
        }
    }

    override suspend fun resolveDownload(episode: EpisodeInfo, quality: String): ResolvedLink {
        val parts = episode.episodeSession.split("|")
        val anilistId = parts.getOrNull(1)?.toLongOrNull()?.takeIf { it > 0 }
        if (parts.size >= 3 && parts[0] == "reanime" && anilistId != null) {
            return try {
                resolveByAnilist(anilistId, parts[2].toIntOrNull() ?: episode.number, episode.audio, quality)
            } catch (e: Exception) {
                ResolvedLink.Failed(friendlyDownloadError(e))
            }
        }
        return ResolvedLink.Failed("This episode can't be resolved on this server.")
    }
}
