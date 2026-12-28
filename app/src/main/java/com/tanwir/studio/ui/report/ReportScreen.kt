package com.tanwir.studio.ui.report

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.studio.data.report.RelayWire
import com.tanwir.studio.data.report.StatusKirim
import com.tanwir.studio.domain.Brand
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.SectionCard
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang

/**
 * Halaman khusus "Laporkan" — satu tempat untuk menyampaikan masalah atau usulan.
 *
 * Sengaja tanpa istilah teknis: tidak ada alamat server, kunci aplikasi, header,
 * atau kode galat. Semua urusan pengiriman sudah disiapkan saat aplikasi dibuat
 * (dibangun oleh proses rilis otomatis), jadi pengguna cukup menulis.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(vm: ReportViewModel, onBack: () -> Unit) {
    val context = LocalContext.current

    val lanskap = lanskapSekarang()

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Laporkan masalah", onBack = onBack)
            } else {
            TopAppBar(
                title = { Text("Laporkan masalah") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
            }
        }
    ) { padding ->
        // Iterasi 92: di lanskap formulir di kiri, tombol kirim + bantuan di
        // kanan — "Kirim laporan" tidak lagi jauh di bawah formulir panjang.
        val duaPanel = duaPanelAktif()
        val bagianIsi: @Composable ColumnScope.() -> Unit = {
            // Kepala halaman: jelas, tenang, tanpa istilah teknis.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.BugReport,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(0.dp))
                Column(Modifier.padding(start = 10.dp)) {
                    Text("Ceritakan apa yang terjadi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Laporan Anda membantu ${Brand.NAME} diperbaiki. Cukup 1–3 kalimat, " +
                            "pakai bahasa sehari-hari.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // Status kesiapan pengiriman otomatis — bahasa awam, tanpa istilah teknis.
            val siapTeks = RelayWire.statusRingkas(vm.siapKirim)
            Spacer(Modifier.height(10.dp))
            Text(
                siapTeks,
                style = MaterialTheme.typography.labelSmall,
                color = if (vm.siapKirim) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.tertiary
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            )

            Spacer(Modifier.height(14.dp))

            SectionCard("Jenis masalah") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportCategory.entries.take(2).forEach { kategori ->
                        FilterChip(
                            selected = vm.category == kategori,
                            onClick = { vm.category = kategori },
                            label = { Text(kategori.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportCategory.entries.drop(2).forEach { kategori ->
                        FilterChip(
                            selected = vm.category == kategori,
                            onClick = { vm.category = kategori },
                            label = { Text(kategori.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    vm.category.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))

            SectionCard("Isi laporan") {
                OutlinedTextField(
                    value = vm.title,
                    onValueChange = { vm.title = it.take(120) },
                    label = { Text("Ringkasan singkat (opsional)") },
                    placeholder = { Text("Contoh: tombol tayang tidak jalan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vm.description,
                    onValueChange = { vm.description = it.take(4000) },
                    label = { Text("Apa yang terjadi?") },
                    placeholder = { Text("Saya menekan … lalu muncul …") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vm.contact,
                    onValueChange = { vm.contact = it.take(80) },
                    label = { Text("Kontak untuk balasan (opsional)") },
                    placeholder = { Text("Nomor WhatsApp atau email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Ikut terkirim otomatis: versi aplikasi, model HP, dan versi Android. " +
                        "Isi acara Anda (nama, slide, media) TIDAK ikut dikirim.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))

        }
        val bagianKirim: @Composable ColumnScope.() -> Unit = {
            PrimaryButton(
                text = if (vm.busy) "Mengirim…" else "Kirim laporan",
                onClick = { vm.submit() },
                enabled = !vm.busy && vm.description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Kirim lewat aplikasi lain (WhatsApp/email)",
                onClick = {
                    val bagikan = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Laporan ${Brand.NAME}")
                        putExtra(Intent.EXTRA_TEXT, vm.buildShareText())
                    }
                    val aman = runCatching {
                        context.startActivity(Intent.createChooser(bagikan, "Kirim laporan"))
                    }
                    if (aman.isFailure) {
                        Toast.makeText(
                            context,
                            "Belum ada aplikasi WhatsApp/email di HP ini — pakai Salin laporan.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Salin laporan (kirim lewat WhatsApp/email)",
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("Laporan ${Brand.NAME}", vm.buildClipboardText())
                    )
                    Toast.makeText(context, "Laporan disalin", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            )

            vm.status?.let { pesan ->
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (vm.lastStatus == StatusKirim.TERKIRIM) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Info
                        },
                        contentDescription = null,
                        tint = when (vm.lastStatus) {
                            StatusKirim.TERKIRIM -> MaterialTheme.colorScheme.primary
                            StatusKirim.DIANTREKAN -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.error
                        }
                    )
                    Spacer(Modifier.height(0.dp))
                    Text(
                        pesan,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            SectionCard("Bantuan otomatis") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Kirim otomatis saat aplikasi bermasalah", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Bila aplikasi tertutup sendiri, catatannya dikirim sekali saat " +
                                "dibuka lagi supaya bisa diperbaiki.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = vm.autoSend, onCheckedChange = { vm.ubahAutoSend(it) })
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(enabled = !vm.busy, onClick = { vm.sendSavedCrash() }) {
                        Text("Kirim catatan kerusakan tersimpan")
                    }
                    if (vm.pendingCount > 0) {
                        TextButton(enabled = !vm.busy, onClick = { vm.flushPending() }) {
                            Text("Kirim ${vm.pendingCount} laporan tertunda")
                        }
                    }
                }
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Laporan dikirim ke kanal laporan organisasi bila ada internet. " +
                        "Tanpa internet, laporan disimpan dulu dan dikirim otomatis kemudian.",
                    examples = listOf(
                        "Aplikasi tertutup saat menekan Tayangkan.",
                        "Video tidak bersuara di TV.",
                        "Usulan: ukuran huruf teks berjalan bisa diatur.",
                        "Ingin balasan? Isi nomor WhatsApp di kolom kontak."
                    )
                )
            }
            Spacer(Modifier.height(24.dp))
        }
        if (duaPanel) {
            Row(Modifier.fillMaxSize().padding(padding)) {
                Column(
                    Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    bagianIsi()
                }
                Column(
                    Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    bagianKirim()
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                bagianIsi()
                bagianKirim()
            }
        }
    }
}
