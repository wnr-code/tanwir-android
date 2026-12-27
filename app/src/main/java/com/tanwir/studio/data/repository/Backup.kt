package com.tanwir.studio.data.repository

import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.domain.NavigasiBackup
import androidx.room.withTransaction
import kotlinx.serialization.Serializable

/**
 * Format cadangan satu acara (ekspor/impor berkas .json).
 * Path media lokal sengaja dikosongkan saat ekspor agar berkas tetap
 * portabel antar perangkat.
 */
@Serializable
data class EventBackup(
    val version: Int = 1,
    val event: EventEntity,
    val agenda: List<AgendaItemEntity> = emptyList(),
    val slides: List<SlideEntity> = emptyList(),
    val runningConfig: RunningTextConfigEntity? = null,
    val messages: List<RunningTextMessageEntity> = emptyList(),
    /** Jejak aksi permainan (undian/voting/skor) milik acara ini. */
    val gameActions: List<GameActionEntity> = emptyList(),
    /** Gaya teks berjalan favorit milik acara ini (Iterasi 62). */
    val presets: List<RunningTextPresetEntity> = emptyList()
)

/**
 * Format cadangan seluruh aplikasi (semua acara + template pribadi + pengaturan).
 */
@Serializable
data class FullBackup(
    val version: Int = 1,
    val events: List<EventEntity> = emptyList(),
    val agenda: List<AgendaItemEntity> = emptyList(),
    val slides: List<SlideEntity> = emptyList(),
    val runningConfigs: List<RunningTextConfigEntity> = emptyList(),
    val runningMessages: List<RunningTextMessageEntity> = emptyList(),
    val customTemplates: List<EventTemplateEntity> = emptyList(),
    val settings: SettingsEntity? = null,
    /** Metadata media (berkas fisiknya disertakan pada cadangan ZIP). */
    val media: List<MediaItemEntity> = emptyList(),
    /** Jejak aksi permainan seluruh acara. */
    val gameActions: List<GameActionEntity> = emptyList(),
    /**
     * Gaya teks berjalan favorit seluruh acara (Iterasi 62). Berkas cadangan
     * versi lama tidak punya bagian ini — karena diberi nilai bawaan kosong,
     * pemulihan berkas lama tetap berjalan tanpa error.
     */
    val runningPresets: List<RunningTextPresetEntity> = emptyList(),
    /**
     * Pengaturan tampilan navigasi & panel (Iterasi 67). Berkas lama tidak punya
     * bagian ini; nilai bawaannya null sehingga pemulihan berkas lama tetap aman.
     */
    val navigasi: NavigasiBackup? = null
)

/**
 * Backup & restore lokal seluruh data aplikasi (fitur Pengaturan & Keamanan).
 * Restore dijalankan dalam SATU transaksi basis data (atomik): bila gagal
 * di tengah proses, data lama tidak rusak setengah jalan.
 */
class BackupManager(
    private val db: androidx.room.RoomDatabase,
    private val eventRepo: EventRepository,
    private val agendaRepo: AgendaRepository,
    private val slideRepo: SlideRepository,
    private val runningTextRepo: RunningTextRepository,
    private val templateRepo: TemplateRepository,
    private val settingsRepo: SettingsRepository,
    private val eventOps: EventOps,
    private val mediaRepo: MediaRepository,
    private val gameActionRepo: GameActionRepository,
    private val navPrefs: NavPrefsStore? = null
) {

    /** Mengumpulkan seluruh data aplikasi menjadi satu objek cadangan. */
    suspend fun exportAll(): FullBackup {
        val eventList = mutableListOf<EventEntity>()
        val agendaList = mutableListOf<AgendaItemEntity>()
        val slideList = mutableListOf<SlideEntity>()
        val configList = mutableListOf<RunningTextConfigEntity>()
        val messageList = mutableListOf<RunningTextMessageEntity>()
        val actionList = mutableListOf<GameActionEntity>()
        val presetList = mutableListOf<RunningTextPresetEntity>()

        eventRepo.getAllSnapshot().forEach { event ->
            eventList += event
            agendaList += agendaRepo.getByEvent(event.id)
            slideList += slideRepo.getByEvent(event.id)
            configList += runningTextRepo.getConfigOrDefault(event.id)
            messageList += runningTextRepo.getMessages(event.id)
            presetList += runningTextRepo.getPresets(event.id)
            actionList += gameActionRepo.snapshot(event.id)
        }

        val customs = templateRepo.observeAllSnapshot().filter { !it.builtIn }

        return FullBackup(
            events = eventList,
            agenda = agendaList,
            slides = slideList,
            runningConfigs = configList,
            runningMessages = messageList,
            customTemplates = customs,
            settings = settingsRepo.getSnapshot(),
            media = mediaRepo.observeAllSnapshot(),
            gameActions = actionList,
            runningPresets = presetList,
            navigasi = navPrefs?.snapshot()
        )
    }

    /**
     * Memulihkan cadangan dengan MENGGANTI seluruh data saat ini
     * (id dipertahankan agar relasi acara–agenda–slide tetap utuh),
     * dalam satu transaksi atomik.
     * Mengembalikan jumlah acara yang dipulihkan.
     */
    suspend fun importAll(backup: FullBackup): Int = db.withTransaction {
        eventOps.wipeAll()
        backup.events.forEach { eventRepo.save(it) }
        backup.agenda.forEach { agendaRepo.upsert(it) }
        backup.slides.forEach { slideRepo.save(it) }
        backup.runningConfigs.forEach { runningTextRepo.upsertConfig(it) }
        backup.runningMessages.forEach { runningTextRepo.upsertMessage(it) }
        gameActionRepo.restoreAll(backup.gameActions)
        backup.runningPresets.forEach { runningTextRepo.upsertPreset(it) }
        templateRepo.clearCustom()
        if (backup.customTemplates.isNotEmpty()) {
            templateRepo.upsertCustoms(backup.customTemplates)
        }
        backup.settings?.let { settingsRepo.upsert(it) }
        // Metadata media digabung (tidak mengganti) agar berkas yang sudah ada
        // di perangkat ini tidak hilang dari daftar Media Library.
        backup.media.forEach { item ->
            if (item.path !in mediaRepo.allPaths()) mediaRepo.upsert(item)
        }
        backup.events.size
    }.also { jumlah ->
        // Iterasi 75 (perbaikan bug): preferensi tampilan TIDAK ditulis di dalam
        // transaksi. Dulu bila transaksi gagal setelah baris ini, posisi navigasi
        // dan panel sudah terlanjur berubah sementara data acara batal dipulihkan —
        // pengguna melihat tata letak "berubah setengah". Sekarang ditulis hanya
        // setelah transaksi benar-benar sukses.
        backup.navigasi?.let { navPrefs?.pulihkan(it) }
        jumlah
    }
}
