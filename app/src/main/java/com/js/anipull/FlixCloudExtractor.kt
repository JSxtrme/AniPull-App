package com.js.anipull

import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

// 2.0-dev2.32 — FlixCloud embed extraction (Server 9's upstream).
//
// Port of the algorithm proven end-to-end from the VM on
// 2026-12-15 (research/flixcloud_proof.py, itself a
// reimplementation of the maintained Anivexa-API extractor).
// The embed page carries an SSR JS-literal data block with an
// obfuscation seed, obfuscated crypto fields and a base64 WASM
// payload. Field names derive from the seed via iterated
// SHA-256 hex chains; the WASM is PARSED, not executed — the
// playlist key comes from its data section, and a byte-transform
// function is located by opcode pattern and interpreted to
// unmask key material. PBKDF2-HMAC-SHA256 + seed XOR + SHA-256
// gives the AES-256-CBC key that decrypts the signed master
// URL from the token API. Playlists then arrive Base64+XOR
// encoded (see decodeManifest / HlsDownloader's playlistKeyB64).
//
// This is the most fragile resolver step in the app: if
// FlixCloud rotates the scheme, extraction fails honestly
// (Failed link, other servers still race) and the fix is to
// diff against the maintained open-source extractor again.

internal object FlixCloudExtractor {

    data class Result(
        val masterUrl: String,
        // Base64 of the 32-byte playlist XOR key, or null when
        // the WASM data section carried none (playlists may
        // still be plaintext then).
        val playlistKeyB64: String?,
        // Raw subtitle entries from the embed data (language /
        // format / url / default …) — the resolver maps them.
        val subtitles: List<Map<String, Any?>>,
    )

    // fetchTokenJson: GET https://flixcloud.cc/api/m3u8/{token}
    // with the embed's Referer; returns the body or null.
    suspend fun extract(
        embedHtml: String,
        fetchTokenJson: suspend (token: String) -> String?,
    ): Result {
        val data = parseJsLiteral(extractSsrObj(embedHtml)) as? Map<*, *>
            ?: throw IllegalStateException("SSR data is not an object")
        val seed = data["obfuscation_seed"] as? String
            ?: throw IllegalStateException("obfuscation_seed missing")
        val fields = deriveFields(seed)
        val cryptoData = data["obfuscated_crypto_data"] as? Map<*, *>
            ?: throw IllegalStateException("obfuscated_crypto_data missing")
        val container = cryptoData[fields.containerName] as? Map<*, *>
            ?: throw IllegalStateException("crypto container missing")
        val array = container[fields.arrayName] as? List<*>
            ?: throw IllegalStateException("crypto array missing")
        val first = array.firstOrNull() as? Map<*, *>
            ?: throw IllegalStateException("crypto array empty")
        val obj = first[fields.objectName] as? Map<*, *>
            ?: throw IllegalStateException("crypto object missing")
        val fragment = b64(obj[fields.keyField] as? String)
        val iv = b64(obj[fields.ivField] as? String)
        val keyFragment = b64(data[fields.keyFrag2Field] as? String)
        val token = data[fields.tokenField] as? String
            ?: throw IllegalStateException("token field missing")

        val tokenBody = fetchTokenJson(token)
            ?: throw IllegalStateException("token API failed")
        val tokenData = JSONObject(tokenBody)
        val videoBytes = b64(tokenData.optString(sha256Hex(token + "vid").substring(0, 10)))
        val tokenBytes = b64(tokenData.optString(sha256Hex(token + "key").substring(0, 10)))
        if (fragment.isEmpty() || iv.isEmpty() || videoBytes.isEmpty() || tokenBytes.isEmpty()) {
            throw IllegalStateException("crypto material incomplete")
        }

        val wasm = b64(data["w_payload"] as? String)
        if (wasm.isEmpty()) throw IllegalStateException("w_payload missing")
        val playlistKey = extractPlaylistKey(wasm)
        val seedNumByte = (seed.substring(0, 8).toLong(16) and 0xFF).toInt()
        val wasmOut = runDecrypt(wasm, fragment, keyFragment, tokenBytes, seedNumByte)

        // PBKDF2-HMAC-SHA256 (1000 iters, salt = seed), computed
        // MANUALLY over the raw password bytes. 2.0-dev2.33 fix:
        // the dev2.32 port fed the bytes through PBEKeySpec's
        // char[] password — desktop Java truncates each char to
        // its low byte, but Android's provider UTF-8-encodes
        // chars, so every byte >= 128 became two bytes and the
        // derived AES key was garbage (phone log 2026-12-16:
        // BadPaddingException BAD_DECRYPT on every leg, while
        // the Python proof extracted fine). Manual HMAC over
        // bytes has no provider encoding to get wrong.
        val derived = pbkdf2HmacSha256(wasmOut, seed.toByteArray(Charsets.UTF_8), 1000, 32)
        for (i in derived.indices) {
            derived[i] = (derived[i].toInt() xor seed[i % seed.length].code).toByte()
        }
        val aesKey = MessageDigest.getInstance("SHA-256").digest(derived)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey, "AES"), IvParameterSpec(iv))
        val plain = cipher.doFinal(videoBytes)
        val url = String(plain, Charsets.UTF_8).trim().trimEnd('\u0000').trim()
        if (!url.startsWith("http")) throw IllegalStateException("decrypted value is not a URL")

        val subtitles = (data["subtitles"] as? List<*>)?.mapNotNull { entry ->
            (entry as? Map<*, *>)?.entries?.associate { (k, v) -> k.toString() to v }
        } ?: emptyList()
        return Result(url, playlistKey, subtitles)
    }

    // PBKDF2-HMAC-SHA256 over raw bytes (RFC 8018): one block is
    // enough for a 32-byte key, but the loop stays general.
    private fun pbkdf2HmacSha256(
        password: ByteArray,
        salt: ByteArray,
        iterations: Int,
        dkLen: Int,
    ): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(password, "HmacSHA256"))
        val out = ByteArray(dkLen)
        var produced = 0
        var block = 1
        while (produced < dkLen) {
            mac.reset()
            mac.update(salt)
            var u = mac.doFinal(
                byteArrayOf(
                    (block ushr 24).toByte(), (block ushr 16).toByte(),
                    (block ushr 8).toByte(), block.toByte(),
                ),
            )
            val t = u.copyOf()
            repeat(iterations - 1) {
                mac.reset()
                u = mac.doFinal(u)
                for (i in t.indices) t[i] = (t[i].toInt() xor u[i].toInt()).toByte()
            }
            val take = minOf(t.size, dkLen - produced)
            t.copyInto(out, produced, 0, take)
            produced += take
            block++
        }
        return out
    }

    // Playlist bodies arrive Base64+XOR(playlist key) instead of
    // plaintext. Plaintext passes through; a failed decode
    // returns the raw text so callers fail honestly downstream.
    fun decodeManifest(body: String, playlistKeyB64: String?): String {
        val trimmed = body.trim()
        if (trimmed.startsWith("#EXTM3U") || playlistKeyB64 == null) return body
        return runCatching {
            val key = Base64.decode(playlistKeyB64, Base64.DEFAULT)
            val payload = Base64.decode(trimmed, Base64.DEFAULT)
            val out = ByteArray(payload.size) { i ->
                (payload[i].toInt() xor key[i % key.size].toInt()).toByte()
            }
            String(out, Charsets.UTF_8)
        }.getOrDefault(body)
    }

    private fun b64(s: String?): ByteArray =
        if (s.isNullOrBlank()) ByteArray(0)
        else runCatching { Base64.decode(s, Base64.DEFAULT) }.getOrDefault(ByteArray(0))

    private fun sha256Hex(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private data class Fields(
        val keyField: String,
        val ivField: String,
        val containerName: String,
        val arrayName: String,
        val objectName: String,
        val tokenField: String,
        val keyFrag2Field: String,
    )

    private fun deriveFields(seed: String): Fields {
        var first = seed
        for (i in 0..2) first = sha256Hex(first + i)
        var second = first
        for (i in 0..2) second = sha256Hex(second + i)
        return Fields(
            keyField = "kf_" + first.substring(8, 16),
            ivField = "ivf_" + first.substring(16, 24),
            containerName = "cd_" + first.substring(24, 32),
            arrayName = "ad_" + first.substring(32, 40),
            objectName = "od_" + first.substring(40, 48),
            tokenField = first.substring(48, 64) + "_" + first.substring(56, 64),
            keyFrag2Field = second.substring(0, 16) + "_" + second.substring(16, 24),
        )
    }

    // ---- SSR JS-literal block ----------------------------------

    // String-aware brace matching (the JS original counts braces
    // naively and breaks if a string contains one).
    private fun extractSsrObj(html: String): String {
        val marker = Regex("""\{type:"data",data:(\{)""").find(html)
            ?: throw IllegalStateException("SSR data block not found")
        val start = html.indexOf('{', marker.range.first + marker.value.length - 1)
        var depth = 0
        var inStr: Char? = null
        var esc = false
        for (i in start until html.length) {
            val ch = html[i]
            if (inStr != null) {
                when {
                    esc -> esc = false
                    ch == '\\' -> esc = true
                    ch == inStr -> inStr = null
                }
                continue
            }
            when (ch) {
                '"', '\'' -> inStr = ch
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return html.substring(start, i + 1)
                }
            }
        }
        throw IllegalStateException("SSR brace matching failed")
    }

    private class JsLiteralParser(private val s: String) {
        private var i = 0

        private fun ws() {
            while (i < s.length && s[i].isWhitespace()) i++
        }

        private fun string(quote: Char): String {
            val out = StringBuilder()
            i++
            while (i < s.length && s[i] != quote) {
                val ch = s[i]
                if (ch == '\\') {
                    i++
                    if (i >= s.length) break
                    when (val e = s[i]) {
                        'n' -> out.append('\n')
                        't' -> out.append('\t')
                        'r' -> out.append('\r')
                        'u' -> {
                            val hex = s.substring(i + 1, minOf(i + 5, s.length))
                            out.append(hex.toIntOrNull(16)?.toChar() ?: 'u')
                            i += 4
                        }
                        else -> out.append(e)
                    }
                    i++
                } else {
                    out.append(ch)
                    i++
                }
            }
            i++
            return out.toString()
        }

        private fun key(): String {
            ws()
            val ch = s[i]
            if (ch == '"' || ch == '\'') return string(ch)
            val m = Regex("""[a-zA-Z_$][a-zA-Z0-9_$]*""").find(s.substring(i))
            if (m == null || m.range.first != 0) throw IllegalStateException("bad JS key at $i")
            i += m.value.length
            return m.value
        }

        private fun obj(): Map<String, Any?> {
            val out = LinkedHashMap<String, Any?>()
            i++
            ws()
            while (i < s.length && s[i] != '}') {
                if (s[i] == ',') {
                    i++
                    ws()
                    continue
                }
                val k = key()
                ws()
                i++ // ':'
                out[k] = value()
                ws()
            }
            i++
            return out
        }

        private fun arr(): List<Any?> {
            val out = mutableListOf<Any?>()
            i++
            ws()
            while (i < s.length && s[i] != ']') {
                if (s[i] == ',') {
                    i++
                    ws()
                    continue
                }
                out += value()
                ws()
            }
            i++
            return out
        }

        fun value(): Any? {
            ws()
            return when (val ch = s[i]) {
                '{' -> obj()
                '[' -> arr()
                '"', '\'' -> string(ch)
                else -> {
                    for ((lit, v) in listOf(
                        "true" to true, "false" to false, "null" to null,
                        "undefined" to null, "!0" to true, "!1" to false,
                    )) {
                        if (s.startsWith(lit, i)) {
                            i += lit.length
                            return v
                        }
                    }
                    val m = Regex("""-?[\d.]+([eE][+-]?\d+)?""").find(s.substring(i))
                    if (m == null || m.range.first != 0) throw IllegalStateException("JS parse error at $i")
                    i += m.value.length
                    m.value.toDoubleOrNull()
                }
            }
        }
    }

    private fun parseJsLiteral(src: String): Any? = JsLiteralParser(src).value()

    // ---- WASM payload (parsed, never executed) ------------------

    private class LebReader(private val b: ByteArray, var pos: Int) {
        fun read(): Long {
            var value = 0L
            var shift = 0
            while (true) {
                val next = b[pos].toInt() and 0xFF
                pos++
                value = value or ((next and 127).toLong() shl shift)
                shift += 7
                if (next and 128 == 0) return value
            }
        }
    }

    private fun extractPlaylistKey(wasm: ByteArray): String? {
        var pos = 8
        while (pos < wasm.size) {
            val section = wasm[pos].toInt() and 0xFF
            pos++
            val sizeReader = LebReader(wasm, pos)
            val size = sizeReader.read().toInt()
            pos = sizeReader.pos
            if (section == 11) { // data section
                val end = pos + size
                val r = LebReader(wasm, pos)
                val count = r.read().toInt()
                for (n in 0 until count) {
                    if (r.pos >= end) break
                    r.read() // flags
                    if ((wasm[r.pos].toInt() and 0xFF) != 65) break // i32.const
                    r.pos++
                    r.read() // offset
                    if ((wasm[r.pos].toInt() and 0xFF) == 11) r.pos++ // end
                    val dataLen = r.read().toInt()
                    val segment = wasm.copyOfRange(r.pos, minOf(r.pos + dataLen, wasm.size))
                    r.pos += dataLen
                    if (segment.size >= 64) {
                        val out = ByteArray(32) { j ->
                            (segment[j].toInt() xor segment[j + 32].toInt()).toByte()
                        }
                        return Base64.encodeToString(out, Base64.NO_WRAP)
                    }
                }
            }
            pos += size
        }
        return null
    }

    private fun runDecrypt(
        wasm: ByteArray,
        fragment: ByteArray,
        keyFragment: ByteArray,
        tokenBytes: ByteArray,
        seedNumByte: Int,
    ): ByteArray {
        if (keyFragment.size < fragment.size || tokenBytes.size < fragment.size) {
            throw IllegalStateException("key material shorter than fragment")
        }
        val (step, transform) = parseWasmDecrypt(wasm)
        val out = ByteArray(fragment.size)
        for (i in fragment.indices) {
            val value = (fragment[i].toInt() xor keyFragment[i].toInt() xor tokenBytes[i].toInt()) and 0xFF
            out[i] = (transform(value) xor ((i * step + seedNumByte) and 0xFF)).toByte()
        }
        return out
    }

    // Locate the byte-transform function by opcode pattern and
    // return (keystream step, transform). The transform is a
    // tiny stack machine over one byte local (index 6); every
    // arithmetic op masks to 8 bits, exactly as proven.
    private fun parseWasmDecrypt(b: ByteArray): Pair<Int, (Int) -> Int> {
        var pos = 8
        while (pos < b.size) {
            val section = b[pos].toInt() and 0xFF
            pos++
            val sizeReader = LebReader(b, pos)
            val size = sizeReader.read().toInt()
            pos = sizeReader.pos
            if (section == 10) { // code section
                pos += 1 // function count (assumed 1 byte, as in JS)
                val bodyReader = LebReader(b, pos)
                val bodySize = bodyReader.read().toInt()
                pos = bodyReader.pos + bodySize
                break
            }
            pos += size
        }
        val funcReader = LebReader(b, pos)
        val funcSize = funcReader.read().toInt()
        pos = funcReader.pos
        val body = b.copyOfRange(pos, minOf(pos + funcSize, b.size))

        val xorEnd = byteArrayOf(32, 2, 32, 5, 106, 45, 0, 0, 115, 33, 6)
        val idx = indexOf(body, xorEnd)
        if (idx < 0) throw IllegalStateException("WASM transform start not found")
        val transformStart = idx + xorEnd.size

        var transformEnd = -1
        var step = 36
        var i = transformStart
        while (i < body.size - 4) {
            if ((body[i].toInt() and 0xFF) == 32 && (body[i + 1].toInt() and 0xFF) == 5 &&
                (body[i + 2].toInt() and 0xFF) == 65
            ) {
                val r = LebReader(body, i + 3)
                val value = r.read().toInt()
                if (r.pos < body.size && (body[r.pos].toInt() and 0xFF) == 108) { // i32.rem_u
                    transformEnd = i
                    step = value
                    break
                }
            }
            i++
        }
        if (transformEnd < 0) throw IllegalStateException("WASM keystream not found")
        val code = body.copyOfRange(transformStart, transformEnd)

        val transform: (Int) -> Int = { inputByte ->
            var local = inputByte and 0xFF
            val stack = ArrayDeque<Int>()
            var p = 0
            while (p < code.size) {
                val opcode = code[p].toInt() and 0xFF
                p++
                when (opcode) {
                    32 -> { // local.get
                        val r = LebReader(code, p)
                        val li = r.read().toInt()
                        p = r.pos
                        stack.addLast(if (li == 6) local else 0)
                    }
                    33 -> { // local.set
                        val r = LebReader(code, p)
                        val li = r.read().toInt()
                        p = r.pos
                        val v = stack.removeLast()
                        if (li == 6) local = v and 0xFF
                    }
                    65 -> { // i32.const (unsigned LEB, as JS)
                        val r = LebReader(code, p)
                        stack.addLast(r.read().toInt())
                        p = r.pos
                    }
                    106, 107, 113, 114, 115, 116, 118 -> {
                        val right = stack.removeLast()
                        val left = stack.removeLast()
                        stack.addLast(
                            when (opcode) {
                                106 -> (left + right) and 0xFF
                                107 -> (left - right + 256) and 0xFF
                                113 -> left and right and 0xFF
                                114 -> (left or right) and 0xFF
                                115 -> (left xor right) and 0xFF
                                116 -> (left shl (right and 7)) and 0xFF
                                else -> (left ushr (right and 7)) and 0xFF // 118 shr_u
                            },
                        )
                    }
                    else -> Unit // unknown opcode: skipped, as proven
                }
            }
            local
        }
        return step to transform
    }

    private fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        outer@ for (i in 0..haystack.size - needle.size) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return i
        }
        return -1
    }
}
