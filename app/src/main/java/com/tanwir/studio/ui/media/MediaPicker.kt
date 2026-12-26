package com.tanwir.studio.ui.media

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import com.tanwir.studio.ui.common.DialogLembar
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.util.MediaStorage
import java.io.File

/**
 * Dialog memilih gambar dari Media Library (dengan pencarian nama berkas).
 *
 * Iterasi 58: memakai [DialogLembar] — daftar memakai `weight` sehingga tetap
 * bisa digulir saat HP diputar mendatar (dulu daftar dipaksa 420 dp lalu
 * terpotong di bagian atas). Ketuk = pilih; ketuk-lama = pratinjau.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MediaPickerDialog(
    files: List<MediaItemEntity>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val imageFiles = files.filter { !MediaStorage.isVideo(it.path) && !MediaStorage.isAudio(it.path) }
    var query by remember { mutableStateOf("") }
    var pratinjau by remember { mutableStateOf<MediaItemEntity?>(null) }
    val filtered = if (query.isBlank()) imageFiles else imageFiles.filter {
        it.name.contains(query, ignoreCase = true)
    }

    DialogLembar("Pilih dari Media Library", onDismiss) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            Text(
                "Belum ada gambar. Impor terlebih dahulu lewat menu Media Library di dashboard.",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(104.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .combinedClickable(
                                onClick = { onPick(item.path) },
                                onLongClick = { pratinjau = item }
                            )
                    ) {
                        AsyncImage(
                            model = File(item.path),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Ketuk untuk memilih · ketuk-lama untuk pratinjau",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    pratinjau?.let { item ->
        PratinjauMedia(
            item = item,
            onTutup = { pratinjau = null },
            onPakai = { onPick(item.path); pratinjau = null }
        )
    }
}

/**
 * Dialog memilih berkas video atau audio dari Media Library.
 *
 * Ketuk = pilih untuk slide; ikon putar = **dengarkan/tonton dulu** di dalam
 * aplikasi (pratinjau langsung dari berkas di HP, tanpa internet).
 */
@Composable
fun MediaFilePickerDialog(
    files: List<MediaItemEntity>,
    kind: String, // "video" | "audio"
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val matched = files.filter {
        if (kind == "video") MediaStorage.isVideo(it.path) else MediaStorage.isAudio(it.path)
    }
    var query by remember { mutableStateOf("") }
    var pratinjau by remember { mutableStateOf<MediaItemEntity?>(null) }
    val filtered = if (query.isBlank()) matched else matched.filter {
        it.name.contains(query, ignoreCase = true)
    }

    DialogLembar(if (kind == "video") "Pilih Video" else "Pilih Audio", onDismiss) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Text(
                "Belum ada berkas ${if (kind == "video") "video" else "audio"}. " +
                    "Impor lewat Media Library (Impor Media → Video & audio).",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(filtered, key = { it.id }) { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(item.path) }
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            if (kind == "video") Icons.Rounded.PlayCircle else Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${item.sizeBytes / (1024 * 1024)} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { pratinjau = item }) {
                            Icon(
                                Icons.Rounded.PlayCircle,
                                contentDescription = "Pratinjau",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
            Text(
                "Ikon putar = tes tonton/dengar dulu sebelum dipakai",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    pratinjau?.let { item ->
        PratinjauMedia(
            item = item,
            onTutup = { pratinjau = null },
            onPakai = { onPick(item.path); pratinjau = null }
        )
    }
}

