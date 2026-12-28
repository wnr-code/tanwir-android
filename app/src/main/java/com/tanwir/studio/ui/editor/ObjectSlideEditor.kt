package com.tanwir.studio.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.domain.ObjKeyframe
import com.tanwir.studio.domain.ObjectCodec
import com.tanwir.studio.domain.SlideObject
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.domain.evaluateAt
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.ColorSwatchPickerDialog
import com.tanwir.studio.ui.common.SectionCard
import com.tanwir.studio.ui.media.MediaLibraryViewModel
import com.tanwir.studio.ui.media.MediaPickerDialog
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// ViewModel: riwayat undo/redo + gesture protocol (satu langkah per gestur)
// ---------------------------------------------------------------------------

class ObjectSlideEditorViewModel(
    private val container: AppContainer,
    private val slideId: Long
) : ViewModel() {

    var draft by mutableStateOf<SlideEntity?>(null)
        private set
    var objects by mutableStateOf<List<SlideObject>>(emptyList())
        private set
    var selectedIds by mutableStateOf<Set<String>>(emptySet())
        private set
    var multiSelect by mutableStateOf(false)
        private set
    var safeAreaVisible by mutableStateOf(true)

    /** Waktu pratinjau timeline keyframe (ms); -1 = pratinjau nonaktif. */
    var previewTime by mutableStateOf(-1)
        private set

    var undoStack by mutableStateOf<List<List<SlideObject>>>(emptyList())
        private set
    var redoStack by mutableStateOf<List<List<SlideObject>>>(emptyList())
        private set

    private var gestureStart: List<SlideObject>? = null
    private var textCommitJob: Job? = null

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    /** Objek utama (pertama yang dipilih) untuk panel properti. */
    val selected: SlideObject?
        get() = selectedIds.firstOrNull()?.let { id -> objects.firstOrNull { it.id == id } }

    suspend fun load() {
        val slide = container.slideRepo.get(slideId) ?: return
        draft = slide
        objects = ObjectCodec.decode(slide.objectsJson)
    }

    fun beginGesture() {
        if (gestureStart == null) {
            gestureStart = objects
            redoStack = emptyList()
        }
    }

    fun endGesture() {
        val start = gestureStart
        gestureStart = null
        if (start != null && start != objects) {
            undoStack = (undoStack + listOf(start)).takeLast(100)
        }
    }

    private fun liveUpdate(transform: (List<SlideObject>) -> List<SlideObject>) {
        objects = transform(objects)
    }

    /** Perubahan diskret (tambah/hapus/ubah properti sekali klik). */
    fun updateOnce(transform: (List<SlideObject>) -> List<SlideObject>) {
        undoStack = (undoStack + listOf(objects)).takeLast(100)
        redoStack = emptyList()
        liveUpdate(transform)
    }

    /** Memilih objek: mode tunggal, atau tambah/kurang di mode pilih-banyak. */
    fun tapSelect(id: String) {
        selectedIds = if (multiSelect) {
            if (id in selectedIds) selectedIds - id else selectedIds + id
        } else {
            setOf(id)
        }
    }

    fun setMultiSelectMode(enabled: Boolean) {
        multiSelect = enabled
        if (!enabled) {
            selectedIds = selectedIds.take(1).toSet()
        }
    }

    /** Seluruh id yang ikut digeser saat objek ini diseret: pilihan aktif + grupnya. */
    fun idsForDrag(obj: SlideObject): Set<String> {
        if (obj.id in selectedIds) return selectedIds
        val group = obj.groupId?.let { gid -> objects.filter { it.groupId == gid }.map { it.id } }
        return setOf(obj.id) + (group ?: emptySet())
    }

    fun moveBy(ids: Set<String>, dxNorm: Float, dyNorm: Float) {
        liveUpdate { list ->
            list.map { obj ->
                if (obj.id in ids) obj.copy(
                    x = (obj.x + dxNorm).coerceIn(0f, 1f),
                    y = (obj.y + dyNorm).coerceIn(0f, 1f)
                ) else obj
            }
        }
    }

    fun updateObject(id: String, transform: (SlideObject) -> SlideObject) {
        liveUpdate { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    fun updateText(id: String, value: String) {
        beginGesture()
        updateObject(id) { it.copy(text = value) }
        textCommitJob?.cancel()
        textCommitJob = viewModelScope.launch {
            delay(800)
            endGesture()
        }
    }

    fun select(id: String?) {
        selectedIds = if (id != null) setOf(id) else emptySet()
    }

    fun addText(text: String) {
        val newObject = SlideObject(
            id = newId(),
            type = SlideObject.TYPE_TEXT,
            text = text.ifBlank { "Teks baru" },
            x = 0.18f, y = 0.4f, width = 0.64f, height = 0.2f,
            fontSizeSp = 24f,
            colorHex = draft?.textColor ?: "#FFFFFF",
            layer = nextLayer()
        )
        updateOnce { it + newObject }
        selectedIds = setOf(newObject.id)
    }

    fun addImage(path: String) {
        val newObject = SlideObject(
            id = newId(),
            type = SlideObject.TYPE_IMAGE,
            imagePath = path,
            x = 0.2f, y = 0.2f, width = 0.6f, height = 0.4f,
            layer = nextLayer()
        )
        updateOnce { it + newObject }
        selectedIds = setOf(newObject.id)
    }

    /** Mengelompokkan semua objek terpilih (multi-layer editor). */
    fun groupSelected() {
        if (selectedIds.size < 2) return
        val gid = newId()
        updateOnce { list ->
            list.map { if (it.id in selectedIds) it.copy(groupId = gid) else it }
        }
    }

    /** Membongkar grup dari objek terpilih. */
    fun ungroupSelected() {
        val ids = selectedIds
        if (ids.isEmpty()) return
        updateOnce { list ->
            list.map { if (it.id in ids) it.copy(groupId = null) else it }
        }
    }

    fun duplicateSelected() {
        val obj = selected ?: return
        val copy = obj.copy(
            id = newId(),
            x = (obj.x + 0.04f).coerceAtMost(0.9f),
            y = (obj.y + 0.04f).coerceAtMost(0.9f),
            layer = nextLayer()
        )
        updateOnce { it + copy }
        selectedIds = setOf(copy.id)
    }

    fun deleteSelected() {
        val ids = selectedIds
        if (ids.isEmpty()) return
        updateOnce { it.filter { o -> o.id !in ids } }
        selectedIds = emptySet()
    }

    fun toggleLock() {
        val obj = selected ?: return
        updateOnce { list ->
            list.map { if (it.id == obj.id) it.copy(locked = !it.locked) else it }
        }
    }

    // --------------------------------------------------- timeline keyframe (P2/Tahap 4)

    fun scrubPreviewTo(value: Int) {
        previewTime = value
    }

    fun clearPreview() {
        previewTime = -1
    }

    /** Objek yang dirender kanvas (dengan evaluasi keyframe saat pratinjau aktif). */
    fun objectsForCanvas(): List<SlideObject> {
        if (previewTime < 0) return objects
        return objects.map { obj ->
            if (obj.id in selectedIds) obj.evaluateAt(previewTime) else obj
        }
    }

    fun addKeyframe() {
        val obj = selected ?: return
        val t = previewTime.coerceAtLeast(0)
        val kf = obj.keyframes + com.tanwir.studio.domain.ObjKeyframe(
            tMs = t.coerceAtMost(SlideObject.TIMELINE_MAX_MS),
            x = obj.x, y = obj.y,
            rotation = obj.rotation, opacity = obj.opacity
        )
        updateOnce { list ->
            list.map { if (it.id == obj.id) it.copy(keyframes = kf.sortedBy { k -> k.tMs }) else it }
        }
    }

    fun removeKeyframe(index: Int) {
        val obj = selected ?: return
        val kf = obj.keyframes.toMutableList()
        if (index !in kf.indices) return
        kf.removeAt(index)
        updateOnce { list ->
            list.map { if (it.id == obj.id) it.copy(keyframes = kf) else it }
        }
    }

    fun clearKeyframes() {
        val obj = selected ?: return
        updateOnce { list ->
            list.map { if (it.id == obj.id) it.copy(keyframes = emptyList()) else it }
        }
    }

    /** Menggeser waktu keyframe (drag visual di garis waktu). */
    fun moveKeyframe(index: Int, newTMs: Int) {
        val obj = selected ?: return
        val kf = obj.keyframes.toMutableList()
        if (index !in kf.indices) return
        kf[index] = kf[index].copy(tMs = newTMs.coerceIn(0, SlideObject.TIMELINE_MAX_MS))
        updateOnce { list ->
            list.map { if (it.id == obj.id) it.copy(keyframes = kf) else it }
        }
    }

    /** Merapikan urutan keyframe setelah gesture selesai. */
    fun settleKeyframes() {
        val obj = selected ?: return
        updateOnce { list ->
            list.map {
                if (it.id == obj.id) it.copy(keyframes = it.keyframes.sortedBy { k -> k.tMs }) else it
            }
        }
    }

    /** Menyalin animasi masuk & keyframe ke grup (posisi relatif anggota dijaga). */
    fun applyAnimToGroup() {
        val obj = selected ?: return
        val gid = obj.groupId ?: return
        updateOnce { list ->
            list.map { member ->
                if (member.groupId == gid && member.id != obj.id) {
                    member.copy(
                        animIn = obj.animIn,
                        animDelayMs = obj.animDelayMs,
                        animDurationMs = obj.animDurationMs,
                        keyframes = obj.keyframes.map { kf ->
                            kf.copy(
                                x = kf.x + (member.x - obj.x),
                                y = kf.y + (member.y - obj.y)
                            )
                        }
                    )
                } else member
            }
        }
    }

    /** Mengubah properti teks seluruh anggota grup sesuai objek terpilih. */
    fun applyToGroup() {
        val obj = selected ?: return
        val gid = obj.groupId ?: return
        updateOnce { list ->
            list.map {
                if (it.groupId == gid) it.copy(
                    colorHex = obj.colorHex,
                    fontSizeSp = obj.fontSizeSp,
                    bold = obj.bold,
                    italic = obj.italic,
                    align = obj.align
                ) else it
            }
        }
    }

    fun layerUp() {
        val obj = selected ?: return
        val maxLayer = objects.maxOf { it.layer }
        if (obj.layer >= maxLayer) return
        val target = objects.filter { it.layer > obj.layer }.minByOrNull { it.layer } ?: return
        swapLayers(obj.id, target.id, target.layer, obj.layer)
    }

    fun layerDown() {
        val obj = selected ?: return
        val minLayer = objects.minOf { it.layer }
        if (obj.layer <= minLayer) return
        val target = objects.filter { it.layer < obj.layer }.maxByOrNull { it.layer } ?: return
        swapLayers(obj.id, target.id, target.layer, obj.layer)
    }

    private fun swapLayers(firstId: String, secondId: String, layerForFirst: Int, layerForSecond: Int) {
        updateOnce { list ->
            list.map {
                when (it.id) {
                    firstId -> it.copy(layer = layerForFirst)
                    secondId -> it.copy(layer = layerForSecond)
                    else -> it
                }
            }
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack = redoStack + listOf(objects)
        objects = undoStack.last()
        undoStack = undoStack.dropLast(1)
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack = undoStack + listOf(objects)
        objects = redoStack.last()
        redoStack = redoStack.dropLast(1)
    }

    fun saveSnapshot(current: List<SlideObject>) {
        val slide = draft ?: return
        viewModelScope.launch {
            container.slideRepo.save(slide.copy(objectsJson = ObjectCodec.encode(current)))
        }
    }

    fun saveAll() {
        textCommitJob?.cancel()
        val start = gestureStart
        gestureStart = null
        if (start != null && start != objects) {
            undoStack = (undoStack + listOf(start)).takeLast(100)
        }
        saveSnapshot(objects)
    }

    private fun nextLayer(): Int = (objects.maxOfOrNull { it.layer } ?: -1) + 1

    private fun newId(): String = UUID.randomUUID().toString()
}

// ---------------------------------------------------------------------------
// Layar editor
// ---------------------------------------------------------------------------

private val EditorAccent = Color(0xFF54D9A0)

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun ObjectSlideEditorScreen(
    vm: ObjectSlideEditorViewModel,
    onBack: () -> Unit
) {
    var showAddText by remember { mutableStateOf(false) }
    var showMediaPicker by remember { mutableStateOf(false) }
    var colorPickerOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.load() }

    // Simpan otomatis (debounce) setiap perubahan objek.
    LaunchedEffect(Unit) {
        snapshotFlow { vm.objects }
            .debounce(700)
            .collect { vm.saveSnapshot(it) }
    }

    BackHandler { vm.saveAll(); onBack() }

    androidx.compose.material3.Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Studio Objek Bebas") },
                navigationIcon = {
                    IconButton(onClick = { vm.saveAll(); onBack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.undo() }, enabled = vm.canUndo) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Urungkan",
                            tint = if (vm.canUndo) EditorAccent
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                    IconButton(onClick = { vm.redo() }, enabled = vm.canRedo) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Redo,
                            contentDescription = "Ulangi",
                            tint = if (vm.canRedo) EditorAccent
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                    TextButton(onClick = { vm.saveAll(); onBack() }) {
                        Text("Selesai", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->
        val slide = vm.draft
        if (slide == null) {
            Box(Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        // Iterasi 92: di lanskap kanvas di kiri (selalu terlihat), alat &
        // properti objek di kanan — menggeser objek tidak lagi memaksa
        // menggulir naik-turun untuk mengubah propertinya.
        val duaPanel = duaPanelAktif()
        val bagianKanvas: @Composable ColumnScope.() -> Unit = {
            // Kanvas interaktif
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            ) {
                val canvasW = maxWidth
                val canvasH = maxHeight
                val density = LocalDensity.current
                val canvasWpx = remember(canvasW) { with(density) { canvasW.toPx() } }
                val canvasHpx = remember(canvasH) { with(density) { canvasH.toPx() } }

                val bg = slide.bgColor.toColor()
                val bgDeep = Color.Black
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(bg, lerp(bg, bgDeep, 0.4f)))
                        )
                )

                if (vm.safeAreaVisible) {
                    // Panduan safe area: hindari teks terpotong tepi TV.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = canvasW * 0.05f, vertical = canvasH * 0.05f)
                            .border(1.dp, EditorAccent.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                    )
                }

                vm.objectsForCanvas().sortedBy { it.layer }.forEach { obj ->
                    EditableObjectBox(
                        obj = obj,
                        canvasW = canvasW,
                        canvasH = canvasH,
                        canvasWpx = canvasWpx,
                        canvasHpx = canvasHpx,
                        selected = obj.id in vm.selectedIds,
                        onSelect = { vm.tapSelect(obj.id) },
                        onDragStart = { vm.beginGesture() },
                        onDrag = { dx, dy ->
                            vm.moveBy(vm.idsForDrag(obj), dx / canvasWpx, dy / canvasHpx)
                        },
                        onDragEnd = { vm.endGesture() }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

        }
        val bagianAlat: @Composable ColumnScope.() -> Unit = {
            // Bar alat
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = { showAddText = true }) { Text("+ Teks") }
                TextButton(onClick = { showMediaPicker = true }) { Text("+ Gambar") }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { vm.safeAreaVisible = !vm.safeAreaVisible }) {
                    Icon(
                        Icons.Rounded.CropFree,
                        contentDescription = "Safe area",
                        tint = if (vm.safeAreaVisible) EditorAccent
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = vm.multiSelect,
                    onClick = { vm.setMultiSelectMode(!vm.multiSelect) },
                    label = { Text(if (vm.multiSelect) "Pilih banyak ✓" else "Pilih banyak") }
                )
                if (vm.selectedIds.size >= 2) {
                    TextButton(onClick = { vm.groupSelected() }) {
                        Text("Grupkan (${vm.selectedIds.size})")
                    }
                }
                val primary = vm.selected
                if (primary?.groupId != null) {
                    TextButton(onClick = { vm.ungroupSelected() }) { Text("Bongkar grup") }
                }
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))

            // Properti objek terpilih
            vm.selected?.let { sel ->
                SectionCard("Properti objek") {
                    Text(
                        if (sel.type == SlideObject.TYPE_IMAGE) "Gambar" else "Teks",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))

                    if (sel.type == SlideObject.TYPE_TEXT) {
                        OutlinedTextField(
                            value = sel.text,
                            onValueChange = { vm.updateText(sel.id, it) },
                            label = { Text("Isi teks") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    PropertySlider(
                        "Posisi X", sel.x, 0f, 1f,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(x = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Posisi Y", sel.y, 0f, 1f,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(y = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Lebar", sel.width, 0.05f, 1f,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(width = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Tinggi", sel.height, 0.05f, 1f,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(height = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Rotasi", sel.rotation, -180f, 180f, decimals = 0,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(rotation = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Opasitas", sel.opacity, 0.05f, 1f, decimals = 2,
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(opacity = v) } },
                        onCommit = { vm.endGesture() }
                    )
                    if (sel.type == SlideObject.TYPE_TEXT) {
                        PropertySlider(
                            "Ukuran font", sel.fontSizeSp, 10f, 120f, decimals = 0, suffix = " sp",
                            onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(fontSizeSp = v) } },
                            onCommit = { vm.endGesture() }
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Warna teks", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(sel.colorHex.toColor())
                                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                    .clickable { colorPickerOpen = true }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = sel.bold,
                                onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(bold = !it.bold) else it } } },
                                label = { Text("Tebal") }
                            )
                            FilterChip(
                                selected = sel.italic,
                                onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(italic = !it.italic) else it } } },
                                label = { Text("Miring") }
                            )
                            FilterChip(
                                selected = sel.align == SlideObject.ALIGN_LEFT,
                                onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(align = SlideObject.ALIGN_LEFT) else it } } },
                                label = { Text("Kiri") }
                            )
                            FilterChip(
                                selected = sel.align == SlideObject.ALIGN_CENTER,
                                onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(align = SlideObject.ALIGN_CENTER) else it } } },
                                label = { Text("Tengah") }
                            )
                            FilterChip(
                                selected = sel.align == SlideObject.ALIGN_RIGHT,
                                onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(align = SlideObject.ALIGN_RIGHT) else it } } },
                                label = { Text("Kanan") }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Lapisan ${sel.layer}",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(onClick = { vm.layerDown() }) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Lapisan ke bawah")
                        }
                        IconButton(onClick = { vm.layerUp() }) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Lapisan ke atas")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (sel.locked) EditorAccent else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (sel.locked) "Objek terkunci (tidak bisa digeser)" else "Objek bebas digeser",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(checked = sel.locked, onCheckedChange = { vm.toggleLock() })
                    }
                    Spacer(Modifier.height(6.dp))

                    // Timeline animasi masuk objek (P2 — timeline animation).
                    Text("Animasi masuk", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = sel.animIn == SlideObject.ANIM_NONE,
                            onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(animIn = SlideObject.ANIM_NONE) else it } } },
                            label = { Text("Tanpa") }
                        )
                        FilterChip(
                            selected = sel.animIn == SlideObject.ANIM_FADE,
                            onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(animIn = SlideObject.ANIM_FADE) else it } } },
                            label = { Text("Lebur") }
                        )
                        FilterChip(
                            selected = sel.animIn == SlideObject.ANIM_SLIDE,
                            onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(animIn = SlideObject.ANIM_SLIDE) else it } } },
                            label = { Text("Dari kiri") }
                        )
                        FilterChip(
                            selected = sel.animIn == SlideObject.ANIM_UP,
                            onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(animIn = SlideObject.ANIM_UP) else it } } },
                            label = { Text("Dari bawah") }
                        )
                        FilterChip(
                            selected = sel.animIn == SlideObject.ANIM_ZOOM,
                            onClick = { vm.updateOnce { l -> l.map { if (it.id == sel.id) it.copy(animIn = SlideObject.ANIM_ZOOM) else it } } },
                            label = { Text("Zoom") }
                        )
                    }
                    PropertySlider(
                        "Tunda animasi", sel.animDelayMs.toFloat(), 0f, 2000f, decimals = 0, suffix = " ms",
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(animDelayMs = v.roundToInt()) } },
                        onCommit = { vm.endGesture() }
                    )
                    PropertySlider(
                        "Durasi animasi", sel.animDurationMs.toFloat(), 100f, 2000f, decimals = 0, suffix = " ms",
                        onChange = { v -> vm.beginGesture(); vm.updateObject(sel.id) { it.copy(animDurationMs = v.roundToInt()) } },
                        onCommit = { vm.endGesture() }
                    )
                    Spacer(Modifier.height(10.dp))

                    // Timeline keyframe (Tahap 4 — editor profesional).
                    Text("Timeline keyframe", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    if (sel.keyframes.isEmpty()) {
                        Text(
                            "Atur posisi objek, geser waktu, lalu tambahkan keyframe — objek bergerak mengikuti garis waktu saat slide tampil.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            vm.scrubPreviewTo(0)
                            vm.addKeyframe()
                        }) { Text("+ Keyframe awal") }
                    } else {
                        KeyframeTimeline(
                            keyframes = sel.keyframes,
                            previewTime = vm.previewTime.coerceAtLeast(0),
                            onScrub = { vm.scrubPreviewTo(it) },
                            onMoveStart = { vm.beginGesture() },
                            onMove = { index, t -> vm.moveKeyframe(index, t) },
                            onMoveEnd = {
                                vm.settleKeyframes()
                                vm.endGesture()
                            }
                        )
                        Column(
                            Modifier
                                .heightIn(max = 110.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            sel.keyframes.forEachIndexed { index, kf ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "%.1f".format(kf.tMs / 1000f) + " s • x ${(kf.x * 100).roundToInt()}% • y ${(kf.y * 100).roundToInt()}%",
                                        Modifier.weight(1f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    TextButton(onClick = { vm.removeKeyframe(index) }) {
                                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { vm.addKeyframe() }) { Text("+ Keyframe di waktu ini") }
                            TextButton(onClick = { vm.clearKeyframes(); vm.clearPreview() }) {
                                Text("Hapus semua", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (sel.groupId != null) {
                        TextButton(onClick = { vm.applyToGroup() }) {
                            Text("Terapkan gaya teks ke seluruh grup")
                        }
                        TextButton(onClick = { vm.applyAnimToGroup() }) {
                            Text("Salin animasi & keyframe ke grup")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { vm.duplicateSelected() }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Duplikat")
                        }
                        TextButton(onClick = { vm.deleteSelected() }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            } ?: run {
                SectionCard("Ketuk objek di kanvas") {
                    Text(
                        "Ketuk objek untuk memilih, tekan & geser untuk memindahkan. Gunakan panel properti untuk ukuran, rotasi, opasitas, dan lapisan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(48.dp))
        }
        if (duaPanel) {
            Row(Modifier.fillMaxSize().padding(padding).imePadding()) {
                Column(
                    Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianKanvas()
                }
                Column(
                    Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianAlat()
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                bagianKanvas()
                bagianAlat()
            }
        }
    }

    if (showAddText) {
        var textInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddText = false },
            title = { Text("Tambah Objek Teks") },
            text = {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Isi teks") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addText(textInput)
                    showAddText = false
                }) { Text("Tambah") }
            },
            dismissButton = {
                TextButton(onClick = { showAddText = false }) { Text("Batal") }
            }
        )
    }

    if (showMediaPicker) {
        val container = LocalAppContainer.current
        val mediaVm: MediaLibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
            key = "media-picker-object",
            initializer = { MediaLibraryViewModel(container) }
        )
        val mediaItems by mediaVm.items.collectAsStateWithLifecycle()
        MediaPickerDialog(
            files = mediaItems,
            onPick = { path ->
                vm.addImage(path)
                showMediaPicker = false
            },
            onDismiss = {
                showMediaPicker = false
                mediaVm.refresh()
            }
        )
    }

    vm.selected?.let { sel ->
        if (colorPickerOpen) {
            ColorSwatchPickerDialog(
                title = "Warna teks objek",
                currentHex = sel.colorHex,
                onPick = { hex ->
                    vm.updateOnce { list ->
                        list.map { if (it.id == sel.id) it.copy(colorHex = hex) else it }
                    }
                },
                onDismiss = { colorPickerOpen = false }
            )
        }
    }
}

@Composable
private fun PropertySlider(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    decimals: Int = 2,
    suffix: String = "",
    onChange: (Float) -> Unit,
    onCommit: () -> Unit
) {
    val display = if (decimals == 0) "${value.roundToInt()}$suffix"
    else String.format("%.${decimals}f$suffix", value)
    Text("$label: $display", style = MaterialTheme.typography.titleSmall)
    Slider(
        value = value,
        onValueChange = onChange,
        onValueChangeFinished = onCommit,
        valueRange = min..max
    )
}

// ---------------------------------------------------------------------------
// Kotak objek yang dapat dipilih & digeser
// ---------------------------------------------------------------------------

@Composable
private fun EditableObjectBox(
    obj: SlideObject,
    canvasW: Dp,
    canvasH: Dp,
    canvasWpx: Float,
    canvasHpx: Float,
    selected: Boolean,
    onSelect: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val alignment = when (obj.align) {
        SlideObject.ALIGN_LEFT -> Alignment.CenterStart
        SlideObject.ALIGN_RIGHT -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    Box(
        contentAlignment = alignment,
        modifier = Modifier
            .offset(x = canvasW * obj.x, y = canvasH * obj.y)
            .width(canvasW * obj.width)
            .height(canvasH * obj.height)
            .graphicsLayer {
                rotationZ = obj.rotation
                alpha = if (selected) obj.opacity.coerceAtLeast(0.6f) else obj.opacity
            }
            .then(
                if (selected) Modifier.border(2.dp, EditorAccent, RoundedCornerShape(6.dp))
                else Modifier
            )
            .pointerInput(obj.id, obj.locked) {
                if (!obj.locked) {
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() }
                    )
                }
            }
            .pointerInput(obj.id) {
                detectTapGestures { onSelect() }
            }
    ) {
        if (obj.type == SlideObject.TYPE_IMAGE) {
            AsyncImage(
                model = File(obj.imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = obj.text,
                color = obj.colorHex.toColor(),
                fontSize = obj.fontSizeSp.sp,
                lineHeight = (obj.fontSizeSp * 1.35f).sp,
                fontWeight = if (obj.bold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (obj.italic) FontStyle.Italic else FontStyle.Normal,
                textAlign = when (obj.align) {
                    SlideObject.ALIGN_LEFT -> TextAlign.Left
                    SlideObject.ALIGN_RIGHT -> TextAlign.Right
                    else -> TextAlign.Center
                },
                softWrap = true,
                modifier = Modifier.fillMaxSize().padding(4.dp)
            )
        }
        if (obj.locked) {
            Icon(
                Icons.Rounded.Lock,
                contentDescription = "Terkunci",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(14.dp)
            )
        }
    }
}


/**
 * Garis waktu keyframe visual: ketuk rel untuk lompat pratinjau,
 * seret titik keyframe untuk mengubah waktunya.
 */
@Composable
private fun KeyframeTimeline(
    keyframes: List<ObjKeyframe>,
    previewTime: Int,
    onScrub: (Int) -> Unit,
    onMoveStart: () -> Unit,
    onMove: (Int, Int) -> Unit,
    onMoveEnd: () -> Unit
) {
    var widthPx by remember { mutableStateOf(1f) }
    val maxMs = SlideObject.TIMELINE_MAX_MS.toFloat()
    Column {
        Text(
            "Waktu pratinjau: " + "%.1f".format(previewTime / 1000f) + " s",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onScrub(((offset.x / size.width) * SlideObject.TIMELINE_MAX_MS).roundToInt())
                    }
                }
        ) {
            // Rel garis waktu
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            // Penanda waktu pratinjau
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(2.dp)
                    .height(40.dp)
                    .graphicsLayer { translationX = widthPx * (previewTime / maxMs) }
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            )
            // Titik keyframe yang bisa diseret
            keyframes.forEachIndexed { index, kf ->
                val latestTMs = remember(index) { mutableStateOf(kf.tMs) }
                latestTMs.value = kf.tMs
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .size(16.dp)
                        .graphicsLayer {
                            translationX = widthPx * (kf.tMs / maxMs) - 8.dp.toPx() / 2f
                        }
                        .pointerInput(index) {
                            // base dibaca dari holder yang selalu segar saat komposisi,
                            // agar drag berulang tidak memakai nilai usang.
                            detectHorizontalDragGestures(
                                onDragStart = { _ -> onMoveStart() },
                                onDragEnd = { onMoveEnd() },
                                onDragCancel = { onMoveEnd() }
                            ) { change, amount ->
                                change.consume()
                                val deltaMs =
                                    (amount / size.width * SlideObject.TIMELINE_MAX_MS).roundToInt()
                                onMove(index, latestTMs.value + deltaMs)
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            if (previewTime >= kf.tMs) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.tertiary
                        )
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("0 s", style = MaterialTheme.typography.labelSmall)
            Text("%.0f s".format(maxMs / 1000f), style = MaterialTheme.typography.labelSmall)
        }
    }
}
