package com.tanwir.studio.ui.guide

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tanwir.studio.ui.common.InfoHint
import com.tanwir.studio.ui.common.SoftCard

/**
 * Gambar panduan koneksi (dibuat vektor di aplikasi — tajam di semua layar,
 * tanpa berkas gambar, tetap 100% offline).
 *
 * Setiap diagram menampilkan: perangkat kiri → jalur → perangkat kanan,
 * dengan ikon yang sama seperti di aplikasi agar mudah dikenali.
 */
enum class ConnectionKind {
    HDMI_TV,
    CAST_WIRELESS,
    EXTERNAL_DISPLAY,
    REMOTE_QR,
    OBS_OVERLAY,
    ANDROID_TV_DPAD,
    /** Kamera HP 2 dikirim ke layar TV lewat Wi-Fi lokal. */
    CAMERA_PHONE2,
    /** Satu HP operator mengendalikan beberapa layar sekaligus. */
    MULTI_LAYAR,
    /** Beberapa kamera tampil di satu layar (kamera HP layar + kamera HP operator). */
    MULTI_KAMERA,
    /** Penonton memilih lewat browser HP di Wi-Fi lokal. */
    VOTING_PENONTON
}

private data class ConnectionSpec(
    val kind: ConnectionKind,
    val title: String,
    val leftIcon: ImageVector,
    val rightIcon: ImageVector,
    val leftLabel: String,
    val rightLabel: String,
    val bridge: String,
    val steps: List<String>,
    val info: String
)

private fun specOf(kind: ConnectionKind): ConnectionSpec = when (kind) {
    ConnectionKind.HDMI_TV -> ConnectionSpec(
        kind = kind,
        title = "HP → TV lewat kabel HDMI",
        leftIcon = Icons.Rounded.PhoneAndroid,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP Tanwir",
        rightLabel = "TV / Proyektor",
        bridge = "Adaptor USB-C → HDMI",
        steps = listOf(
            "Colok adaptor USB-C → HDMI ke HP, lalu kabel HDMI ke TV.",
            "Pilih sumber (source) HDMI yang benar di TV.",
            "Buka acara → Layar Presentasi: tampilan otomatis pindah ke TV,",
            "HP tetap menjadi konsol operator (kontrol slide, timer, teks berjalan)."
        ),
        info = "Kabel berfungsi tanpa internet. Suara bisa ikut lewat HDMI " +
            "tergantung TV — atur volume di TV."
    )
    ConnectionKind.CAST_WIRELESS -> ConnectionSpec(
        kind = kind,
        title = "HP → TV nirkabel (Cast / Miracast)",
        leftIcon = Icons.Rounded.Cast,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP Tanwir",
        rightLabel = "Smart TV",
        bridge = "Wi-Fi yang sama",
        steps = listOf(
            "Pastikan HP dan TV tersambung ke Wi-Fi/jaringan yang sama.",
            "Aktifkan Cast / Smart View / Screen Mirroring dari panel HP.",
            "Pilih nama TV, lalu buka Layar Presentasi di Tanwir.",
            "Gunakan mode layar penuh agar tidak ada bilah status di TV."
        ),
        info = "Nirkabel butuh jaringan stabil; untuk acara besar kabel HDMI " +
            "lebih aman karena tanpa jeda."
    )
    ConnectionKind.EXTERNAL_DISPLAY -> ConnectionSpec(
        kind = kind,
        title = "Layar eksternal (dua layar berbeda isi)",
        leftIcon = Icons.Rounded.Devices,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP: kontrol",
        rightLabel = "TV: slide",
        bridge = "Android multi-display",
        steps = listOf(
            "Sambungkan TV (HDMI/cast) — Android mengenalinya sebagai layar kedua.",
            "Tanwir menampilkan slide penuh di TV dan panel kontrol di HP.",
            "Semua overlay (lower third, timer, agenda, teks berjalan) tetap tampil di TV.",
            "Papan skor bisa diubah dari HP dan langsung berubah di TV."
        ),
        info = "Dukungan layar kedua bergantung perangkat; sebagian HP menampilkan " +
            "cermin layar (bukan dua isi berbeda)."
    )
    ConnectionKind.REMOTE_QR -> ConnectionSpec(
        kind = kind,
        title = "Remote operator lewat QR",
        leftIcon = Icons.Rounded.QrCode2,
        rightIcon = Icons.Rounded.SettingsRemote,
        leftLabel = "Layar presentasi",
        rightLabel = "HP operator",
        bridge = "Kode QR + 6 digit",
        steps = listOf(
            "Di Layar Presentasi, ketuk ikon QR: muncul kode QR + kode 6 digit.",
            "Di HP operator: menu Remote → Pindai QR, atau Cari Otomatis di Wi-Fi sama.",
            "Masukkan kode 6 digit bila diminta.",
            "Operator bisa: pindah slide, timer, layar hitam, mode darurat, teks berjalan."
        ),
        info = "Remote bekerja di jaringan lokal yang sama, tanpa internet. " +
            "Beberapa HP operator dapat terhubung sekaligus."
    )
    ConnectionKind.OBS_OVERLAY -> ConnectionSpec(
        kind = kind,
        title = "Overlay siaran ke OBS",
        leftIcon = Icons.Rounded.Videocam,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "Layar Tanwir",
        rightLabel = "OBS Studio",
        bridge = "Window / Virtual Camera",
        steps = listOf(
            "Tampilkan slide/overlay Tanwir dalam mode layar penuh (16:9).",
            "Di OBS: Sources → Window Capture → pilih jendela Tanwir.",
            "Alternatif: Virtual Camera HP/tablet sebagai sumber kamera.",
            "Atur posisi bawah layar untuk lower third; running text tetap bergerak."
        ),
        info = "Tanwir menyiapkan TAMPILAN siaran; pengiriman ke YouTube/Facebook " +
            "dilakukan OBS/platform, bukan oleh Tanwir."
    )
    ConnectionKind.CAMERA_PHONE2 -> ConnectionSpec(
        kind = kind,
        title = "Kamera HP 2 tampil di TV (Wi-Fi lokal)",
        leftIcon = Icons.Rounded.Videocam,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP 2: kamera",
        rightLabel = "TV: jendela kecil",
        bridge = "Remote (Wi-Fi sama)",
        steps = listOf(
            "HP 1 menayangkan acara seperti biasa (HP 1 yang menempel ke TV).",
            "Di HP 2: buka Remote → sambungkan ke HP 1 (QR atau kode 6 digit).",
            "Nyalakan \"Kirim kamera HP ini ke layar\" — izinkan kamera sekali.",
            "Jendela kamera muncul di TV di atas slide; slide tetap bisa dipindah dari HP 2.",
            "Matikan sakelar itu (atau tutup aplikasi) untuk menghentikan kamera."
        ),
        info = "Gambar dikirim ±5 kali per detik dengan ukuran kecil agar Wi-Fi lokal tetap " +
            "lancar; tanpa internet dan tanpa server tambahan. Cocok untuk menyorot pembicara " +
            "atau suasana jamaah."
    )
    ConnectionKind.MULTI_LAYAR -> ConnectionSpec(
        kind = kind,
        title = "Satu remote, banyak layar (acara besar)",
        leftIcon = Icons.Rounded.Devices,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP operator",
        rightLabel = "Layar 1 · 2 · 3",
        bridge = "Wi-Fi lokal yang sama",
        steps = listOf(
            "Buka Remote → ketuk + (Tambah layar), isi nama & alamat layar.",
            "Ulangi untuk Layar 2 dan Layar 3 (setiap TV membuka Layar Presentasi).",
            "Tab \"Semua Layar\" menampilkan matriks: satu kartu per layar dengan statusnya.",
            "Ketuk satu kartu untuk mengendalikan layar itu saja (daya, slide, kamera).",
            "Tombol Sambungkan semua / Putuskan semua mengatur seluruh layar sekaligus."
        ),
        info = "Setiap layar punya sambungan sendiri, jadi acara besar tetap rapi: " +
            "proyektor utama, TV selasar, dan layar panitia dapat berbeda tampilan."
    )
    ConnectionKind.MULTI_KAMERA -> ConnectionSpec(
        kind = kind,
        title = "Banyak kamera dalam satu layar",
        leftIcon = Icons.Rounded.Videocam,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "Kamera layar + HP",
        rightLabel = "TV: dua jendela",
        bridge = "Remote (Wi-Fi sama)",
        steps = listOf(
            "Di remote ketuk ikon kamera (hijau) → Tambah kamera.",
            "Pilih kamera depan/belakang, lalu ketuk Kirim pada kamera yang dipakai.",
            "Nyalakan juga \"Kamera layar\" bila HP yang menempel TV ikut menyorot.",
            "Atur letak jendela (4 sudut) dan ukuran (S/M/L) agar tidak saling menutup.",
            "Pilih Hemat Wi-Fi bila jaringan sesak; pilih Tajam bila Wi-Fi lega."
        ),
        info = "Satu HP hanya dapat mengirim satu kamera pada satu waktu (kamera dipakai " +
            "bergantian), tetapi kamera HP layar dapat tampil bersamaan sehingga dua " +
            "jendela gambar tetap mungkin."
    )
    ConnectionKind.VOTING_PENONTON -> ConnectionSpec(
        kind = kind,
        title = "Voting penonton dari HP masing-masing",
        leftIcon = Icons.Rounded.PhoneAndroid,
        rightIcon = Icons.Rounded.Tv,
        leftLabel = "HP penonton",
        rightLabel = "TV: hasil suara",
        bridge = "Halaman web lokal",
        steps = listOf(
            "Buka slide Voting di layar presentasi.",
            "Di remote ketuk Voting → QR penonton, lalu tampilkan QR-nya.",
            "Penonton memindai QR dengan kamera HP — tanpa memasang aplikasi.",
            "Pilih jawaban di halaman yang terbuka; bilah hasil di TV langsung bergerak.",
            "Operator juga dapat menambah suara manual atau mengosongkan suara."
        ),
        info = "Berjalan hanya di Wi-Fi lokal (tanpa internet). Satu perangkat satu suara " +
            "per slide; hasil tersimpan bersama acara."
    )
    ConnectionKind.ANDROID_TV_DPAD -> ConnectionSpec(
        kind = kind,
        title = "Android TV / TV Box (D-pad)",
        leftIcon = Icons.Rounded.Tv,
        rightIcon = Icons.Rounded.SettingsRemote,
        leftLabel = "APK di TV",
        rightLabel = "Remote TV",
        bridge = "D-pad",
        steps = listOf(
            "Pasang APK Tanwir di Android TV / TV Box.",
            "Buka Layar Presentasi langsung di TV.",
            "Kanan/kiri = pindah slide; atas/bawah = pilih slide pada filmstrip.",
            "OK = putar/jeda; tombol kembali = keluar mode presentasi."
        ),
        info = "Tanpa HP sekalipun acara bisa berjalan; HP opsional untuk kendali jauh."
    )
}

/** Satu kartu panduan bergambar. */
@Composable
fun ConnectionGuideCard(kind: ConnectionKind, modifier: Modifier = Modifier) {
    val spec = specOf(kind)
    SoftCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(
                spec.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            ConnectionDiagram(spec)
            Spacer(Modifier.height(10.dp))
            spec.steps.forEach { step ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("•  ", style = MaterialTheme.typography.bodySmall)
                    Text(step, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(4.dp))
            InfoHint(spec.info)
        }
    }
}

/** Diagram: perangkat kiri → jalur (animasi) → perangkat kanan. */
@Composable
private fun ConnectionDiagram(spec: ConnectionSpec) {
    val transition = rememberInfiniteTransition(label = "flow")
    val flow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowValue"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeviceChip(spec.leftIcon, spec.leftLabel)
        Column(
            Modifier.weight(1f).padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrackDot(active = flow < 0.5f)
                Box(
                    Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                )
                TrackDot(active = flow >= 0.5f)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                spec.bridge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
        }
        DeviceChip(spec.rightIcon, spec.rightLabel)
    }
}

@Composable
private fun DeviceChip(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(78.dp)
        )
    }
}

@Composable
private fun TrackDot(active: Boolean) {
    Box(
        Modifier
            .size(7.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (active) MaterialTheme.colorScheme.primary
                else Color.Transparent
            )
    )
}
