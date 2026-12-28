package com.tanwir.studio.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.data.local.entity.SlideEntity

/** Posisi kartu info/iklan di atas tayangan. */
enum class OverlayPosition(val label: String) {
    BAWAH("Bawah"),
    ATAS("Atas"),
    KIRI_ATAS("Kiri atas"),
    KANAN_ATAS("Kanan atas")
}

/** Satu contoh siap pakai untuk mengisi kartu info/iklan dengan cepat. */
data class OverlayPreset(
    val label: String,
    val title: String,
    val text: String
)

val overlayPresets: List<OverlayPreset> = listOf(
    OverlayPreset("Infaq", "INFAQ & DONASI", "Transfer ke rekening panitia · konfirmasi ke 08xx"),
    OverlayPreset("Kajian berikutnya", "KAJIAN BERIKUTNYA", "Sabtu, 20.00 — Masjid Al-Hikmah"),
    OverlayPreset("Ikuti media sosial", "IKUTI KAMI", "Instagram · YouTube · WhatsApp: Tanwir Studio"),
    OverlayPreset("Tanpa judul", "", "Tulis informasi singkat di sini")
)

/**
 * Kartu info/iklan yang tampil DI ATAS slide presentasi tanpa menghentikan
 * tayangan: video/audio tetap jalan, jam dan agenda tetap tampil.
 *
 * Disembunyikan otomatis saat layar hitam atau pesan darurat aktif, supaya
 * pengumuman darurat tetap menjadi yang paling menonjol.
 */
@Composable
fun LiveOverlayLayer(vm: PlayerViewModel) {
    val text = vm.overlayText
    if (text.isBlank() || vm.blackScreen || vm.emergencyText != null) return

    val corner = when (vm.overlayPosition) {
        OverlayPosition.BAWAH -> Alignment.BottomCenter
        OverlayPosition.ATAS -> Alignment.TopCenter
        OverlayPosition.KIRI_ATAS -> Alignment.TopStart
        OverlayPosition.KANAN_ATAS -> Alignment.TopEnd
    }
    val pad = if (vm.overlayPosition == OverlayPosition.BAWAH) 110.dp else 96.dp

    Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = pad)) {
        Column(
            modifier = Modifier
                .align(corner)
                .background(Color(0xF20B1D3A), RoundedCornerShape(18.dp))
                .border(2.dp, Color(0xFFFFC24B), RoundedCornerShape(18.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (vm.overlayTitle.isNotBlank()) {
                Text(
                    vm.overlayTitle.uppercase(),
                    color = Color(0xFFFFC24B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start
            )
        }
    }
}

/**
 * Dialog untuk menampilkan/mengubah kartu info/iklan dan menyunting teks slide
 * yang sedang tampil — semuanya saat tayangan tetap berjalan.
 */
@Composable
fun LiveOverlayDialog(
    vm: PlayerViewModel,
    currentSlide: SlideEntity?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(vm.overlayTitle) }
    var text by remember { mutableStateOf(vm.overlayText) }
    var position by remember { mutableStateOf(vm.overlayPosition) }
    var seconds by remember { mutableStateOf(0) }

    var slideTitle by remember(currentSlide?.id) { mutableStateOf(currentSlide?.title ?: "") }
    var slideSubtitle by remember(currentSlide?.id) { mutableStateOf(currentSlide?.subtitle ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Info/iklan di atas tayangan") },
        text = {
            // (Iterasi 89) Dialog ini berisi banyak kolom (judul, isi, posisi, durasi,
            // sunting slide). Di layar miring isinya dulu terpotong dan tombol
            // "Tampilkan" tidak bisa dijangkau — sekarang dibatasi + bisa digulir.
            Column(
                Modifier
                    .heightIn(
                        max = (LocalConfiguration.current.screenHeightDp * 0.60f).dp
                    )
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Tayangan tetap berjalan. Kartu ini tampil di atas slide — cocok untuk " +
                        "pengumuman singkat, info donasi, atau jadwal kajian berikutnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text("Contoh cepat", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    overlayPresets.take(2).forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                title = if (preset.title.isBlank()) title else preset.title
                                text = preset.text
                            },
                            label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    overlayPresets.drop(2).forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                title = if (preset.title.isBlank()) title else preset.title
                                text = preset.text
                            },
                            label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    label = { Text("Judul kecil (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(220) },
                    label = { Text("Isi pengumuman") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Posisi", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OverlayPosition.entries.forEach { p ->
                        FilterChip(
                            selected = position == p,
                            onClick = { position = p },
                            label = { Text(p.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Hilang otomatis", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Manual", 10 to "10 detik", 30 to "30 detik").forEach { (value, label) ->
                        FilterChip(
                            selected = seconds == value,
                            onClick = { seconds = value },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (currentSlide != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Sunting slide yang sedang tampil",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        "Perubahan langsung terlihat di layar tanpa menghentikan acara.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = slideTitle,
                        onValueChange = { slideTitle = it.take(120) },
                        label = { Text("Judul slide") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = slideSubtitle,
                        onValueChange = { slideSubtitle = it.take(240) },
                        label = { Text("Subjudul / keterangan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        enabled = slideTitle != currentSlide.title || slideSubtitle != currentSlide.subtitle,
                        onClick = { vm.quickEditSlide(currentSlide.id, slideTitle, slideSubtitle) }
                    ) { Text("Terapkan ke slide ini") }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                onClick = {
                    vm.showLiveOverlay(title, text, position, seconds)
                    onDismiss()
                }
            ) { Text("Tampilkan") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    vm.hideLiveOverlay()
                    onDismiss()
                }) { Text("Sembunyikan") }
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onDismiss) { Text("Tutup") }
            }
        }
    )
}
