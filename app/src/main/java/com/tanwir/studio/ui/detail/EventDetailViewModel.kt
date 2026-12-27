package com.tanwir.studio.ui.detail

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.AgendaStatus
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.ui.onboarding.StepFlags
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.domain.PaletteSpec
import com.tanwir.studio.domain.TemplateAgendaItem
import com.tanwir.studio.domain.TemplateApplier
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.domain.GameActionRow
import com.tanwir.studio.domain.GameRecap
import com.tanwir.studio.domain.GameStats
import com.tanwir.studio.domain.RecapRow
import com.tanwir.studio.domain.TemplateSlide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import com.tanwir.studio.data.repository.BerkasGaya
import com.tanwir.studio.domain.GayaFavoritMerger

class EventDetailViewModel(
    private val container: AppContainer,
    val eventId: Long
) : ViewModel() {

    val event: StateFlow<EventEntity?> = container.eventRepo.observeById(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val agenda: StateFlow<List<AgendaItemEntity>> = container.agendaRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val slides: StateFlow<List<SlideEntity>> = container.slideRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val runningConfig: StateFlow<RunningTextConfigEntity> =
        container.runningTextRepo.observeConfig(eventId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                RunningTextConfigEntity(eventId = eventId)
            )

    val messages: StateFlow<List<RunningTextMessageEntity>> =
        container.runningTextRepo.observeMessages(eventId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Gaya favorit milik acara LAIN (Iterasi 63) — bahan dialog "Salin dari
     * acara lain". Dideklarasikan sebelum blok `init` bersama state lain.
     */
    val gayaAcaraLain: StateFlow<List<GayaAcaraLain>> =
        combine(
            container.eventRepo.observeAll(),
            container.runningTextRepo.observeAllPresets()
        ) { daftarAcara, semuaGaya ->
            val namaAcara = daftarAcara.associate { it.id to it.name }
            semuaGaya
                .filter { it.eventId != eventId }
                .mapNotNull { preset ->
                    namaAcara[preset.eventId]?.let { nama ->
                        GayaAcaraLain(namaAcara = nama, preset = preset)
                    }
                }
                .sortedWith(compareBy({ it.namaAcara.lowercase() }, { it.preset.name.lowercase() }))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Gaya teks berjalan favorit acara ini (Iterasi 62). Dideklarasikan
     * sebelum blok `init` — state turunan ini dibaca layar begitu dibuka,
     * dan urutan deklarasi harus tetap sama agar tidak null saat init jalan.
     */
    val presets: StateFlow<List<RunningTextPresetEntity>> =
        container.runningTextRepo.observePresets(eventId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val templates: StateFlow<List<EventTemplateEntity>> = container.templateRepo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val islamicContent: StateFlow<List<IslamicContentEntity>> =
        container.contentRepo.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            container.settingsRepo.setLastEvent(eventId)
            container.runningTextRepo.ensureConfig(eventId)
        }
    }

    // ------------------------------------------------------------------ agenda

    fun saveAgenda(item: AgendaItemEntity) = viewModelScope.launch {
        container.agendaRepo.upsert(item)
    }

    fun addAgenda(title: String, officer: String, durationMinutes: Int, startText: String) =
        viewModelScope.launch {
            val nextIndex = agenda.value.size
            container.agendaRepo.upsert(
                AgendaItemEntity(
                    eventId = eventId,
                    title = title,
                    officer = officer,
                    durationMinutes = durationMinutes,
                    startText = startText,
                    orderIndex = nextIndex
                )
            )
        }

    fun deleteAgenda(item: AgendaItemEntity) = viewModelScope.launch {
        container.agendaRepo.delete(item)
    }

    fun moveAgenda(fromIndex: Int, toIndex: Int) {
        val current = agenda.value.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        viewModelScope.launch {
            current.forEachIndexed { index, item ->
                container.agendaRepo.updateOrder(item.id, index)
            }
        }
    }

    fun setAgendaStatus(id: Long, status: String) = viewModelScope.launch {
        container.agendaRepo.updateStatus(id, status)
    }

    fun startAgenda(item: AgendaItemEntity) = viewModelScope.launch {
        agenda.value
            .filter { it.status == AgendaStatus.ACTIVE && it.id != item.id }
            .forEach { container.agendaRepo.updateStatus(it.id, AgendaStatus.DONE) }
        container.agendaRepo.updateStatus(item.id, AgendaStatus.ACTIVE)
    }

    fun resetAgendaStatuses() = viewModelScope.launch {
        container.agendaRepo.updateStatusByEvent(eventId, AgendaStatus.PENDING)
    }

    // ------------------------------------------------------------------- slide

    private suspend fun currentPalette(): PaletteSpec {
        val template = container.templateRepo.get(event.value?.templateId ?: "")
        return template?.let { container.templateRepo.decodePalette(it) }
            ?: container.templateRepo.decodePalette(
                container.templateRepo.get("islamic-emerald") ?: return defaultPalette()
            )
    }

    private fun defaultPalette() = PaletteSpec(
        bg1 = "#0A1712", bg2 = "#123C2C", accent = "#34B27B",
        onBg = "#F1F7F3", onAccent = "#05231A", muted = "#A3C0B2"
    )

    fun addSlide(layout: String, onCreated: (Long) -> Unit) = viewModelScope.launch {
        val palette = currentPalette()
        val order = slides.value.size
        val id = container.slideRepo.save(
            SlideEntity(
                eventId = eventId,
                orderIndex = order,
                layout = layout,
                bgColor = palette.bg1,
                textColor = palette.onBg,
                accentColor = palette.accent
            )
        )
        onCreated(id)
    }

    fun insertFromContent(content: IslamicContentEntity, onCreated: (Long) -> Unit) =
        viewModelScope.launch {
            val palette = currentPalette()
            val order = slides.value.size
            val id = container.slideRepo.save(
                SlideEntity(
                    eventId = eventId,
                    orderIndex = order,
                    layout = SlideLayout.ARABIC,
                    title = content.title,
                    arabic = content.arabic,
                    latin = content.latin,
                    translation = content.translation,
                    source = content.source,
                    bgColor = palette.bg1,
                    textColor = palette.onBg,
                    accentColor = palette.accent
                )
            )
            onCreated(id)
        }

    fun duplicateSlide(slide: SlideEntity) = viewModelScope.launch {
        val order = slides.value.size
        container.slideRepo.save(slide.copy(id = 0, orderIndex = order))
    }

    fun deleteSlide(slide: SlideEntity) = viewModelScope.launch {
        container.slideRepo.delete(slide)
    }

    fun moveSlide(fromIndex: Int, toIndex: Int) {
        val current = slides.value.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        viewModelScope.launch {
            current.forEachIndexed { index, item ->
                container.slideRepo.updateOrder(item.id, index)
            }
        }
    }

    // ------------------------------------------------------------ teks berjalan

    suspend fun loadRunningConfig(): RunningTextConfigEntity =
        container.runningTextRepo.getConfigOrDefault(eventId)

    fun saveRunningConfig(config: RunningTextConfigEntity) = viewModelScope.launch {
        container.runningTextRepo.upsertConfig(config)
    }

    fun addMessage(text: String, enabled: Boolean, scheduleStart: String, scheduleEnd: String) =
        viewModelScope.launch {
            container.runningTextRepo.upsertMessage(
                RunningTextMessageEntity(
                    eventId = eventId,
                    text = text,
                    enabled = enabled,
                    scheduleStart = scheduleStart,
                    scheduleEnd = scheduleEnd
                )
            )
        }

    fun updateMessage(message: RunningTextMessageEntity) = viewModelScope.launch {
        container.runningTextRepo.upsertMessage(message)
    }

    fun deleteMessage(message: RunningTextMessageEntity) = viewModelScope.launch {
        container.runningTextRepo.deleteMessage(message)
    }

    fun setAllMessagesEnabled(enabled: Boolean) = viewModelScope.launch {
        messages.value.forEach { container.runningTextRepo.upsertMessage(it.copy(enabled = enabled)) }
    }

    /**
     * Menyimpan gaya teks berjalan saat ini sebagai favorit acara ini.
     *
     * Aturan yang dijaga (supaya daftar tidak menumpuk sampah):
     * - nama kosong diabaikan (tombol simpan sudah dinonaktifkan di layar);
     * - nama yang sama (tanpa membedakan huruf besar/kecil) MENGGANTI gaya
     *   lama, bukan membuat duplikat;
     * - jumlah favorit dibatasi 12 per acara agar deretan chip tetap ringkas.
     * Mengembalikan `true` bila tersimpan.
     */
    fun simpanGayaFavorit(
        nama: String,
        config: RunningTextConfigEntity,
        onResult: (Boolean) -> Unit = {}
    ) = viewModelScope.launch {
        val bersih = nama.trim().take(28)
        val tersimpan = if (bersih.isEmpty()) {
            false
        } else {
            runCatching {
                val lama = presets.value
                val sama = lama.firstOrNull { it.name.equals(bersih, ignoreCase = true) }
                if (sama == null && lama.size >= 12) return@runCatching false
                container.runningTextRepo.upsertPreset(
                    RunningTextPresetEntity(
                        id = sama?.id ?: 0,
                        eventId = eventId,
                        name = bersih,
                        bgColor = config.bgColor,
                        textColor = config.textColor,
                        opacityPercent = config.opacityPercent,
                        speedLevel = config.speedLevel,
                        textSizeSp = config.textSizeSp,
                        position = config.position,
                        gapSeconds = config.gapSeconds,
                        direction = config.direction,
                        styleId = config.styleId
                    )
                )
                true
            }.getOrDefault(false)
        }
        onResult(tersimpan)
    }

    fun hapusGayaFavorit(preset: RunningTextPresetEntity) = viewModelScope.launch {
        container.runningTextRepo.deletePreset(preset)
    }

    /**
     * Menyalin satu gaya dari acara lain ke acara ini (Iterasi 63).
     * Mengembalikan jumlah gaya yang benar-benar tersimpan (0 = batas penuh /
     * nama kosong). Aturan penggabungan ada di [GayaFavoritMerger] agar teruji.
     */
    fun salinGayaDariAcaraLain(
        preset: RunningTextPresetEntity,
        onResult: (Int) -> Unit = {}
    ) = viewModelScope.launch {
        val hasil = GayaFavoritMerger.gabung(
            yangAda = presets.value,
            masuk = listOf(preset),
            eventId = eventId
        )
        hasil.tersimpan.forEach { container.runningTextRepo.upsertPreset(it) }
        onResult(hasil.jumlahTersimpan)
    }

    /** Ekspor gaya acara ini ke berkas .json kecil; mengembalikan jumlah gaya. */
    fun eksporGaya(uri: Uri, onResult: (Int?) -> Unit = {}) = viewModelScope.launch {
        val daftar = presets.value
        val hasil = runCatching {
            val berkas = BerkasGaya(
                acara = event.value?.name.orEmpty(),
                gaya = daftar.map { GayaFavoritMerger.bersihkan(it, eventId = 0) }
            )
            val teks = container.json.encodeToString(berkas)
            withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openOutputStream(uri)
                    ?.bufferedWriter()?.use { it.write(teks) }
                    ?: error("gagal membuka berkas keluaran")
            }
            daftar.size
        }.getOrNull()
        onResult(hasil)
    }

    /**
     * Impor gaya dari berkas .json (kiriman panitia lain). Mengembalikan jumlah
     * gaya yang tersimpan setelah digabung dengan gaya acara ini (null = gagal).
     */
    fun imporGaya(uri: Uri, onResult: (Int?) -> Unit = {}) = viewModelScope.launch {
        val hasil = runCatching {
            val teks = withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
            } ?: error("berkas kosong")
            val berkas = container.json.decodeFromString<BerkasGaya>(teks)
            val gabung = GayaFavoritMerger.gabung(
                yangAda = presets.value,
                masuk = berkas.gaya,
                eventId = eventId
            )
            gabung.tersimpan.forEach { container.runningTextRepo.upsertPreset(it) }
            gabung.jumlahTersimpan
        }.getOrNull()
        onResult(hasil)
    }

    /** Nama berkas usulan untuk berbagi gaya (berlabel tanggal & jam). */
    fun namaBerkasGaya(): String =
        "tanwir-gaya-" + java.text.SimpleDateFormat(
            "yyyy-MM-dd-HHmm",
            java.util.Locale.US
        ).format(java.util.Date()) + ".json"

    // -------------------------------------------------------------- opsi acara

    fun setStatus(status: String) = viewModelScope.launch {
        container.eventRepo.setStatus(eventId, status)
    }

    fun setArchived(archived: Boolean) = viewModelScope.launch {
        container.eventRepo.setArchived(eventId, archived)
    }

    fun applyTemplate(templateId: String) = viewModelScope.launch {
        val template = container.templateRepo.get(templateId) ?: return@launch
        container.agendaRepo.deleteByEvent(eventId)
        container.slideRepo.deleteByEvent(eventId)
        TemplateApplier.agendaOf(container.templateRepo, template, eventId)
            .forEach { container.agendaRepo.upsert(it) }
        TemplateApplier.slidesOf(container.templateRepo, template, eventId)
            .forEach { container.slideRepo.save(it) }
    }

    fun saveAsTemplate(name: String) = viewModelScope.launch {
        val current = event.value ?: return@launch
        val palette = currentPalette()
        container.templateRepo.saveCustom(
            name = name.ifBlank { current.name },
            category = current.location.ifBlank { "Template pribadi" },
            palette = palette,
            agenda = agenda.value.map {
                TemplateAgendaItem(it.title, it.officer, it.durationMinutes)
            },
            slides = slides.value.map {
                TemplateSlide(
                    layout = it.layout,
                    title = it.title,
                    subtitle = it.subtitle,
                    arabic = it.arabic,
                    latin = it.latin,
                    translation = it.translation,
                    body = it.body,
                    source = it.source
                )
            }
        )
    }

    /** Jejak aksi permainan (pelaku + waktu) untuk rekap. */
    val actions: StateFlow<List<GameActionEntity>> =
        container.gameActionRepo.observeByEvent(eventId)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Baris rekap hasil permainan (undian, voting, papan skor) + jejak aksi. */
    private fun actionRows(): List<GameActionRow> = actions.value.map { action ->
        GameActionRow(action.atMillis, action.actor, action.action, action.detail, action.slideNumber)
    }

    fun recapRows(): List<RecapRow> = GameRecap.build(slides.value, actionRows())

    /** Statistik ringkas acara (partisipasi & aktivitas permainan). */
    fun stats(): GameStats = GameRecap.stats(actionRows())

    /** Irama partisipasi: jumlah suara per menit untuk [minutes] menit terakhir. */
    fun votesPerMinute(minutes: Int = 30): List<Int> =
        GameRecap.votesPerMinute(actionRows(), minutes)

    /** Ekspor rekap hasil permainan sebagai CSV (bisa dibuka di Excel/Sheets). */
    fun exportRecap(uri: Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val rows = recapRows()
        val ok = runCatching {
            val name = event.value?.name ?: "Acara"
            val csv = GameRecap.toCsv(name, rows, stats = stats())
            container.appContext.contentResolver.openOutputStream(uri)
                ?.bufferedWriter()?.use { writer -> writer.write(csv) }
                ?: error("gagal membuka berkas keluaran")
            true
        }.getOrDefault(false)
        if (ok) StepFlags.mark(container.appContext, StepFlags.RECAP)
        onResult(ok)
    }

    fun deleteEvent(onDone: () -> Unit) = viewModelScope.launch {
        val current = event.value ?: return@launch
        container.eventOps.deleteCascade(current)
        onDone()
    }

    /**
     * Ekspor acara (beserta agenda, slide, teks berjalan) ke berkas JSON.
     */
    fun exportTo(uri: Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = runCatching {
            val backup = container.eventOps.export(eventId) ?: error("acara tidak ditemukan")
            container.appContext.contentResolver.openOutputStream(uri)
                ?.bufferedWriter()?.use { writer ->
                    writer.write(container.json.encodeToString(backup))
                } ?: error("gagal membuka berkas keluaran")
            true
        }.getOrDefault(false)
        onResult(ok)
    }
}

/**
 * Satu gaya favorit beserta nama acara asalnya — bahan dialog
 * "Salin gaya dari acara lain" (Iterasi 63).
 */
data class GayaAcaraLain(
    val namaAcara: String,
    val preset: RunningTextPresetEntity
)
