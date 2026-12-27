package com.tanwir.studio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tanwir.studio.data.local.dao.AgendaDao
import com.tanwir.studio.data.local.dao.EventDao
import com.tanwir.studio.data.local.dao.GameActionDao
import com.tanwir.studio.data.local.dao.IslamicContentDao
import com.tanwir.studio.data.local.dao.MediaItemDao
import com.tanwir.studio.data.local.dao.RunningTextDao
import com.tanwir.studio.data.local.dao.SettingsDao
import com.tanwir.studio.data.local.dao.SlideDao
import com.tanwir.studio.data.local.dao.TemplateDao
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.data.local.entity.SlideEntity

/** v1 → v2: tambah kolom objek bebas pada slide (studio desain lanjutan). */
private class Migrasi1Ke2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN objectsJson TEXT NOT NULL DEFAULT '[]'")
    }
}

/** v2 → v3: transisi antar-slide + tabel metadata Media Library. */
private class Migrasi2Ke3 : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN transition TEXT NOT NULL DEFAULT 'FADE'")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS media_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "path TEXT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "sizeBytes INTEGER NOT NULL, " +
                "addedAt INTEGER NOT NULL)"
        )
    }
}

/** v3 → v4: media video/audio & font Arab pada slide, tautan agenda→slide, Brand Kit. */
private class Migrasi3Ke4 : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN mediaPath TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE slides ADD COLUMN mediaType TEXT NOT NULL DEFAULT 'NONE'")
        db.execSQL("ALTER TABLE slides ADD COLUMN mediaLoop INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE slides ADD COLUMN fontPath TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE agenda_items ADD COLUMN slideLinkIndex INTEGER NOT NULL DEFAULT -1")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN brandName TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN brandTagline TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN brandLogoPath TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN brandColor TEXT NOT NULL DEFAULT '#F2C879'")
    }
}

/** v4 → v5: label scene pada slide (scene manager multi-scene). */
private class Migrasi4Ke5 : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN sceneLabel TEXT NOT NULL DEFAULT ''")
    }
}

/** v5 → v6: pengaturan batas media adaptif (mode, cadangan, batas maksimum). */
private class Migrasi5Ke6 : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_settings ADD COLUMN mediaMode TEXT NOT NULL DEFAULT 'AUTO'")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN mediaReserveMb INTEGER NOT NULL DEFAULT 2048")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN mediaHardMaxMb INTEGER NOT NULL DEFAULT 4096")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN mediaManualMaxMb INTEGER NOT NULL DEFAULT 1024")
    }
}

/** v6 → v7: sakelar cadangan otomatis harian. */
private class Migrasi6Ke7 : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_settings ADD COLUMN autoBackupEnabled INTEGER NOT NULL DEFAULT 0")
    }
}

/** v7 → v8: kolom live studio — QR, hitung mundur, papan skor, kuis. */
private class Migrasi7Ke8 : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN qrPayload TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE slides ADD COLUMN teamA TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE slides ADD COLUMN teamB TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE slides ADD COLUMN scoreA INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE slides ADD COLUMN scoreB INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE slides ADD COLUMN quizAnswer INTEGER NOT NULL DEFAULT -1")
        db.execSQL("ALTER TABLE slides ADD COLUMN targetEpochMillis INTEGER NOT NULL DEFAULT 0")
    }
}

/**
 * v8 → v9: tema default resmi Tanwir menjadi **Soft Tactile 3D**.
 * Hanya diterapkan pada pengguna yang masih memakai tema default lama (emerald);
 * tema pilihan pengguna sendiri tidak pernah ditimpa.
 */
private class Migrasi8Ke9 : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("UPDATE app_settings SET appThemeId = 'soft-tactile' WHERE appThemeId = 'emerald'")
    }
}

/** v9 → v10: hitungan suara untuk slide voting/polling. */
private class Migrasi9Ke10 : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE slides ADD COLUMN voteCounts TEXT NOT NULL DEFAULT ''")
    }
}

/** v10 → v11: pengaturan server voting penonton (aktif/mati & port). */
private class Migrasi10Ke11 : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_settings ADD COLUMN voteServerEnabled INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN votePort INTEGER NOT NULL DEFAULT 8081")
    }
}

/** v13 → v14: identitas brand bawaan untuk instalasi lama yang masih kosong. */
private class Migrasi13Ke14 : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE app_settings SET brandName = 'Tanwir Studio' WHERE brandName = ''"
        )
        db.execSQL(
            "UPDATE app_settings SET brandTagline = 'Satu Studio, Semua Tampilan.' " +
                "WHERE brandTagline = ''"
        )
    }
}

/**
 * v14 → v15: urutan kata brand dibakukan menjadi **Tanwir Studio**.
 * Hanya mengganti nilai bawaan lama; nama brand yang sudah disesuaikan
 * pengguna sendiri tidak pernah ditimpa.
 */
private class Migrasi14Ke15 : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE app_settings SET brandName = 'Tanwir Studio' WHERE brandName = 'Studio Tanwir'"
        )
    }
}

/** v12 → v13: pengaturan relay laporan bug/kerusakan (opsional, butuh internet). */
private class Migrasi12Ke13 : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reportEnabled INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN reportEndpoint TEXT NOT NULL " +
                "DEFAULT 'https://laporan.appwnr.workers.dev/api/v1/report'"
        )
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reportAppId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reportAppKey TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reportAutoSend INTEGER NOT NULL DEFAULT 1")
    }
}

/** v11 → v12: jejak aksi permainan (undian/voting/skor) beserta pelakunya. */
private class Migrasi11Ke12 : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS game_actions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "eventId INTEGER NOT NULL, " +
                "atMillis INTEGER NOT NULL, " +
                "actor TEXT NOT NULL, " +
                "action TEXT NOT NULL, " +
                "detail TEXT NOT NULL, " +
                "slideNumber INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_game_actions_eventId ON game_actions(eventId)"
        )
    }
}

/**
 * v15 → v16: tabel **gaya teks berjalan favorit per acara** (Iterasi 62).
 * Tanpa migrasi ini, pengguna versi lama yang memperbarui aplikasi akan
 * mendapat `IllegalStateException: Room cannot verify the data integrity`
 * dan aplikasi tertutup saat dibuka — karena itu tabel + indeksnya dibuat
 * dengan SQL yang persis sama seperti skema Room.
 */
/**
 * Iterasi 79: arah gerak teks berjalan + gaya panggung.
 *
 * Ditambahkan sebagai kolom baru (bukan tabel baru) supaya pengaturan acara yang
 * sudah ada tidak perlu disalin ulang; nilai bawaan menjaga tampilan lama tetap
 * sama sampai pengguna memilih arah/gaya lain.
 */
private class Migrasi16Ke17 : Migration(16, 17) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE running_text_config ADD COLUMN direction TEXT NOT NULL " +
                "DEFAULT 'KANAN_KE_KIRI'"
        )
        db.execSQL(
            "ALTER TABLE running_text_config ADD COLUMN styleId TEXT NOT NULL " +
                "DEFAULT 'info-hijau'"
        )
        db.execSQL(
            "ALTER TABLE running_text_presets ADD COLUMN direction TEXT NOT NULL " +
                "DEFAULT 'KANAN_KE_KIRI'"
        )
        db.execSQL(
            "ALTER TABLE running_text_presets ADD COLUMN styleId TEXT NOT NULL " +
                "DEFAULT 'info-hijau'"
        )
    }
}

private class Migrasi15Ke16 : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS running_text_presets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "eventId INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "bgColor TEXT NOT NULL, " +
                "textColor TEXT NOT NULL, " +
                "opacityPercent INTEGER NOT NULL, " +
                "speedLevel INTEGER NOT NULL, " +
                "textSizeSp INTEGER NOT NULL, " +
                "position TEXT NOT NULL, " +
                "gapSeconds INTEGER NOT NULL, " +
                "createdAt INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_running_text_presets_eventId " +
                "ON running_text_presets(eventId)"
        )
    }
}

@Database(
    entities = [
        EventEntity::class,
        AgendaItemEntity::class,
        SlideEntity::class,
        RunningTextMessageEntity::class,
        RunningTextConfigEntity::class,
        EventTemplateEntity::class,
        IslamicContentEntity::class,
        SettingsEntity::class,
        MediaItemEntity::class,
        GameActionEntity::class,
        RunningTextPresetEntity::class
    ],
    version = 17,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun agendaDao(): AgendaDao
    abstract fun slideDao(): SlideDao
    abstract fun runningTextDao(): RunningTextDao
    abstract fun templateDao(): TemplateDao
    abstract fun islamicContentDao(): IslamicContentDao
    abstract fun settingsDao(): SettingsDao
    abstract fun mediaItemDao(): MediaItemDao
    abstract fun gameActionDao(): GameActionDao

    companion object {
        val MIGRATIONS = arrayOf<Migration>(
            Migrasi1Ke2(), Migrasi2Ke3(), Migrasi3Ke4(), Migrasi4Ke5(),
            Migrasi5Ke6(), Migrasi6Ke7(), Migrasi7Ke8(), Migrasi8Ke9(), Migrasi9Ke10(),
            Migrasi10Ke11(),
            Migrasi11Ke12(),
            Migrasi12Ke13(),
            Migrasi13Ke14(),
            Migrasi14Ke15(),
            Migrasi15Ke16(),
            Migrasi16Ke17()
        )
    }
}
