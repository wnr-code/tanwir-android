package com.tanwir.studio.ui.nav

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.domain.KunciNav

/**
 * Posisi navigasi yang bisa dipilih pengguna (Iterasi 65–66).
 *
 * - [KANAN] / [KIRI]: dock tegak melayang di tepi (tegak) atau rel samping (lanskap).
 * - [BAWAH]: kapsul mendatar di bawah — hanya dipakai saat tegak; di lanskap
 *   navigasi selalu di samping karena tinggi layar sangat terbatas.
 */
enum class PosisiNav { KANAN, KIRI, BAWAH }

/**
 * Penyimpan pengaturan navigasi.
 *
 * Sejak Iterasi 66 nilainya disimpan sebagai **state Compose** sekaligus ke
 * `SharedPreferences`, sehingga perubahan dari layar Pengaturan langsung
 * terlihat di seluruh aplikasi tanpa perlu restart. Kunci berkas:
 * `tanwir_nav_dock` (posisi + keadaan dock terbuka/sembunyi).
 */
object NavDockPrefs {
    private val BERKAS = KunciNav.PREFS_NAV
    private val KUNCI_POSISI = KunciNav.POSISI
    private val KUNCI_TERBUKA = KunciNav.TERBUKA

    private var dimuat = false

    /** Dibaca oleh composable mana pun; perubahan memicu recomposition. */
    val posisi = mutableStateOf(PosisiNav.KANAN)
    val dockTerbuka = mutableStateOf(true)

    fun muat(context: Context) {
        if (dimuat) return
        val p = context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
        val teks = p.getString(KUNCI_POSISI, PosisiNav.KANAN.name)
        posisi.value = runCatching { PosisiNav.valueOf(teks ?: PosisiNav.KANAN.name) }
            .getOrDefault(PosisiNav.KANAN)
        dockTerbuka.value = p.getBoolean(KUNCI_TERBUKA, true)
        dimuat = true
    }

    /** Baca ulang dari penyimpanan — dipakai setelah memulihkan cadangan. */
    fun muatUlang(context: Context) {
        dimuat = false
        muat(context)
    }

    fun setPosisi(context: Context, nilai: PosisiNav) {
        posisi.value = nilai
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .edit().putString(KUNCI_POSISI, nilai.name).apply()
    }

    fun setDockTerbuka(context: Context, nilai: Boolean) {
        dockTerbuka.value = nilai
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .edit().putBoolean(KUNCI_TERBUKA, nilai).apply()
    }

    /** Sisi tepi yang dipakai rel lanskap (pilihan BAWAH tetap memakai kanan). */
    fun sisiEfektif(nilai: PosisiNav): PosisiNav =
        if (nilai == PosisiNav.KIRI) PosisiNav.KIRI else PosisiNav.KANAN
}

/**
 * Iterasi 68: cara kedua membuka navigasi — **geser pegangan** ke dalam layar,
 * tidak hanya mengetuknya. Geseran baru dianggap niat membuka setelah melewati
 * 24 dp, sehingga sentuhan tidak sengaja tidak ikut membuka dock.
 */
private fun Modifier.geserBuka(
    sumbuX: Boolean,
    bukaKeArahNegatif: Boolean,
    onBuka: () -> Unit
): Modifier = this.pointerInput(sumbuX, bukaKeArahNegatif) {
    var jarak = 0f
    val ambang = 24.dp.toPx()
    detectDragGestures(
        onDragStart = { jarak = 0f },
        onDragCancel = { jarak = 0f },
        onDragEnd = { if (jarak >= ambang) onBuka() }
    ) { ubah, delta ->
        ubah.consume()
        val d = if (sumbuX) delta.x else delta.y
        jarak += if (bukaKeArahNegatif) -d else d
    }
}

/**
 * Pegangan tipis yang tersisa saat navigasi disembunyikan (Iterasi 67–69).
 *
 * Bentuknya sengaja kecil (16×64 dp) agar tidak menutupi konten, tetapi **area
 * sentuhnya** 28×88 dp sehingga mudah ditekan dan digeser dengan ibu jari.
 * Untuk pembaca layar (TalkBack) pegangan ini punya label, keterangan keadaan
 * "Navigasi tersembunyi", dan aksi "Buka navigasi" — sama dengan ketukan biasa,
 * jadi pengguna yang tidak bisa menggeser tetap bisa membukanya.
 */
@Composable
fun PeganganNav(
    onClick: () -> Unit,
    deskripsi: String,
    modifier: Modifier = Modifier,
    /** true bila pegangan berada di tepi kanan (geser ke kiri membuka). */
    sisiKanan: Boolean = true
) {
    val haptik = LocalHapticFeedback.current
    val buka: () -> Unit = {
        haptik.performHapticFeedback(HapticFeedbackType.LongPress)
        onClick()
    }
    Box(
        modifier = modifier
            .size(width = 28.dp, height = 88.dp)
            // Tanpa ini, geseran dari tepi layar "ditelan" gestur sistem (kembali),
            // sehingga pegangan tidak pernah menerima geseran (Iterasi 69).
            .systemGestureExclusion()
            .geserBuka(sumbuX = true, bukaKeArahNegatif = sisiKanan) { buka() }
            .clickable(onClickLabel = deskripsi) { buka() }
            .semantics(mergeDescendants = true) {
                contentDescription = deskripsi
                stateDescription = "Navigasi tersembunyi"
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .height(64.dp)
                .width(16.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.DragHandle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Pegangan mendatar di tepi bawah — pasangan [PeganganNav] untuk pilihan
 * navigasi [PosisiNav.BAWAH] yang disembunyikan (Iterasi 67–69).
 */
@Composable
fun PeganganNavBawah(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptik = LocalHapticFeedback.current
    val buka: () -> Unit = {
        haptik.performHapticFeedback(HapticFeedbackType.LongPress)
        onClick()
    }
    // Bentuknya 64×16 dp, area sentuhnya 88×36 dp (Iterasi 68).
    Box(
        modifier = modifier
            .width(88.dp)
            .height(36.dp)
            .systemGestureExclusion()
            .geserBuka(sumbuX = false, bukaKeArahNegatif = true) { buka() }
            .clickable(onClickLabel = "Buka navigasi") { buka() }
            .semantics(mergeDescendants = true) {
                contentDescription = "Buka navigasi"
                stateDescription = "Navigasi tersembunyi"
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .height(16.dp)
                .width(64.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.DragHandle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Dock navigasi **tegak melayang** (Iterasi 65–66).
 *
 * Kapsul tegak 54 dp di tepi kanan/kiri berisi lima tujuan, ditambah dua tombol
 * kecil: **pindah sisi** (kiri ⇄ kanan) dan **sembunyikan** (✕). Bila
 * disembunyikan, komponen ini hanya menggambar [PeganganNav] di tepi.
 */
@Composable
fun NavDockTegak(
    currentRoute: String?,
    posisi: PosisiNav,
    terbuka: Boolean,
    onTerbuka: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    onPindahSisi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptik = LocalHapticFeedback.current

    Box(
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = terbuka,
            enter = fadeIn(tween(160)) + expandHorizontally(tween(200)),
            exit = fadeOut(tween(120)) + shrinkHorizontally(tween(160))
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 16.dp,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    topLevelDestinations.forEach { destination ->
                        val terpilih = currentRoute == destination.route
                        Column(
                            modifier = Modifier
                                .width(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(
                                    enabled = !terpilih,
                                    onClickLabel = "Buka ${destination.label}"
                                ) {
                                    haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelect(destination.route)
                                }
                                .semantics { this.selected = terpilih }
                                .background(
                                    if (terpilih) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (terpilih) destination.iconAktif else destination.icon,
                                contentDescription = destination.label,
                                tint = if (terpilih) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                destination.label,
                                fontSize = 9.sp,
                                fontWeight = if (terpilih) FontWeight.Bold else FontWeight.Normal,
                                color = if (terpilih) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        Modifier
                            .width(34.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    )
                    Row(
                        Modifier.width(54.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockAksi(
                            ikon = if (posisi == PosisiNav.KANAN) Icons.Rounded.KeyboardArrowLeft
                            else Icons.Rounded.KeyboardArrowRight,
                            deskripsi = if (posisi == PosisiNav.KANAN) "Pindah navigasi ke kiri"
                            else "Pindah navigasi ke kanan",
                            onClick = {
                                haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPindahSisi()
                            }
                        )
                        DockAksi(
                            ikon = Icons.Rounded.Close,
                            deskripsi = "Sembunyikan navigasi",
                            onClick = {
                                haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTerbuka(false)
                            }
                        )
                    }
                }
            }
        }

        if (!terbuka) {
            PeganganNav(
                onClick = { onTerbuka(true) },
                deskripsi = "Buka navigasi"
            )
        }
    }
}

/**
 * Navigasi **kapsul bawah** (pilihan [PosisiNav.BAWAH]).
 *
 * Tetap ringkas (56 dp, bukan 76 dp seperti versi lama) karena sekarang hanya
 * dipakai bila pengguna memang memilih navigasi di bawah.
 */
@Composable
fun NavBawahBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Bila diisi, muncul tombol ✕ untuk menyembunyikan kapsul (Iterasi 67). */
    onSembunyi: (() -> Unit)? = null
) {
    val haptik = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .navigationBarsPadding()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        shadowElevation = 16.dp,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topLevelDestinations.forEach { destination ->
                val terpilih = currentRoute == destination.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            enabled = !terpilih,
                            onClickLabel = "Buka ${destination.label}"
                        ) {
                            haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelect(destination.route)
                        }
                        .semantics { this.selected = terpilih }
                        .background(
                            if (terpilih) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (terpilih) destination.iconAktif else destination.icon,
                        contentDescription = destination.label,
                        tint = if (terpilih) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        destination.label,
                        fontSize = 9.sp,
                        fontWeight = if (terpilih) FontWeight.Bold else FontWeight.Normal,
                        color = if (terpilih) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onSembunyi != null) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClickLabel = "Sembunyikan navigasi") {
                            haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSembunyi()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Sembunyikan navigasi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockAksi(
    ikon: ImageVector,
    deskripsi: String,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClickLabel = deskripsi, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            ikon,
            contentDescription = deskripsi,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.size(16.dp)
        )
    }
}
