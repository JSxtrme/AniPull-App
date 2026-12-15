package com.js.anipull

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

// 2.0-dev2.31 TEMPORARY probe — Miruro (miruro.to) as a possible
// new source. JS (2026-12-15): Miruro's sun/bee servers are
// consistent on newer titles where Anipull's servers have
// patchy coverage (Overgeared: 12/12 sub+dub there, mostly
// failures here). Public reverse-engineering (Oct 2026) shows
// one JSON call returns every provider's streams:
//   GET /api/search/browse?q=<title>&limit=8&type=ANIME
//   GET /api/sources?id=<opaque id>&n=<episode>
// with sun serving DIRECT HLS (soft + hard subs, download
// badge) — exactly Anipull's shape. The catch is Cloudflare:
// direct API hits from a server IP get a 403 block page, while
// other native clients got JSON with no bypass. Whether the
// app's stacks pass from JS's phone is unproven, so this probe
// answers that one question and nothing else: log-only,
// fire-and-forget, once per title+episode per process, never
// blocks or alters a resolve. It tries EngineHttp first (the
// stack a real resolver would use) and Cronet second (Chrome
// TLS fingerprint), logging which stack — if either — gets
// JSON, which providers answer per track, and whether sun
// carries direct streams. Stream URLs are tokenized: only
// their hosts are logged, never the URLs. Remove or replace
// with a real resolver once the phone verdict is in.
internal object MiruroProbe {
    private const val BASE = "https://miruro.to"
    private val probed = ConcurrentHashMap.newKeySet<String>()
    private val scope = CoroutineScope(Dispatchers.IO)

    fun probeAsync(title: ApiTitle, anilistId: Long?, episodeNumber: Int) {
        if (!probed.add("${title.id}:$episodeNumber")) return
        scope.launch {
            runCatching { probe(title, anilistId, episodeNumber) }
                .onFailure {
                    DownloadLogs.log(
                        "MIRURO",
                        "probe crashed: ${it.javaClass.simpleName}: ${it.message ?: ""}",
                    )
                }
        }
    }

    private data class FetchResult(val body: String?, val stack: String)

    // One GET, EngineHttp first, Cronet on block/failure. A 200
    // with a JSON body is the only success; a Cloudflare block
    // page (403 HTML) is a logged signal, not an exception.
    private fun fetchJson(url: String, label: String): FetchResult {
        val headers = mapOf(
            "Referer" to "$BASE/",
            "Accept" to "application/json",
            "User-Agent" to BROWSER_UA,
        )
        var startedMs = System.currentTimeMillis()
        try {
            val resp = EngineHttp.requestWithRetry(
                url,
                headers = headers,
                timeoutMs = 10_000,
                followRedirects = true,
                maxAttempts = 1,
                totalDeadlineMs = 12_000,
            )
            val isJson = resp.text.trimStart().let { it.startsWith("{") || it.startsWith("[") }
            DownloadLogs.log(
                "MIRURO",
                "$label via EngineHttp: HTTP ${resp.code}, ${resp.bytes.size} bytes, " +
                    "${System.currentTimeMillis() - startedMs}ms, json=$isJson",
            )
            if (resp.code == 200 && isJson) return FetchResult(resp.text, "EngineHttp")
        } catch (e: Exception) {
            DownloadLogs.log(
                "MIRURO",
                "$label via EngineHttp failed in ${System.currentTimeMillis() - startedMs}ms: " +
                    "${e.javaClass.simpleName}: ${e.message ?: ""}",
            )
        }
        startedMs = System.currentTimeMillis()
        try {
            val resp = CronetHttp.request(
                url,
                headers = headers,
                timeoutMs = 10_000,
                followRedirects = true,
            )
            val isJson = resp.text.trimStart().let { it.startsWith("{") || it.startsWith("[") }
            DownloadLogs.log(
                "MIRURO",
                "$label via Cronet: HTTP ${resp.code}, ${resp.bytes.size} bytes, " +
                    "${System.currentTimeMillis() - startedMs}ms, json=$isJson",
            )
            if (resp.code == 200 && isJson) return FetchResult(resp.text, "Cronet")
        } catch (e: Exception) {
            DownloadLogs.log(
                "MIRURO",
                "$label via Cronet failed in ${System.currentTimeMillis() - startedMs}ms: " +
                    "${e.javaClass.simpleName}: ${e.message ?: ""}",
            )
        }
        return FetchResult(null, "none")
    }

    private fun probe(title: ApiTitle, anilistId: Long?, episodeNumber: Int) {
        DownloadLogs.log(
            "MIRURO",
            "probe start: \"${title.title}\" ep $episodeNumber (anilistId=${anilistId ?: "unknown"})",
        )
        val query = URLEncoder.encode(title.title, "UTF-8")
        val search = fetchJson("$BASE/api/search/browse?q=$query&limit=8&type=ANIME", "search")
        val searchBody = search.body ?: run {
            DownloadLogs.log("MIRURO", "probe result: search blocked/failed on both stacks — Miruro API unreachable from this phone")
            return
        }
        val data = runCatching { JSONObject(searchBody).optJSONArray("data") }.getOrNull()
            ?: JSONArray()
        DownloadLogs.log("MIRURO", "search ok via ${search.stack}: ${data.length()} result(s)")
        if (data.length() > 0) {
            val first = data.optJSONObject(0)
            if (first != null) {
                DownloadLogs.log("MIRURO", "search record keys: ${first.keys().asSequence().joinToString(",")}")
            }
        }
        // Match by AniList ID first (search records carry
        // external_ids), title similarity only as a fallback.
        var matched: JSONObject? = null
        var matchHow = ""
        if (anilistId != null) {
            for (i in 0 until data.length()) {
                val rec = data.optJSONObject(i) ?: continue
                val ids = rec.optJSONObject("external_ids")?.optJSONArray("anilist") ?: continue
                for (j in 0 until ids.length()) {
                    if (ids.optString(j) == anilistId.toString()) {
                        matched = rec
                        matchHow = "anilist id"
                        break
                    }
                }
                if (matched != null) break
            }
        }
        if (matched == null) {
            var bestScore = 3
            for (i in 0 until data.length()) {
                val rec = data.optJSONObject(i) ?: continue
                val names = listOf("title", "name", "english", "romaji", "title_english", "title_romaji")
                    .mapNotNull { rec.optString(it).takeIf { s -> s.isNotBlank() } }
                val score = names.minOfOrNull {
                    titleMatchScore(normalizeTitle(it), normalizeTitle(title.title))
                } ?: 3
                if (score < bestScore) {
                    bestScore = score
                    matched = rec
                    matchHow = "title score $score"
                }
            }
            if (bestScore > 1) matched = null
        }
        val record = matched ?: run {
            val candidates = (0 until minOf(data.length(), 8)).mapNotNull { i ->
                val rec = data.optJSONObject(i) ?: return@mapNotNull null
                val ids = rec.optJSONObject("external_ids")?.optJSONArray("anilist")
                val idText = if (ids != null && ids.length() > 0) ids.optString(0) else "?"
                "${rec.optString("id")} (anilist $idText)"
            }
            DownloadLogs.log(
                "MIRURO",
                "probe result: no confident match for \"${title.title}\" — candidates: ${candidates.joinToString("; ")}",
            )
            return
        }
        val miruroId = record.optString("id")
        DownloadLogs.log("MIRURO", "matched Miruro id $miruroId via $matchHow")
        if (miruroId.isBlank()) {
            DownloadLogs.log("MIRURO", "probe result: matched record has no id — cannot call sources")
            return
        }
        val sources = fetchJson("$BASE/api/sources?id=$miruroId&n=$episodeNumber", "sources")
        val sourcesBody = sources.body ?: run {
            DownloadLogs.log("MIRURO", "probe result: search ok (${search.stack}) but sources blocked/failed on both stacks")
            return
        }
        val root = runCatching { JSONObject(sourcesBody) }.getOrNull() ?: run {
            DownloadLogs.log("MIRURO", "probe result: sources returned unparseable JSON (${sourcesBody.length} chars)")
            return
        }
        DownloadLogs.log(
            "MIRURO",
            "sources ok via ${sources.stack}: top-level keys ${root.keys().asSequence().joinToString(",")}",
        )
        root.optJSONArray("providerOrder")?.let { order ->
            DownloadLogs.log(
                "MIRURO",
                "providerOrder: ${(0 until order.length()).joinToString(",") { order.optString(it) }}",
            )
        }
        // Per-track provider summary, shape-defensive: tracks may
        // map track -> [server objects] or track -> {provider: …}.
        val tracks = root.optJSONObject("tracks")
        if (tracks != null) {
            for (track in tracks.keys()) {
                val value = tracks.opt(track)
                val providers = when (value) {
                    is JSONArray -> (0 until value.length()).mapNotNull { i ->
                        val obj = value.optJSONObject(i) ?: return@mapNotNull null
                        listOf("provider", "name", "server")
                            .firstNotNullOfOrNull { k -> obj.optString(k).takeIf { s -> s.isNotBlank() } }
                    }
                    is JSONObject -> value.keys().asSequence().toList()
                    else -> emptyList()
                }
                DownloadLogs.log("MIRURO", "track $track: providers ${providers.joinToString(",").ifBlank { "(none parsed)" }}")
            }
        } else {
            DownloadLogs.log("MIRURO", "no tracks object in sources response")
        }
        // The decisive question: does sun carry direct streams?
        for (provider in listOf("sun", "bee", "hop", "bun")) {
            val found = mutableListOf<JSONObject>()
            findProviderObjects(root, provider, found)
            if (found.isEmpty()) {
                DownloadLogs.log("MIRURO", "$provider: no provider object found in sources")
                continue
            }
            for (obj in found) {
                val streams = obj.optJSONArray("streams")
                val streamCount = streams?.length() ?: 0
                val formats = if (streams != null) {
                    (0 until streams.length()).mapNotNull { i ->
                        streams.optJSONObject(i)?.optString("format")?.takeIf { it.isNotBlank() }
                    }.distinct()
                } else emptyList()
                val hosts = if (streams != null) {
                    (0 until streams.length()).mapNotNull { i ->
                        val url = streams.optJSONObject(i)?.optString("url").orEmpty()
                        runCatching { URI(url).host }.getOrNull()
                    }.distinct()
                } else emptyList()
                val headerKeys = obj.optJSONObject("headers")?.keys()?.asSequence()?.toList().orEmpty()
                DownloadLogs.log(
                    "MIRURO",
                    "$provider: streams=$streamCount formats=${formats.joinToString(",").ifBlank { "-" }} " +
                        "hosts=${hosts.joinToString(",").ifBlank { "-" }} " +
                        "embed=${obj.has("embed") && !obj.isNull("embed")} headers=${headerKeys.joinToString(",").ifBlank { "-" }}",
                )
            }
        }
        DownloadLogs.log(
            "MIRURO",
            "probe result: Miruro API reachable via search=${search.stack} sources=${sources.stack} — see provider lines above",
        )
    }

    // Bounded recursive hunt for provider objects (an object
    // naming the provider AND carrying streams/embed/headers),
    // so the probe survives whatever exact nesting tracks uses.
    private fun findProviderObjects(
        node: Any?,
        provider: String,
        out: MutableList<JSONObject>,
        depth: Int = 0,
    ) {
        if (depth > 8 || out.size >= 4) return
        when (node) {
            is JSONObject -> {
                val name = listOf("provider", "name", "server")
                    .firstNotNullOfOrNull { k -> node.optString(k).takeIf { it.isNotBlank() } }
                if (name.equals(provider, ignoreCase = true) &&
                    (node.has("streams") || node.has("embed") || node.has("headers"))
                ) {
                    out += node
                }
                val keys = node.keys()
                while (keys.hasNext()) findProviderObjects(node.opt(keys.next()), provider, out, depth + 1)
            }
            is JSONArray -> {
                for (i in 0 until node.length()) findProviderObjects(node.opt(i), provider, out, depth + 1)
            }
        }
    }
}
