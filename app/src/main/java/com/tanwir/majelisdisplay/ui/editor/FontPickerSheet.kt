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
 * Setelah diunduh, font tersimpan internal dan dipakai offline.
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
    var message by remember { mutableStateOf<String?>(null) }

    remember {
        FontCatalog.downloadable.forEach { font ->
            FontInstaller.installedPathOrNull(context, font)?.let { installedPaths[font.id] = it }
        }
        true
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
                "Font hanya berlaku untuk slide ini. Font unduhan disimpan di penyimpanan " +
                    "internal HP sehingga tampil sama saat offline. Sumber: Google Fonts " +
                    "(lisensi OFL, bebas dipakai)."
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
            Text("Unduh font (Arab & Latin)", style = MaterialTheme.typography.labelLarge)
            InfoHint(
                "Ketuk ikon unduh sekali saat ada internet. Ukuran ±100–500 KB per font; " +
                    "sesudahnya tidak butuh internet lagi."
            )
            Spacer(Modifier.height(6.dp))

            message?.let { msg ->
                Text(
                    msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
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
                        onPick = { path?.let(onPick) },
                        onDownload = {
                            message = null
                            progress[font.id] = 0f
                            scope.launch {
                                FontInstaller.download(context, font) { p ->
                                    progress[font.id] = p
                                }.onSuccess { saved ->
                                    progress.remove(font.id)
                                    installedPaths[font.id] = saved
                                    message = "${font.label} siap dipakai."
                                    onPick(saved)
                                }.onFailure { error ->
                                    progress.remove(font.id)
                                    message = "Gagal mengunduh ${font.label}: " +
                                        (error.message ?: "periksa koneksi internet")
                                }
                            }
                        },
                        onDelete = {
                            FontInstaller.delete(context, font)
                            installedPaths.remove(font.id)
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
                    Icons.Filled.CloudDownload,
                    contentDescription = "Unduh",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
