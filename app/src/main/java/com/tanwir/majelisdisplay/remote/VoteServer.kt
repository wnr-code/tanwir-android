package com.tanwir.majelisdisplay.remote

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.concurrent.thread
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

/** Data voting yang ditampilkan ke penonton lewat browser HP masing-masing. */
@Serializable
data class PublicVotePayload(
    val active: Boolean = false,
    /** Judul pertanyaan voting yang sedang tampil di layar. */
    val title: String = "",
    val subtitle: String = "",
    /** Label pilihan (A, B, C, …). */
    val labels: List<String> = emptyList(),
    val counts: List<Int> = emptyList(),
    val total: Int = 0,
    /** Token perangkat penonton (dipakai halaman untuk tahu sudah memilih atau belum). */
    val token: String = "",
    val alreadyVoted: Boolean = false
)

/** Hasil kiriman suara: pesan galat (null = suara diterima). */
data class VoteSubmitResult(val ok: Boolean, val error: String = "")

/**
 * Server HTTP kecil (tanpa dependensi tambahan) untuk **voting penonton**.
 *
 * Penonton memindai QR di layar → membuka `http://<ip-hp-presentasi>:8081` di browser
 * → memilih opsi → hasil langsung berubah di layar TV. Semua berjalan di Wi-Fi lokal;
 * tidak ada data yang keluar ke internet. Satu perangkat = satu suara (berbasis token
 * yang disimpan di browser penonton). Reset suara dari operator mengosongkan token.
 */
class VoteServer(
    private val port: Int = DEFAULT_VOTE_PORT,
    private val stateProvider: () -> PublicVotePayload,
    private val onSubmit: (index: Int, token: String) -> VoteSubmitResult
) {

    private var serverSocket: ServerSocket? = null

    @Volatile
    private var running = false

    /** Token perangkat yang sudah memilih pada sesi voting ini. */
    private val votedTokens = CopyOnWriteArraySet<String>()

    val isRunning: Boolean get() = running

    /**
     * Membuka server di thread latar (bukan main thread: Android melarang operasi
     * jaringan di thread UI). [onReady] dipanggil dengan hasil percobaan membuka port.
     */
    fun start(onReady: ((Boolean) -> Unit)? = null) {
        if (running) {
            onReady?.invoke(true)
            return
        }
        running = true
        thread(isDaemon = true, name = "vote-server") {
            val socket = runCatching { ServerSocket(port) }.getOrNull()
            if (socket == null) {
                running = false
                onReady?.invoke(false)
                return@thread
            }
            serverSocket = socket
            onReady?.invoke(true)
            while (running) {
                val client = runCatching { socket.accept() }.getOrNull() ?: break
                thread(isDaemon = true, name = "vote-conn") { handle(client) }
            }
        }
    }

    fun stop() {
        running = false
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    /** Dipanggil operator saat suara direset: token dikosongkan agar bisa memilih lagi. */
    fun clearVotes() {
        votedTokens.clear()
    }

    private fun handle(socket: Socket) {
        try {
            socket.soTimeout = 5_000
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val requestLine = reader.readLine() ?: return
            val parts = requestLine.split(" ")
            val method = parts.getOrNull(0).orEmpty()
            val rawTarget = parts.getOrNull(1).orEmpty()

            var cookieToken = ""
            while (true) {
                val line = reader.readLine() ?: break
                if (line.isEmpty()) break
                if (line.startsWith("Cookie:", ignoreCase = true)) {
                    cookieToken = parseCookie(line.substringAfter(':').trim())
                }
            }

            val path = rawTarget.substringBefore('?')
            val query = parseQuery(rawTarget.substringAfter('?', ""))

            val token = query["t"].orEmpty().ifBlank { cookieToken }
            if (token.isNotBlank()) query["t"] = token

            when {
                method == "GET" && (path == "/" || path == "/index.html") ->
                    respond(socket.getOutputStream(), "200 OK", "text/html; charset=utf-8", PAGE_HTML)

                method == "GET" && path == "/api/state" ->
                    respondJson(socket.getOutputStream(), stateJson(query["t"].orEmpty()))

                method == "POST" && path == "/api/vote" -> {
                    val index = query["i"]?.toIntOrNull() ?: -1
                    respondJson(socket.getOutputStream(), submit(index, query["t"].orEmpty()))
                }

                method == "GET" && path == "/api/vote" -> {
                    // Tautan langsung (mis. dari QR lama) tetap dilayani.
                    val index = query["i"]?.toIntOrNull() ?: -1
                    respondJson(socket.getOutputStream(), submit(index, query["t"].orEmpty()))
                }

                else -> respond(
                    socket.getOutputStream(), "404 Not Found", "text/plain; charset=utf-8",
                    "Tidak ditemukan"
                )
            }
        } catch (e: Exception) {
            // Koneksi terputus atau permintaan tidak valid: abaikan, server tetap hidup.
        } finally {
            runCatching { socket.close() }
        }
    }

    private fun submit(index: Int, token: String): String {
        if (index < 0) return voteResponse(false, "Pilihan tidak dikenal.")
        if (token.isBlank()) return voteResponse(false, "Token perangkat tidak ditemukan.")
        if (votedTokens.contains(token)) return voteResponse(false, "Suara Anda sudah tercatat.")
        val state = stateProvider()
        if (!state.active) return voteResponse(false, "Belum ada sesi voting yang dibuka.")
        if (index >= state.labels.size) return voteResponse(false, "Pilihan tidak tersedia.")
        val result = onSubmit(index, token)
        if (result.ok) {
            votedTokens.add(token)
            return voteResponse(true, "")
        }
        return voteResponse(false, result.error.ifBlank { "Suara gagal direkam." })
    }

    private fun stateJson(token: String): String {
        val state = stateProvider()
        val payload = state.copy(
            token = token,
            alreadyVoted = token.isNotBlank() && votedTokens.contains(token),
            total = state.counts.sum()
        )
        return RemoteJson.encodeToString(payload)
    }

    private fun voteResponse(ok: Boolean, error: String): String =
        "{\"ok\":$ok,\"error\":\"${escape(error)}\"}"

    private fun respond(out: OutputStream, status: String, type: String, body: String) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val header = buildString {
            append("HTTP/1.1 ").append(status).append("\r\n")
            append("Content-Type: ").append(type).append("\r\n")
            append("Content-Length: ").append(bytes.size).append("\r\n")
            append("Cache-Control: no-store\r\n")
            append("Connection: close\r\n\r\n")
        }
        out.write(header.toByteArray(Charsets.UTF_8))
        out.write(bytes)
        out.flush()
    }

    private fun respondJson(out: OutputStream, json: String) =
        respond(out, "200 OK", "application/json; charset=utf-8", json)

    private fun parseCookie(header: String): String {
        val pair = header.split(';').map { it.trim() }
            .firstOrNull { it.startsWith("tanwir_vote=") } ?: return ""
        return pair.substringAfter('=')
    }

    private fun parseQuery(raw: String): MutableMap<String, String> {
        val map = mutableMapOf<String, String>()
        if (raw.isBlank()) return map
        raw.split('&').forEach { part ->
            if (part.isBlank()) return@forEach
            val key = part.substringBefore('=')
            val value = if (part.contains('=')) part.substringAfter('=') else ""
            map[URLDecoder.decode(key, "UTF-8")] = URLDecoder.decode(value, "UTF-8")
        }
        return map
    }

    private fun escape(text: String): String = text
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", " ")
        .replace("\r", " ")

    companion object {
        /** Halaman HTML voting; dimuat sekali, hasil diperbarui lewat /api/state. */
        private val PAGE_HTML: String = """
<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Voting — Tanwir</title>
<style>
  :root { color-scheme: light dark; }
  * { box-sizing: border-box; }
  body {
    margin: 0; min-height: 100vh; padding: 20px;
    font-family: system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
    background: linear-gradient(160deg, #F7F8F4, #E7EDE3);
    color: #16241C; display: flex; justify-content: center;
  }
  main { width: 100%; max-width: 520px; }
  .card {
    background: #FFFFFF; border-radius: 22px; padding: 20px;
    box-shadow: 0 10px 24px rgba(22,36,28,.12), inset 0 1px 0 #FFFFFF;
  }
  .eyebrow {
    font-size: 12px; letter-spacing: .12em; text-transform: uppercase;
    color: #1E7A57; font-weight: 700; margin-bottom: 6px;
  }
  h1 { font-size: 22px; margin: 0 0 4px; line-height: 1.25; }
  .sub { font-size: 13px; color: #5B6B62; margin-bottom: 14px; }
  .opt {
    display: block; width: 100%; text-align: left; margin-bottom: 10px;
    border: 1px solid #D6E0D8; border-radius: 16px; padding: 14px 16px;
    background: #FBFCFA; font-size: 16px; color: #16241C; font-weight: 600;
    transition: transform .12s ease, box-shadow .12s ease;
  }
  .opt:active { transform: translateY(1px); box-shadow: inset 0 2px 6px rgba(0,0,0,.08); }
  .opt .meta { display: block; font-size: 12px; font-weight: 500; color: #5B6B62; margin-top: 6px; }
  .bar { height: 8px; border-radius: 999px; background: #E7EDE3; overflow: hidden; margin-top: 8px; }
  .bar > i { display: block; height: 8px; background: #1E7A57; border-radius: 999px; }
  .note { font-size: 12px; color: #5B6B62; margin-top: 12px; text-align: center; }
  .ok { background: #E7F4EE; color: #145C41; border-radius: 14px; padding: 12px; font-size: 14px; }
  .err { background: #FDECEC; color: #8A1C1C; border-radius: 14px; padding: 12px; font-size: 14px; }
  .pill { display:inline-block; background:#1E7A57; color:#fff; border-radius:999px;
          padding:4px 10px; font-size:12px; font-weight:700; }
</style>
</head>
<body>
<main>
  <div class="card">
    <div class="eyebrow">Voting Penonton</div>
    <h1 id="title">Menunggu sesi voting…</h1>
    <div class="sub" id="subtitle">Pastikan HP tersambung ke Wi-Fi yang sama dengan layar.</div>
    <div id="content"></div>
    <div class="note">Satu perangkat satu suara · data hanya di jaringan lokal</div>
  </div>
</main>
<script>
(function () {
  var KEY = 'tanwir_vote_token';
  var token = localStorage.getItem(KEY);
  if (!token) {
    token = Math.random().toString(36).slice(2) + Date.now().toString(36);
    localStorage.setItem(KEY, token);
  }
  var voted = false;

  function esc(s) {
    return String(s).replace(/[&<>"']/g, function (c) {
      return ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c];
    });
  }

  function render(state) {
    document.getElementById('title').textContent = state.title || 'Menunggu sesi voting…';
    document.getElementById('subtitle').textContent =
      (state.subtitle ? state.subtitle + ' · ' : '') + (state.total || 0) + ' suara masuk';
    var box = document.getElementById('content');
    if (!state.active) {
      box.innerHTML = '<div class="err">Belum ada voting yang dibuka di layar. Tunggu instruksi pembawa acara.</div>';
      return;
    }
    if (voted || state.alreadyVoted) {
      box.innerHTML = '<div class="ok">Suara Anda sudah tercatat. Terima kasih!</div>' + bars(state);
      return;
    }
    box.innerHTML = state.labels.map(function (label, i) {
      return '<button class="opt" data-i="' + i + '">' + esc(label) + '</button>';
    }).join('') + bars(state);
    Array.prototype.forEach.call(box.querySelectorAll('.opt'), function (btn) {
      btn.addEventListener('click', function () {
        var i = btn.getAttribute('data-i');
        fetch('/api/vote?i=' + i + '&t=' + encodeURIComponent(token), { method: 'POST' })
          .then(function (r) { return r.json(); })
          .then(function (res) {
            if (res.ok) { voted = true; }
            refresh();
          })
          .catch(function () {});
      });
    });
  }

  function bars(state) {
    if (!state.total) return '';
    var width = 0;
    return state.labels.map(function (label, i) {
      var c = state.counts[i] || 0;
      var pct = Math.round((c / state.total) * 100);
      return '<div class="opt" style="cursor:default">' + esc(label) +
        '<span class="meta">' + pct + '% · ' + c + ' suara</span>' +
        '<div class="bar"><i style="width:' + pct + '%"></i></div></div>';
    }).join('');
  }

  function refresh() {
    fetch('/api/state?t=' + encodeURIComponent(token), { cache: 'no-store' })
      .then(function (r) { return r.json(); })
      // alreadyVoted dari server adalah sumber kebenaran: saat operator menekan
      // Reset, penonton bisa memilih lagi tanpa perlu memuat ulang halaman.
      .then(function (s) { voted = !!s.alreadyVoted; render(s); })
      .catch(function () {});
  }

  refresh();
  setInterval(refresh, 2000);
})();
</script>
</body>
</html>
        """.trimIndent()
    }
}
