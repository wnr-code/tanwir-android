package com.tanwir.majelisdisplay.ui.onboarding

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.majelisdisplay.domain.Brand
import com.tanwir.majelisdisplay.ui.common.BrandMark
import com.tanwir.majelisdisplay.ui.guide.IlustrasiPanduan
import com.tanwir.majelisdisplay.ui.guide.JenisIlustrasi
import com.tanwir.majelisdisplay.ui.common.PrimaryButton

/**
 * Satu langkah panduan memulai: judul, penjelasan singkat, tindakan konkret,
 * dan letak menunya di aplikasi.
 */
data class OnboardingStep(
    val title: String,
    val summary: String,
    val actions: List<String>,
    val menu: String,
    val icon: ImageVector,
    /** Ilustrasi vektor bergerak yang menjelaskan langkah ini. */
    val ilustrasi: JenisIlustrasi
)

/** Sembilan langkah dari "belum punya apa-apa" sampai acara selesai & rekap. */
val onboardingSteps: List<OnboardingStep> = listOf(
    OnboardingStep(
        title = "1. Buat acara",
        summary = "Acara adalah wadah untuk agenda, slide, dan seluruh tampilan satu majelis.",
        actions = listOf(
            "Tekan tombol \"Acara Baru\" di Beranda.",
            "Isi nama acara, tanggal, dan lokasi (nama pemateri opsional).",
            "Simpan — acara tersimpan sebagai Draf dan bisa disunting kapan saja."
        ),
        menu = "Beranda → Acara Baru",
        icon = Icons.Filled.CalendarMonth,
        ilustrasi = JenisIlustrasi.ACARA,
    ),
    OnboardingStep(
        title = "2. Susun agenda & timer",
        summary = "Agenda mengurutkan sesi (pembukaan, tilawah, materi, penutup) beserta durasinya.",
        actions = listOf(
            "Buka acara → tab Agenda.",
            "Tambah item, isi judul & durasi (menit).",
            "Tandai satu item sebagai Aktif agar slide mengikuti otomatis saat sesi berjalan."
        ),
        menu = "Acara → Agenda",
        icon = Icons.Filled.Timer,
        ilustrasi = JenisIlustrasi.AGENDA,
    ),
    OnboardingStep(
        title = "3. Pilih & susun slide",
        summary = "Slide adalah halaman yang tampil di layar TV. Mulai dari template agar cepat.",
        actions = listOf(
            "Buka Studio untuk memilih template siap pakai, lalu \"Buat acara dengan template ini\".",
            "Atau di acara → tab Slide → tambah slide, pilih tata letak (teks, ayat, jadwal, gambar, video).",
            "Urutkan slide dengan menyeret, dan isi teks Arab bila perlu (font bisa diunduh dari Pengaturan)."
        ),
        menu = "Navigasi bawah → Studio · Acara → Slide",
        icon = Icons.Filled.LiveTv,
        ilustrasi = JenisIlustrasi.SLIDE,
    ),
    OnboardingStep(
        title = "4. Rapikan tampilan & brand",
        summary = "Warna, tema, dan identitas organisasi membuat layar terlihat menyatu.",
        actions = listOf(
            "Buka Studio Tema untuk memilih tema (default: Soft Tactile) dan mengatur warna aksen.",
            "Isi Brand Kit: nama majelis, tagline, logo, dan warna — dipakai otomatis di acara baru.",
            "Gunakan mode gelap bila ruangan redup agar tidak menyilaukan jamaah."
        ),
        menu = "Pengaturan → Brand Kit / Tema",
        icon = Icons.Filled.Palette,
        ilustrasi = JenisIlustrasi.SLIDE,
    ),
    OnboardingStep(
        title = "5. Siapkan media",
        summary = "Gambar, video, dan audio disimpan di perangkat — tidak butuh internet.",
        actions = listOf(
            "Buka Media, lalu impor dari galeri/berkas.",
            "Perhatikan batas penyimpanan adaptif (aplikasi menolak berkas yang membuat HP penuh).",
            "Pilih media saat menyunting slide (latar, gambar, video, atau audio)."
        ),
        menu = "Navigasi bawah → Media",
        icon = Icons.Filled.PhotoLibrary,
        ilustrasi = JenisIlustrasi.MEDIA,
    ),
    OnboardingStep(
        title = "6. Tayangkan di layar",
        summary = "Layar presentasi menampilkan jam, tanggal hijriah, agenda, timer, filmstrip, dan teks berjalan.",
        actions = listOf(
            "Di halaman acara, tekan \"Tayangkan\".",
            "Ketuk layar untuk memunculkan bilah kendali (slide berikutnya/sebelumnya, layar hitam, teks darurat).",
            "Aktifkan teks berjalan & timer dari tab Teks Berjalan / panel kendali."
        ),
        menu = "Acara → Tayangkan",
        icon = Icons.Filled.PlayArrow,
        ilustrasi = JenisIlustrasi.RUNNING
    ),
    OnboardingStep(
        title = "7. Kendalikan dari HP lain",
        summary = "Remote operator bekerja lewat Wi-Fi lokal tanpa internet.",
        actions = listOf(
            "Pastikan HP operator & HP layar berada di Wi-Fi yang sama.",
            "Buka Remote, pindai QR atau masukkan kode pairing yang tampil di layar.",
            "Gunakan tombol pindah slide, permainan, dan kendali siaran dari HP."
        ),
        menu = "Navigasi bawah → Remote",
        icon = Icons.Filled.SettingsRemote,
        ilustrasi = JenisIlustrasi.REMOTE,
    ),
    OnboardingStep(
        title = "8. Undian, voting & skor",
        summary = "Hidupkan sesi interaktif: roda undian, voting penonton lewat QR, dan papan skor.",
        actions = listOf(
            "Tambahkan slide Undian / Voting / Papan Skor saat menyusun slide.",
            "Putar roda, tambah suara, atau ubah skor dari bilah kendali bawah.",
            "Untuk gladi bersih, aktifkan Mode Latihan (ikon topi) — hasil tidak disimpan."
        ),
        menu = "Layar presentasi → bilah kendali bawah",
        icon = Icons.Filled.Casino,
        ilustrasi = JenisIlustrasi.UNDIAN,
    ),
    OnboardingStep(
        title = "9. Tutup acara & simpan rekap",
        summary = "Rekap mencatat hasil dan siapa melakukan apa, siap dibagikan atau diarsipkan.",
        actions = listOf(
            "Tekan \"Ringkasan acara\": bagikan teks, ekspor CSV, atau tetap tayang.",
            "CSV memuat hasil, jejak aksi, dan blok RINGKASAN partisipasi.",
            "Aktifkan cadangan otomatis harian di Pengaturan agar data aman."
        ),
        menu = "Layar presentasi → Ringkasan · Pengaturan → Cadangan",
        icon = Icons.Filled.Insights,
        ilustrasi = JenisIlustrasi.LAPORAN,
    )
)

/** Penanda "panduan awal sudah dilihat" — disimpan lokal, bukan di basis data. */
object FirstRunGuide {

    private const val PREFS = "first_run"
    private const val KEY = "onboarding_done"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun shouldShow(context: Context): Boolean = !prefs(context).getBoolean(KEY, false)

    fun markDone(context: Context) {
        prefs(context).edit().putBoolean(KEY, true).apply()
    }

    /** Untuk tombol "Putar ulang petunjuk" di Pengaturan. */
    fun reset(context: Context) {
        prefs(context).edit().putBoolean(KEY, false).apply()
    }
}

/**
 * Panduan memulai layar penuh: 9 langkah berurutan, bisa dilewati kapan saja.
 * Ditampilkan otomatis sekali pada pemasangan pertama (lihat [FirstRunGuide]).
 */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    val step = onboardingSteps[index.coerceIn(0, onboardingSteps.lastIndex)]
    val isLast = index >= onboardingSteps.lastIndex

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "${Brand.NAME} · ${Brand.NAME_ARABIC}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        Brand.TAGLINE,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onFinish) { Text("Lewati") }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / onboardingSteps.size },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Langkah ${index + 1} dari ${onboardingSteps.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(12.dp))

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Ilustrasi vektor bergerak: menjelaskan langkah ini sebelum teks.
                IlustrasiPanduan(
                    jenis = step.ilustrasi,
                    tinggi = 150.dp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            step.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            step.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            step.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                step.actions.forEach { action ->
                    Row(Modifier.padding(bottom = 8.dp)) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(action, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Menu: ${step.menu}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Tips: semua fitur inti bekerja tanpa internet; internet hanya dipakai untuk " +
                        "mengunduh font dan mengirim laporan bug.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = index > 0,
                    onClick = { if (index > 0) index-- }
                ) { Text("Sebelumnya") }
                PrimaryButton(
                    text = if (isLast) "Mulai pakai aplikasi" else "Lanjut",
                    onClick = {
                        if (isLast) onFinish() else index++
                    }
                )
            }
        }
    }
}
