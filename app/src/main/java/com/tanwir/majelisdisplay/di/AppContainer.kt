package com.tanwir.majelisdisplay.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.room.Room
import com.tanwir.majelisdisplay.data.local.AppDatabase
import com.tanwir.majelisdisplay.data.repository.AgendaRepository
import com.tanwir.majelisdisplay.data.repository.BackupManager
import com.tanwir.majelisdisplay.data.repository.ContentRepository
import com.tanwir.majelisdisplay.data.repository.EventOps
import com.tanwir.majelisdisplay.data.repository.EventRepository
import com.tanwir.majelisdisplay.data.repository.GameActionRepository
import com.tanwir.majelisdisplay.data.repository.MediaRepository
import com.tanwir.majelisdisplay.data.repository.RunningTextRepository
import com.tanwir.majelisdisplay.data.repository.SettingsRepository
import com.tanwir.majelisdisplay.data.repository.SlideRepository
import com.tanwir.majelisdisplay.data.repository.TemplateRepository
import kotlinx.serialization.json.Json

/**
 * Wadah dependensi sederhana (tanpa library DI eksternal).
 */
class AppContainer(context: Context) {

    val appContext: Context = context.applicationContext

    val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val db: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "majelis_display.db"
    )
        .addMigrations(*AppDatabase.MIGRATIONS)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    val eventRepo = EventRepository(db.eventDao())
    val agendaRepo = AgendaRepository(db.agendaDao())
    val slideRepo = SlideRepository(db.slideDao())
    val runningTextRepo = RunningTextRepository(db.runningTextDao())
    val templateRepo = TemplateRepository(db.templateDao(), json)
    val contentRepo = ContentRepository(db.islamicContentDao())
    val mediaRepo = MediaRepository(db.mediaItemDao())
    val settingsRepo = SettingsRepository(db.settingsDao())
    val gameActionRepo = GameActionRepository(db.gameActionDao())
    val eventOps = EventOps(eventRepo, agendaRepo, slideRepo, runningTextRepo, gameActionRepo)
    val backupManager = BackupManager(
        db, eventRepo, agendaRepo, slideRepo, runningTextRepo,
        templateRepo, settingsRepo, eventOps,
        mediaRepo, gameActionRepo
    )

    suspend fun seedAll() {
        templateRepo.seedIfEmpty()
        contentRepo.seedIfEmpty()
        settingsRepo.ensureDefaults()
    }

    /**
     * Impor media di luar thread UI. Berkas video bisa puluhan/ratusan MB, jadi
     * penyalinan **tidak boleh** berjalan di thread utama (dulu layar membeku
     * saat mengimpor video besar dari editor slide).
     */
    suspend fun mediaImport(
        uri: android.net.Uri,
        kinds: Set<String>? = null
    ): com.tanwir.majelisdisplay.util.MediaImport =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            mediaImportSync(uri, kinds)
        }

    /**
     * Impor media dengan batas adaptif dari pengaturan saat ini
     * (mengikuti mode OTOMATIS/MANUAL + cadangan sistem).
     */
    fun mediaImportSync(uri: android.net.Uri, kinds: Set<String>? = null): com.tanwir.majelisdisplay.util.MediaImport {
        val settings = kotlinx.coroutines.runBlocking { settingsRepo.getSnapshot() }
        val policy = com.tanwir.majelisdisplay.util.StoragePolicy.fromSettings(
            settings?.mediaMode ?: com.tanwir.majelisdisplay.util.StoragePolicy.MODE_AUTO,
            settings?.mediaReserveMb ?: com.tanwir.majelisdisplay.util.StoragePolicy.DEFAULT_RESERVE_MB,
            settings?.mediaHardMaxMb ?: com.tanwir.majelisdisplay.util.StoragePolicy.DEFAULT_HARD_MAX_MB,
            settings?.mediaManualMaxMb ?: com.tanwir.majelisdisplay.util.StoragePolicy.DEFAULT_MANUAL_MAX_MB
        )
        return com.tanwir.majelisdisplay.util.MediaStorage.importUriChecked(
            appContext,
            uri,
            kinds,
            com.tanwir.majelisdisplay.util.StoragePolicy.perFileLimitBytes(appContext, policy),
            com.tanwir.majelisdisplay.util.StoragePolicy.usableBytes(appContext, policy)
        )
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer belum disediakan")
}
