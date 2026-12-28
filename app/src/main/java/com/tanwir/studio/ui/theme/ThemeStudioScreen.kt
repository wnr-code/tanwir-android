package com.tanwir.studio.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.DarkMode
import com.tanwir.studio.domain.SkemaTema
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.softSurface
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.SectionCard
import kotlin.math.roundToInt
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.duaPanelAktif

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioScreen(
    vm: ThemeStudioViewModel,
    onBack: () -> Unit
) {
    val settings by vm.settings.collectAsStateWithLifecycle()

    val lanskap = lanskapSekarang()
    // Iterasi 92: di lanskap pilihan tema di kiri, penyesuaian & pratinjau di
    // kanan — tidak lagi menumpuk sehingga tombol simpan/pratinjau jauh di bawah.
    val duaPanel = duaPanelAktif()

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Theme Studio", onBack = onBack)
            } else {
            TopAppBar(
                title = { Text("Theme Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
            }
        }
    ) { padding ->
        val bagianTema: @Composable ColumnScope.() -> Unit = {
            SectionCard("Mode tampilan") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (settings?.darkMode ?: DarkMode.SYSTEM) == DarkMode.SYSTEM,
                        onClick = { vm.setDarkMode(DarkMode.SYSTEM) },
                        label = { Text("Ikuti Sistem") }
                    )
                    FilterChip(
                        selected = (settings?.darkMode ?: "") == DarkMode.LIGHT,
                        onClick = { vm.setDarkMode(DarkMode.LIGHT) },
                        label = { Text("Terang") }
                    )
                    FilterChip(
                        selected = (settings?.darkMode ?: "") == DarkMode.DARK,
                        onClick = { vm.setDarkMode(DarkMode.DARK) },
                        label = { Text("Gelap") }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Preset tema", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Mengubah keseluruhan tampilan aplikasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            // Iterasi 87: pratinjau kartu tema mengikuti mode yang sedang dipakai.
            // Dulu kartu selalu memperlihatkan palet terang, sehingga memilih
            // "Gelap" tampak tidak berefek (laporan #26).
            val modeGelap = when (settings?.darkMode ?: DarkMode.SYSTEM) {
                DarkMode.DARK -> true
                DarkMode.LIGHT -> false
                else -> isSystemInDarkTheme()
            }
            AppThemes.presets.chunked(2).forEach { rowPresets ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowPresets.forEach { preset ->
                        ThemeCard(
                            preset = preset,
                            selected = (settings?.appThemeId ?: AppThemes.DEFAULT_ID) == preset.id,
                            modeGelap = modeGelap,
                            onClick = { vm.setTheme(preset.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPresets.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

        }
        val bagianRupa: @Composable ColumnScope.() -> Unit = {
            SectionCard("Penyesuaian lanjutan") {
                val radius = settings?.radiusOverride ?: 0
                val depth = settings?.depthOverride ?: 0
                Text(
                    "Radius sudut: " + if (radius == 0) "ikuti preset" else "$radius dp",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = radius.toFloat(),
                    onValueChange = { vm.setRadius(it.roundToInt()) },
                    valueRange = 0f..28f
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Kedalaman tombol 3D: " + if (depth == 0) "ikuti preset" else "$depth dp",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = depth.toFloat(),
                    onValueChange = { vm.setDepth(it.roundToInt()) },
                    valueRange = 0f..12f
                )
                Spacer(Modifier.height(12.dp))
                Text("Pratinjau", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrimaryButton(
                        text = "Tombol Utama",
                        onClick = {},
                        modifier = Modifier.width(180.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text("Kartu / surface", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Teks deskripsi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(48.dp))
        }
        if (duaPanel) {
            Row(Modifier.fillMaxSize().padding(padding)) {
                Column(
                    Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianTema()
                }
                Column(
                    Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianRupa()
                    Spacer(Modifier.height(24.dp))
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                bagianTema()
                Spacer(Modifier.height(16.dp))
                bagianRupa()
            }
        }
    }
}

@Composable
private fun ThemeCard(
    preset: AppThemePreset,
    selected: Boolean,
    modeGelap: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Warna pratinjau memakai skema yang benar-benar dipakai aplikasi pada mode
    // aktif, bukan palet mentah (Iterasi 87).
    val skema = remember(preset.id, modeGelap) {
        if (modeGelap) SkemaTema.gelap(preset.palette) else SkemaTema.terang(preset.palette)
    }
    Column(
        modifier
            .softSurface(
                shape = MaterialTheme.shapes.medium,
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                borderColor = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row {
            Box(
                Modifier.weight(1f).height(22.dp)
                    .background(skema.background.toColor(), RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier.weight(1f).height(22.dp)
                    .background(skema.surface.toColor(), RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier.weight(1f).height(22.dp)
                    .background(skema.accent.toColor(), RoundedCornerShape(6.dp))
            )
        }
        Spacer(Modifier.height(8.dp))
        // Pratinjau mini: permukaan tema + contoh tombol timbul.
        Box(
            Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(skema.surface.toColor()),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Aa",
                    color = skema.onBackground.toColor(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(skema.accent.toColor())
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "Tayang",
                        color = skema.onAccent.toColor(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(preset.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(
            (if (modeGelap) "Tampil gelap" else "Tampil terang") +
                if (preset.id == AppThemes.DEFAULT_ID) " • Tema resmi" else "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
