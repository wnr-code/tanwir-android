package com.tanwir.studio.data.repository

import com.tanwir.studio.data.local.dao.AgendaDao
import com.tanwir.studio.data.local.dao.EventDao
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.data.local.dao.GameActionDao
import com.tanwir.studio.data.local.dao.IslamicContentDao
import com.tanwir.studio.data.local.dao.MediaItemDao
import com.tanwir.studio.data.local.dao.RunningTextDao
import com.tanwir.studio.data.local.dao.SettingsDao
import com.tanwir.studio.data.local.dao.SlideDao
import com.tanwir.studio.data.local.dao.TemplateDao
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventStatus
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.seed.BuiltinTemplates
import com.tanwir.studio.data.seed.IslamicContentSeed
import com.tanwir.studio.domain.PaletteSpec
import com.tanwir.studio.domain.TemplateAgendaItem
import com.tanwir.studio.domain.TemplateSlide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// ---------------------------------------------------------------------------
// Acara
// ---------------------------------------------------------------------------

class EventRepository(private val dao: EventDao) {
    fun observeAll(): Flow<List<EventEntity>> = dao.observeAll()
    fun observeById(id: Long): Flow<EventEntity?> = dao.observeById(id)
    suspend fun get(id: Long): EventEntity? = dao.getById(id)
    suspend fun getAllSnapshot(): List<EventEntity> = dao.getAll()
    suspend fun count(): Int = dao.count()
    suspend fun save(event: EventEntity): Long = dao.upsert(event)
    suspend fun delete(event: EventEntity) = dao.delete(event)
    suspend fun clearAll() = dao.clearAll()
    suspend fun setStatus(id: Long, status: String) =
        dao.updateStatus(id, status, System.currentTimeMillis())

    suspend fun setArchived(id: Long, archived: Boolean) =
        dao.setArchived(id, archived, System.currentTimeMillis())
}

class AgendaRepository(private val dao: AgendaDao) {
    fun observeByEvent(eventId: Long): Flow<List<AgendaItemEntity>> = dao.observeByEvent(eventId)
    suspend fun getByEvent(eventId: Long): List<AgendaItemEntity> = dao.getByEvent(eventId)
    suspend fun count(): Int = dao.count()
    suspend fun upsert(item: AgendaItemEntity): Long = dao.upsert(item)
    suspend fun delete(item: AgendaItemEntity) = dao.delete(item)
    suspend fun deleteByEvent(eventId: Long) = dao.deleteByEvent(eventId)
    suspend fun updateOrder(id: Long, orderIndex: Int) = dao.updateOrder(id, orderIndex)
    suspend fun updateStatus(id: Long, status: String) = dao.updateStatus(id, status)
    suspend fun updateStatusByEvent(eventId: Long, status: String) =
        dao.updateStatusByEvent(eventId, status)
    suspend fun clearAll() = dao.clearAll()
}

class SlideRepository(private val dao: SlideDao) {
    fun observeByEvent(eventId: Long): Flow<List<SlideEntity>> = dao.observeByEvent(eventId)
    suspend fun getByEvent(eventId: Long): List<SlideEntity> = dao.getByEvent(eventId)
    suspend fun get(slideId: Long): SlideEntity? = dao.getById(slideId)
    suspend fun count(): Int = dao.count()
    suspend fun save(slide: SlideEntity): Long =
        dao.upsert(slide.copy(updatedAt = System.currentTimeMillis()))

    suspend fun delete(slide: SlideEntity) = dao.delete(slide)
    suspend fun deleteByEvent(eventId: Long) = dao.deleteByEvent(eventId)
    suspend fun clearAll() = dao.clearAll()
    suspend fun updateOrder(id: Long, orderIndex: Int) = dao.updateOrder(id, orderIndex)
}

class RunningTextRepository(private val dao: RunningTextDao) {
    fun observeConfig(eventId: Long): Flow<RunningTextConfigEntity> =
        dao.observeConfig(eventId).map { it ?: defaultConfig(eventId) }

    suspend fun getConfigOrDefault(eventId: Long): RunningTextConfigEntity =
        dao.getConfig(eventId) ?: defaultConfig(eventId)

    suspend fun ensureConfig(eventId: Long) {
        if (dao.getConfig(eventId) == null) dao.upsertConfig(defaultConfig(eventId))
    }

    suspend fun upsertConfig(config: RunningTextConfigEntity) = dao.upsertConfig(config)

    suspend fun clearAll() {
        dao.clearAllMessages()
        dao.clearAllConfigs()
    }

    fun observeMessages(eventId: Long): Flow<List<RunningTextMessageEntity>> =
        dao.observeMessages(eventId)

    suspend fun getMessages(eventId: Long): List<RunningTextMessageEntity> = dao.getMessages(eventId)
    suspend fun upsertMessage(message: RunningTextMessageEntity): Long = dao.upsertMessage(message)
    suspend fun deleteMessage(message: RunningTextMessageEntity) = dao.deleteMessage(message)

    suspend fun deleteConfig(eventId: Long) = dao.deleteConfig(eventId)
    suspend fun deleteMessagesByEvent(eventId: Long) = dao.deleteMessagesByEvent(eventId)

    // ------------------------------------------------ gaya favorit (Iterasi 62)

    fun observePresets(eventId: Long): Flow<List<RunningTextPresetEntity>> =
        dao.observePresets(eventId)

    suspend fun getPresets(eventId: Long): List<RunningTextPresetEntity> =
        dao.getPresets(eventId)

    suspend fun getAllPresets(): List<RunningTextPresetEntity> = dao.getAllPresets()

    fun observeAllPresets(): Flow<List<RunningTextPresetEntity>> = dao.observeAllPresets()

    suspend fun upsertPreset(preset: RunningTextPresetEntity): Long =
        dao.upsertPreset(preset)

    suspend fun deletePreset(preset: RunningTextPresetEntity) = dao.deletePreset(preset)

    suspend fun deletePresetsByEvent(eventId: Long) = dao.deletePresetsByEvent(eventId)

    suspend fun clearAllPresets() = dao.clearAllPresets()

    private fun defaultConfig(eventId: Long) = RunningTextConfigEntity(eventId = eventId)
}

class TemplateRepository(private val dao: TemplateDao, private val json: Json) {
    fun observeAll(): Flow<List<EventTemplateEntity>> = dao.observeAll()
    suspend fun get(id: String): EventTemplateEntity? = dao.getById(id)
    suspend fun deleteById(id: String) = dao.deleteById(id)

    suspend fun saveCustom(
        name: String,
        category: String,
        palette: PaletteSpec,
        agenda: List<TemplateAgendaItem>,
        slides: List<TemplateSlide>
    ) {
        val entity = EventTemplateEntity(
            id = "custom-" + System.currentTimeMillis(),
            name = name,
            category = category,
            builtIn = false,
            paletteJson = json.encodeToString(palette),
            agendaJson = json.encodeToString(agenda),
            slidesJson = json.encodeToString(slides)
        )
        dao.upsertAll(listOf(entity))
    }

    fun decodePalette(entity: EventTemplateEntity): PaletteSpec =
        runCatching { json.decodeFromString<PaletteSpec>(entity.paletteJson) }
            .getOrDefault(BuiltinTemplates.defaultPalette)

    fun decodeAgenda(entity: EventTemplateEntity): List<TemplateAgendaItem> =
        runCatching { json.decodeFromString<List<TemplateAgendaItem>>(entity.agendaJson) }
            .getOrDefault(emptyList())

    fun decodeSlides(entity: EventTemplateEntity): List<TemplateSlide> =
        runCatching { json.decodeFromString<List<TemplateSlide>>(entity.slidesJson) }
            .getOrDefault(emptyList())

    suspend fun observeAllSnapshot(): List<EventTemplateEntity> =
        dao.observeAllOnce()

    suspend fun upsertCustoms(templates: List<EventTemplateEntity>) =
        dao.upsertAll(templates)

    suspend fun clearCustom() = dao.clearCustom()

    /**
     * Menanam template bawaan yang belum ada. Aman untuk pembaruan versi:
     * template kustom buatan pengguna tidak pernah ditimpa/dihapus.
     */
    suspend fun seedIfEmpty() {
        val existing = dao.observeAllOnce().map { it.id }.toSet()
        val missing = BuiltinTemplates.all().filter { it.id !in existing }
        if (missing.isNotEmpty()) dao.upsertAll(missing)
    }
}

class ContentRepository(private val dao: IslamicContentDao) {
    fun observeAll(): Flow<List<IslamicContentEntity>> = dao.observeAll()
    suspend fun count(): Int = dao.count()

    /** Menanam konten bawaan yang belum ada (aman terhadap pembaruan versi). */
    suspend fun seedIfEmpty() {
        val existing = dao.titles().toSet()
        val missing = IslamicContentSeed.items.filter { it.title !in existing }
        if (missing.isNotEmpty()) dao.insertAll(missing)
    }
}

class MediaRepository(private val dao: MediaItemDao) {
    fun observeAll(): Flow<List<MediaItemEntity>> = dao.observeAll()
    suspend fun count(): Int = dao.count()
    suspend fun allPaths(): Set<String> = dao.allPaths().toSet()
    suspend fun observeAllSnapshot(): List<MediaItemEntity> = dao.observeAllOnce()
    suspend fun upsert(item: MediaItemEntity) = dao.upsert(item)
    suspend fun delete(item: MediaItemEntity) = dao.delete(item)
}

class SettingsRepository(private val dao: SettingsDao) {
    fun observe(): Flow<SettingsEntity> = dao.observe().map { it ?: SettingsEntity() }

    suspend fun ensureDefaults() {
        if (dao.get() == null) dao.upsert(SettingsEntity())
    }

    suspend fun getSnapshot(): SettingsEntity? = dao.get()
    suspend fun upsert(settings: SettingsEntity) = dao.upsert(settings)

    /**
     * Ubah pengaturan secara atomik (Iterasi 88).
     *
     * Dulu baca-ubah-tulis tanpa kunci: bila dua perubahan datang hampir
     * bersamaan — mis. operator menyunting Brand Kit dari remote sementara
     * pengguna mengganti tema di Theme Studio — perubahan yang lebih dulu
     * selesai bisa **tertimpa** dan hilang tanpa pesan. Sekarang setiap perubahan
     * mengambil [kunciUpdate] lebih dulu, jadi hasil akhirnya memuat keduanya.
     */
    private val kunciUpdate = kotlinx.coroutines.sync.Mutex()

    suspend fun update(transform: (SettingsEntity) -> SettingsEntity) {
        kunciUpdate.withLock {
            val current = dao.get() ?: SettingsEntity()
            dao.upsert(transform(current))
        }
    }

    suspend fun setLastEvent(id: Long) = update { it.copy(lastEventId = id) }
    suspend fun setTheme(themeId: String) = update { it.copy(appThemeId = themeId) }
    suspend fun setDarkMode(mode: String) = update { it.copy(darkMode = mode) }
    suspend fun setRadiusOverride(value: Int) = update { it.copy(radiusOverride = value) }
    suspend fun setDepthOverride(value: Int) = update { it.copy(depthOverride = value) }

    // Batas media adaptif
    suspend fun setMediaMode(mode: String) = update { it.copy(mediaMode = mode) }
    suspend fun setMediaReserveMb(value: Int) = update { it.copy(mediaReserveMb = value.coerceIn(256, 16384)) }
    suspend fun setMediaHardMaxMb(value: Int) = update { it.copy(mediaHardMaxMb = value.coerceIn(128, 65536)) }
    suspend fun setMediaManualMaxMb(value: Int) = update { it.copy(mediaManualMaxMb = value.coerceIn(32, 65536)) }

    suspend fun setAutoBackup(enabled: Boolean) = update { it.copy(autoBackupEnabled = enabled) }

    // Relay laporan bug/kerusakan
    suspend fun setReportEnabled(enabled: Boolean) = update { it.copy(reportEnabled = enabled) }

    suspend fun setReportEndpoint(url: String) = update {
        val clean = url.trim()
        it.copy(
            reportEndpoint = if (clean.startsWith("https://") || clean.startsWith("http://")) clean
            else it.reportEndpoint
        )
    }

    suspend fun setReportCredentials(appId: String, appKey: String) = update {
        it.copy(reportAppId = appId.trim(), reportAppKey = appKey.trim())
    }

    suspend fun setReportAutoSend(enabled: Boolean) = update { it.copy(reportAutoSend = enabled) }

    // Server voting penonton (halaman HTML lokal)
    suspend fun setVoteServerEnabled(enabled: Boolean) = update { it.copy(voteServerEnabled = enabled) }

    suspend fun setVotePort(port: Int) = update { it.copy(votePort = port.coerceIn(1024, 65535)) }
}

/**
 * Jejak aksi permainan per acara (undian, voting, papan skor).
 * Disimpan maksimal 300 aksi terbaru per acara agar ringan.
 */
class GameActionRepository(private val dao: GameActionDao) {

    fun observeByEvent(eventId: Long): Flow<List<GameActionEntity>> = dao.observeByEvent(eventId)

    /** Snapshot untuk cadangan (urut lama→baru). */
    suspend fun snapshot(eventId: Long): List<GameActionEntity> = dao.snapshot(eventId)

    /** Memulihkan aksi dari cadangan. */
    suspend fun restoreAll(items: List<GameActionEntity>) {
        items.forEach { dao.insert(it) }
    }

    suspend fun record(action: GameActionEntity) {
        dao.insert(action)
        dao.prune(action.eventId, MAX_PER_EVENT)
    }

    suspend fun deleteByEvent(eventId: Long) = dao.deleteByEvent(eventId)
    suspend fun clearAll() = dao.clearAll()

    companion object {
        const val MAX_PER_EVENT = 300
    }
}

/**
 * Operasi lintas tabel: duplikasi & penghapusan menyeluruh sebuah acara.
 */
class EventOps(
    private val eventRepo: EventRepository,
    private val agendaRepo: AgendaRepository,
    private val slideRepo: SlideRepository,
    private val runningTextRepo: RunningTextRepository,
    private val gameActionRepo: GameActionRepository
) {
    suspend fun duplicate(event: EventEntity): Long {
        val now = System.currentTimeMillis()
        val newId = eventRepo.save(
            event.copy(
                id = 0,
                name = event.name + " (Salinan)",
                status = EventStatus.DRAFT,
                archived = false,
                createdAt = now,
                updatedAt = now
            )
        )
        agendaRepo.getByEvent(event.id).forEach {
            agendaRepo.upsert(it.copy(id = 0, eventId = newId))
        }
        slideRepo.getByEvent(event.id).forEach {
            slideRepo.save(it.copy(id = 0, eventId = newId))
        }
        runningTextRepo.getConfigOrDefault(event.id).let {
            runningTextRepo.upsertConfig(it.copy(eventId = newId))
        }
        runningTextRepo.getMessages(event.id).forEach {
            runningTextRepo.upsertMessage(it.copy(id = 0, eventId = newId))
        }
        return newId
    }

    suspend fun deleteCascade(event: EventEntity) {
        agendaRepo.deleteByEvent(event.id)
        slideRepo.deleteByEvent(event.id)
        runningTextRepo.deleteMessagesByEvent(event.id)
        runningTextRepo.deleteConfig(event.id)
        runningTextRepo.deletePresetsByEvent(event.id)
        gameActionRepo.deleteByEvent(event.id)
        eventRepo.delete(event)
    }

    /** Menghapus seluruh data acara (dipakai proses restore penuh). */
    suspend fun wipeAll() {
        agendaRepo.clearAll()
        slideRepo.clearAll()
        runningTextRepo.clearAll()
        runningTextRepo.clearAllPresets()
        gameActionRepo.clearAll()
        eventRepo.clearAll()
    }

    /**
     * Menyiapkan cadangan acara untuk diekspor ke berkas JSON.
     */
    suspend fun export(eventId: Long): EventBackup? {
        val current = eventRepo.get(eventId) ?: return null
        return EventBackup(
            event = current.copy(id = 0, logoPath = "", archived = false),
            agenda = agendaRepo.getByEvent(eventId).map { it.copy(id = 0, eventId = 0) },
            slides = slideRepo.getByEvent(eventId).map { it.copy(id = 0, eventId = 0, imagePath = "") },
            runningConfig = runningTextRepo.getConfigOrDefault(eventId).copy(eventId = 0),
            messages = runningTextRepo.getMessages(eventId).map { it.copy(id = 0, eventId = 0) },
            presets = runningTextRepo.getPresets(eventId).map { it.copy(id = 0, eventId = 0) },
            gameActions = gameActionRepo.snapshot(eventId).map { it.copy(id = 0, eventId = 0) }
        )
    }

    /**
     * Memulihkan acara dari hasil ekspor sebagai acara baru (status draft).
     */
    suspend fun import(backup: EventBackup): Long {
        val now = System.currentTimeMillis()
        val newId = eventRepo.save(
            backup.event.copy(
                id = 0,
                logoPath = "",
                status = EventStatus.DRAFT,
                archived = false,
                createdAt = now,
                updatedAt = now
            )
        )
        backup.agenda.forEach { agendaRepo.upsert(it.copy(id = 0, eventId = newId)) }
        backup.slides.forEach { slideRepo.save(it.copy(id = 0, eventId = newId, imagePath = "")) }
        val config = backup.runningConfig
        if (config != null) {
            runningTextRepo.upsertConfig(config.copy(eventId = newId))
        } else {
            runningTextRepo.ensureConfig(newId)
        }
        backup.messages.forEach { runningTextRepo.upsertMessage(it.copy(id = 0, eventId = newId)) }
        backup.presets.forEach { runningTextRepo.upsertPreset(it.copy(id = 0, eventId = newId)) }
        gameActionRepo.restoreAll(backup.gameActions.map { it.copy(id = 0, eventId = newId) })
        return newId
    }
}
