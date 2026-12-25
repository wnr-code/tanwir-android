package com.tanwir.majelisdisplay.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.majelisdisplay.data.font.DownloadableFont
import com.tanwir.majelisdisplay.data.font.FontCatalog
import com.tanwir.majelisdisplay.data.font.FontInstaller
import com.tanwir.majelisdisplay.ui.common.InfoHint
import com.tanwir.majelisdisplay.ui.common.rememberFontFamily
import kotlinx.coroutines.launch

/**
 * Bottom sheet pemilih font: font bawaan (tanpa unduhan), katalog font yang bisa
 * **diunduh langsung di dalam aplikasi**, serta opsi memakai berkas TTF/OTF dari HP.
 *
 * Unduhan memakai beberapa cermin (mirror) sekaligus dan bisa diulang per font;
 * bila gagal, alasannya ditampilkan dan tombol coba-lagi tersedia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontPickerSheet(
    current: String,
    onPick: (String) -> Unit,
    onPickFile: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0..1 saat mengunduh; null = tidak sedang mengunduh.
    val progress = remember { mutableStateMapOf<String, Float>() }
    val installedPaths = remember { mutableStateMapOf<String, String>() }
    val failed = remember { mutableStateMapOf<String, Boolean>() }
    var message by remember { mutableStateOf<String?>(null) }
    var lastFailed by remember { mutableStateOf<DownloadableFont?>(null) }

    remember {
        FontCatalog.downloadable.forEach { font ->
            FontInstaller.installedPathOrNull(context, font)?.let { installedPaths[font.id] = it }
        }
        true
    }

    /** Satu alur unduh dipakai oleh tombol per font, coba-lagi, dan unduh semua. */
    fun startDownload(font: DownloadableFont) {
        if (progress.containsKey(font.id)) return
        message = null
        lastFailed = null
        failed.remove(font.id)
        progress[font.id] = 0f
        scope.launch {
            FontInstaller.download(context, font) { p -> progress[font.id] = p }
                .onSuccess { saved ->
                    progress.remove(font.id)
                    installedPaths[font.id] = saved
                    message = "${font.label} berhasil dipasang dan langsung dipakai."
                    onPick(saved)
                }
                .onFailure { error ->
                    progress.remove(font.id)
                    failed[font.id] = true
                    lastFailed = font
                    message = (error.message ?: "Unduhan gagal.") +
                        " Ketuk ikon ulangi, atau pakai berkas .ttf/.otf dari HP."
                }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(
                "Pilih Font Slide",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            InfoHint(
                "Font hanya berlaku untuk slide ini. Unduhan memakai tiga cermin server " +
                    "(otomatis pindah bila satu diblokir), lalu diperiksa isinya sebelum dipakai. " +
                    "Sesudah terpasang, font 100% offline. Sumber: Google Fonts (OFL)."
            )
            Spacer(Modifier.height(10.dp))

            Text("Font bawaan (tanpa unduhan)", style = MaterialTheme.typography.labelLarge)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FontCatalog.builtin.take(3).forEach { option ->
                    FilterChip(
                        selected = current == option.value,
                        onClick = { onPick(option.value) },
                        label = { Text(option.label, fontSize = 11.sp) }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FontCatalog.builtin.drop(3).forEach { option ->
                    FilterChip(
                        selected = current == option.value,
                        onClick = { onPick(option.value) },
                        label = { Text(option.label, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Unduh font (Arab & Latin)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = {
                        FontCatalog.downloadable
                            .filter { !installedPaths.containsKey(it.id) }
                            .forEach { startDownload(it) }
                    },
                    enabled = progress.isEmpty() && installedPaths.size < FontCatalog.downloadable.size
                ) { Text("Unduh semua") }
            }
            InfoHint(
                "Butuh internet sekali saja; tiap font ±90–520 KB (total ±2 MB). " +
                    "Bila gagal, pesan galat tampil dan bisa diulang tanpa menutup panel."
            )
            Spacer(Modifier.height(6.dp))

            message?.let { msg ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (lastFailed != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    lastFailed?.let { font ->
                        TextButton(onClick = { startDownload(font) }) { Text("Coba lagi") }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(FontCatalog.downloadable.size) { index ->
                    val font = FontCatalog.downloadable[index]
                    val path = installedPaths[font.id]
                    FontRow(
                        font = font,
                        installedPath = path,
                        isSelected = path != null && current == path,
                        progress = progress[font.id],
                        failed = failed[font.id] == true,
                        onPick = { path?.let(onPick) },
                        onDownload = { startDownload(font) },
                        onDelete = {
                            FontInstaller.delete(context, font)
                            installedPaths.remove(font.id)
                            failed.remove(font.id)
                            if (current == path) onPick("")
                        }
                    )
                }
                item {
                    TextButton(onClick = onPickFile, modifier = Modifier.fillMaxWidth()) {
                        Text("Pakai berkas TTF/OTF dari HP…")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FontRow(
    font: DownloadableFont,
    installedPath: String?,
    isSelected: Boolean,
    progress: Float?,
    failed: Boolean,
    onPick: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    // Pratinjau huruf memakai font yang sudah terpasang.
    val sample = rememberFontFamily(installedPath.orEmpty())
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
            )
            .clickable(enabled = installedPath != null, onClick = onPick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                font.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                fontFamily = sample
            )
            Text(
                font.script + " • ±" + font.approxKb + " KB — " + font.hint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (progress != null) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        when {
            progress != null -> Text(
                (progress * 100).toInt().toString() + "%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            isSelected -> Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Dipakai",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            installedPath != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onPick) { Text("Pakai") }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus font",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            else -> IconButton(onClick = onDownload) {
                Icon(
                    if (failed) Icons.Filled.Refresh else Icons.Filled.CloudDownload,
                    contentDescription = if (failed) "Coba unduh lagi" else "Unduh",
                    tint = if (failed) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
