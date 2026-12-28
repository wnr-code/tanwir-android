package com.tanwir.studio.ui.common

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tanwir.studio.domain.JenisStream
import com.tanwir.studio.domain.SumberStream

/**
 * Pemutar **sematan media sosial** (Iterasi 90).
 *
 * YouTube, Facebook, Instagram, TikTok, Vimeo, Dailymotion, Twitch, dan Vidio
 * tidak mengizinkan aplikasi lain menarik aliran videonya langsung. Yang mereka
 * izinkan adalah **halaman sematan** (embed) mereka dipasang di dalam aplikasi.
 * Karena itu tautan seperti ini diputar di dalam [WebView]: gambar dan suara
 * tetap keluar, cara resmi, dan tidak cepat rusak seperti menambal alamat stream.
 *
 * Sifat penting (sama dengan [PemutarStream] ExoPlayer):
 *  - **autoplay** sedapat mungkin: `mediaPlaybackRequiresUserGesture = false`
 *    dan `autoplay=1` di alamat sematan. Sebagian platform tetap menuntut satu
 *    ketukan — karena itu ada keterangan "ketuk layar bila belum berjalan",
 *    bukan layar hitam tanpa penjelasan;
 *  - **bisu** dari operator diteruskan ke pemutar platform (perintah mute),
 *    tanpa memuat ulang halaman sehingga tayangan tidak terhenti;
 *  - **tahan gangguan**: halaman gagal dimuat → alasan berbahasa manusia +
 *    "Coba lagi".
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PemutarSematan(
    url: String,
    modifier: Modifier = Modifier,
    bisu: Boolean = false,
    mediaTick: Int = 0,
    onGalat: (String) -> Unit = {}
) {
    // Alamat dihitung sekali per tautan: keadaan bisu awal sudah ikut di
    // alamat, sedangkan perubahan bisu berikutnya dikirim sebagai perintah
    // (tanpa memuat ulang halaman — tayangan tidak terhenti).
    val alamat = remember(url) { SumberStream.embedUrl(url, bisu) }
    val jenis = remember(url) { SumberStream.jenis(url) }
    val percobaan = remember(url) { mutableStateOf(0) }
    val galat = remember(url) { mutableStateOf("") }
    val memuat = remember(url) { mutableStateOf(true) }
    val pemutar by rememberUpdatedState(onGalat)
    var webview by remember(url) { mutableStateOf<WebView?>(null) }

    // Putar/jeda dari remote: kirim perintah ke pemutar platform. Tidak memuat
    // ulang halaman — tayangan langsung berhenti/lanjut di titik yang sama.
    LaunchedEffect(mediaTick) {
        if (mediaTick <= 0) return@LaunchedEffect
        webview?.jalankanJs(perintahPutarJeda())
    }

    // Bisu berubah: kirim perintah mute/unmute ke iframe pemutar (YouTube,
    // Vimeo, Dailymotion, Twitch mendukung postMessage). Pemutar lain memakai
    // tombol suara di dalam halamannya sendiri.
    LaunchedEffect(bisu) {
        webview?.jalankanJs(perintahBisu(bisu))
    }

    if (alamat == null) {
        KotakPesan(
            pesan = SumberStream.petunjuk(jenis).ifBlank {
                "Tautan ini tidak bisa disemati di dalam aplikasi."
            },
            nama = SumberStream.namaTampil(url),
            onCobaLagi = null,
            modifier = modifier
        )
        return
    }

    Box(modifier.background(Color.Black)) {
        key(percobaan.value) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.siapkanSematan()
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: Bitmap?
                            ) {
                                memuat.value = true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                memuat.value = false
                                // Autoplay di dalam iframe: tekan tombol putar
                                // yang tersedia bila platform menahannya.
                                view?.jalankanJs(perintahAutoplay() + perintahBisu(bisu))
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                // Hanya galat halaman utama yang dilaporkan; iklan
                                // atau aset kecil yang gagal tidak boleh mematikan
                                // tayangan.
                                if (request?.isForMainFrame != true) return
                                val pesan = "Halaman ${JenisStream.label(jenis)} gagal dimuat. " +
                                    "Periksa Wi-Fi/internet, lalu coba lagi."
                                galat.value = pesan
                                memuat.value = false
                                pemutar(pesan)
                            }
                        }
                        loadUrl(alamat)
                    }
                },
                // Halaman hanya dimuat sekali di `factory`; bila gagal, kotak
                // "Coba lagi" membangun ulang WebView lewat `key(percobaan)`.
                update = { view -> webview = view },
                onRelease = { view ->
                    runCatching {
                        view.stopLoading()
                        view.loadUrl("about:blank")
                        view.destroy()
                    }
                    if (webview === view) webview = null
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (galat.value.isNotBlank()) {
            KotakPesan(
                pesan = galat.value,
                nama = SumberStream.namaTampil(url),
                onCobaLagi = {
                    galat.value = ""
                    memuat.value = true
                    percobaan.value++
                },
                modifier = Modifier.fillMaxSize()
            )
        } else if (memuat.value) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFFFC24B),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Membuka pemutar ${JenisStream.label(jenis)}…",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        // Keterangan jujur, bukan layar bisu: sebagian platform menuntut satu
        // ketukan sebelum suara/gambar berjalan.
        if (!memuat.value && galat.value.isBlank()) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 8.dp, end = 8.dp, bottom = 26.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ketuk layar bila video belum berjalan",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/** Kotak pesan hitam berisi alasan + (bila ada) tombol coba lagi. */
@Composable
private fun KotakPesan(
    pesan: String,
    nama: String,
    onCobaLagi: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = Color(0xFFFFC24B),
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            pesan,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        if (nama.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                nama,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
        if (onCobaLagi != null) {
            TextButton(onClick = onCobaLagi) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text("Coba lagi", color = Color(0xFFFFC24B), fontSize = 12.sp)
            }
        }
    }
}

/** Setelan WebView yang dibutuhkan semua halaman sematan. */
private fun WebSettings.siapkanSematan() {
    javaScriptEnabled = true
    domStorageEnabled = true
    // Autoplay: tanpa ini semua platform menolak berjalan sendiri.
    mediaPlaybackRequiresUserGesture = false
    loadWithOverviewMode = true
    useWideViewPort = true
    setSupportZoom(false)
    builtInZoomControls = false
    displayZoomControls = false
    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    // Sebagian platform menolak pengguna yang dikenali sebagai WebView
    // ("; wv" pada user-agent). Dihilangkan supaya halaman sematan mau tampil.
    userAgentString?.let { ua ->
        if (ua.contains("; wv")) userAgentString = ua.replace("; wv", "")
    }
}

private fun WebView.jalankanJs(skrip: String) {
    runCatching { evaluateJavascript(skrip, null) }
}

/**
 * Perintah putar/jeda untuk pemutar sematan. YouTube & Vimeo punya API
 * postMessage; pemutar lain memakai elemen `<video>` di halamannya sendiri.
 */
private fun perintahPutarJeda(): String = """
(function(){
  function kirim(f){ try{ f.contentWindow.postMessage(JSON.stringify(f.pesan),'*'); }catch(e){} }
  var iframes = document.querySelectorAll('iframe');
  for (var i=0;i<iframes.length;i++){
    var d = iframes[i].src || '';
    if (d.indexOf('youtube')>=0 || d.indexOf('youtu.be')>=0){
      kirim({contentWindow:iframes[i].contentWindow, pesan:{event:'command', func:'playVideo', args:[]}});
    } else if (d.indexOf('vimeo')>=0){
      kirim({contentWindow:iframes[i].contentWindow, pesan:{method:'play'}});
    }
  }
  var v = document.querySelectorAll('video');
  for (var j=0;j<v.length;j++){ try{ if (v[j].paused) v[j].play(); else v[j].pause(); }catch(e){} }
})();
""".trimIndent()

/** Perintah bisu/tidak bisu tanpa memuat ulang halaman. */
private fun perintahBisu(bisu: Boolean): String {
    val yt = if (bisu) "mute" else "unMute"
    val vimeo = if (bisu) 0 else 1
    return """
(function(){
  var iframes = document.querySelectorAll('iframe');
  for (var i=0;i<iframes.length;i++){
    var d = iframes[i].src || '';
    try {
      if (d.indexOf('youtube')>=0 || d.indexOf('youtu.be')>=0){
        iframes[i].contentWindow.postMessage(JSON.stringify({event:'command', func:'$yt', args:[]}),'*');
      } else if (d.indexOf('vimeo')>=0){
        iframes[i].contentWindow.postMessage(JSON.stringify({method:'setVolume', value:$vimeo}),'*');
      }
    } catch(e){}
  }
  var v = document.querySelectorAll('video');
  for (var j=0;j<v.length;j++){ try{ v[j].muted = $bisu; }catch(e){} }
})();
""".trimIndent()
}

/** Coba mulai tayangan sendiri setelah halaman selesai dimuat. */
private fun perintahAutoplay(): String = """
(function(){
  var v = document.querySelectorAll('video');
  for (var i=0;i<v.length;i++){
    try { v[i].play(); } catch(e){}
  }
})();
""".trimIndent()
