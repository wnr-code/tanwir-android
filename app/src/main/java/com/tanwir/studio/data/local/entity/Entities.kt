package com.tanwir.studio.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tanwir.studio.domain.Brand
import kotlinx.serialization.Serializable

/**
 * Acara: pengajian, majelis taklim, tabligh akbar, haul, pernikahan, seminar, dll.
 */
@Serializable
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dateTimeEpochMillis: Long,
    val location: String = "",
    val organizer: String = "",
    val logoPath: String = "",
    val templateId: String = "islamic-emerald",
    val status: String = EventStatus.DRAFT,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Satu butir susunan acara (agenda).
 */
@Serializable
@Entity(tableName = "agenda_items", indices = [Index("eventId")])
data class AgendaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val title: String,
    val officer: String = "",
    val startText: String = "",
    val durationMinutes: Int = 0,
    val orderIndex: Int = 0,
    val status: String = AgendaStatus.PENDING,
    /** Slide yang otomatis tampil saat agenda ini dimulai (Scene Scheduler); -1 = tidak ditautkan. */
    val slideLinkIndex: Int = -1
)

/**
 * Satu slide presentasi milik sebuah acara.
 */
@Serializable
@Entity(tableName = "slides", indices = [Index("eventId")])
data class SlideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val orderIndex: Int = 0,
    val layout: String = SlideLayout.TEXT,
    val title: String = "",
    val subtitle: String = "",
    val arabic: String = "",
    val latin: String = "",
    val translation: String = "",
    val body: String = "",
    val source: String = "",
    val imagePath: String = "",
    val objectsJson: String = "[]",
    /** Materi video/audio pada slide (Tahap 3 — media profesional). */
    val mediaPath: String = "",
    val mediaType: String = SlideMedia.NONE,
    val mediaLoop: Boolean = false,
    /** Font Arab kustom (berkas TTF di penyimpanan internal), kosong = font sistem. */
    val fontPath: String = "",
    /** Label scene untuk pengelompokan multi-scene (Tahap 7 — scene manager). */
    val sceneLabel: String = "",
    val bgColor: String = "#0A1712",
    val textColor: String = "#F1F7F3",
    val accentColor: String = "#34B27B",
    val fontScale: Float = 1f,
    /** URL/teks yang ditampilkan sebagai QR (layout QR): YouTube, Zoom, grup WhatsApp, dsb. */
    val qrPayload: String = "",
    /** Papan skor (layout SCOREBOARD). */
    val teamA: String = "",
    val teamB: String = "",
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    /** Kuis (layout QUIZ): indeks jawaban benar, -1 = belum ditentukan. */
    val quizAnswer: Int = -1,
    /** Hitung mundur (layout COUNTDOWN): waktu target (epoch millis), 0 = belum diatur. */
    val targetEpochMillis: Long = 0L,
    /** Suara per pilihan pada layout VOTE, disimpan sebagai CSV: "3,5,0,2". */
    val voteCounts: String = "",
    val durationSeconds: Int = 10,
    val transition: String = SlideTransition.FADE,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Pesan teks berjalan.
 */
@Serializable
@Entity(tableName = "running_text_messages", indices = [Index("eventId")])
data class RunningTextMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val text: String,
    val enabled: Boolean = true,
    val scheduleStart: String = "",
    val scheduleEnd: String = ""
)

/**
 * Konfigurasi tampilan teks berjalan untuk satu acara.
 */
@Serializable
@Entity(tableName = "running_text_config")
data class RunningTextConfigEntity(
    @PrimaryKey val eventId: Long,
    val visible: Boolean = true,
    val position: String = RunningTextPosition.BOTTOM,
    val speedLevel: Int = 3,
    val textSizeSp: Int = 18,
    val textColor: String = "#FFFFFF",
    val bgColor: String = "#B30B3B2E",
    val opacityPercent: Int = 90,
    val gapSeconds: Int = 2,
    // Iterasi 79: arah gerak & gaya panggung dapat dipilih pengguna.
    val direction: String = "KANAN_KE_KIRI",
    val styleId: String = "info-hijau"
)

/**
 * Gaya teks berjalan FAVORIT milik satu acara (Iterasi 62).
 *
 * Kenapa disimpan per acara, bukan global: tiap majelis punya kebiasaan
 * sendiri — kajian rutin memakai "Kajian (biru)" 20 sp, acara haul memakai
 * "Emas–Hitam" 24 sp. Sebelumnya pengguna harus menyetel ulang tiap acara
 * baru; kini cukup sekali simpan lalu ketuk untuk memakai lagi.
 */
@Serializable
@Entity(tableName = "running_text_presets", indices = [Index("eventId")])
data class RunningTextPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val name: String,
    val bgColor: String = "#000000",
    val textColor: String = "#FFC24B",
    val opacityPercent: Int = 92,
    val speedLevel: Int = 2,
    val textSizeSp: Int = 22,
    val position: String = RunningTextPosition.BOTTOM,
    val gapSeconds: Int = 3,
    // Iterasi 79: gaya favorit menyimpan arah & gayanya sekalian.
    val direction: String = "KANAN_KE_KIRI",
    val styleId: String = "info-hijau",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Template acara (bawaan aplikasi atau buatan pengguna).
 * Isi agenda & slide disimpan sebagai JSON agar mudah dikembangkan.
 */
@Serializable
@Entity(tableName = "event_templates")
data class EventTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val builtIn: Boolean = false,
    val paletteJson: String,
    val agendaJson: String,
    val slidesJson: String
)

/**
 * Pustaka konten Islami siap pakai (ayat, hadis, doa, shalawat, Asmaul Husna).
 */
@Entity(tableName = "islamic_content")
data class IslamicContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val arabic: String = "",
    val latin: String = "",
    val translation: String = "",
    val source: String = ""
)

/**
 * Pengaturan aplikasi (baris tunggal, id = 1).
 */
@Serializable
@Entity(tableName = "app_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val appThemeId: String = "soft-tactile",
    val darkMode: String = DarkMode.SYSTEM,
    val radiusOverride: Int = 0,
    val depthOverride: Int = 0,
    val lastEventId: Long = 0,
    /** Brand Kit — identitas visual organisasi (bawaan: brand aplikasi). */
    val brandName: String = Brand.NAME,
    val brandTagline: String = Brand.TAGLINE,
    val brandLogoPath: String = "",
    val brandColor: String = "#F2C879",
    /** Batas media adaptif: OTOMATIS mengikuti kapasitas HP, atau MANUAL. */
    val mediaMode: String = MediaLimitMode.AUTO,
    /** Ruang cadangan sistem (MB) yang tidak boleh dipakai impor. */
    val mediaReserveMb: Int = 2048,
    /** Batas maksimum keamanan satu berkas (MB) pada mode OTOMATIS. */
    val mediaHardMaxMb: Int = 4096,
    /** Batas per berkas (MB) bila mode MANUAL. */
    val mediaManualMaxMb: Int = 1024,
    /** Cadangan otomatis harian ke penyimpanan internal (maks 3 berkas). */
    val autoBackupEnabled: Boolean = false,
    /** Halaman voting penonton (Wi-Fi lokal) aktif saat presentasi dibuka. */
    val voteServerEnabled: Boolean = true,
    /** Port halaman voting penonton; ubah bila bentrok dengan aplikasi lain. */
    val votePort: Int = 8081,
    /** Kirim laporan bug/kerusakan ke relay (opsional, butuh internet). */
    val reportEnabled: Boolean = true,
    /** Alamat relay laporan bug. */
    val reportEndpoint: String = "https://laporan.appwnr.workers.dev/api/v1/report",
    /** Kredensial aplikasi pada relay (x-app-id / x-app-key). */
    val reportAppId: String = "",
    val reportAppKey: String = "",
    /** Kirim otomatis laporan kerusakan saat aplikasi dibuka lagi. */
    val reportAutoSend: Boolean = true
)

object EventStatus {
    const val DRAFT = "DRAFT"
    const val SIAP = "SIAP"
    const val SELESAI = "SELESAI"
}

object AgendaStatus {
    const val PENDING = "PENDING"
    const val ACTIVE = "ACTIVE"
    const val DONE = "DONE"
    const val SKIPPED = "SKIPPED"
}

object SlideLayout {
    const val TITLE = "TITLE"
    const val TEXT = "TEXT"
    const val ARABIC = "ARABIC"
    const val QUOTE = "QUOTE"
    const val IMAGE = "IMAGE"
    const val OBJECT = "OBJECT"
    /** Lower third ala siaran berita: topik & pembicara di bawah layar. */
    const val BROADCAST = "BROADCAST"
    /** Tampilan QR besar: tautan siaran, grup, atau formulir peserta. */
    const val QR = "QR"
    /** Hitung mundur besar menuju acara/sesi/pertandingan. */
    const val COUNTDOWN = "COUNTDOWN"
    /** Papan skor dua tim untuk game show. */
    const val SCOREBOARD = "SCOREBOARD"
    /** Slide kuis dengan pertanyaan & 4 pilihan jawaban. */
    const val QUIZ = "QUIZ"
    /** Undian roda keberuntungan (lucky wheel) untuk pembagian hadiah. */
    const val WHEEL = "WHEEL"
    /** Voting/polling penonton dengan bilah hasil. */
    const val VOTE = "VOTE"
}

/** Transisi antar-slide pada layar presentasi. */
object SlideTransition {
    const val FADE = "FADE"
    const val SLIDE = "SLIDE"
    const val WIPE = "WIPE"
    const val NONE = "NONE"
}

/** Mode batas media adaptif. */
object MediaLimitMode {
    const val AUTO = "AUTO"
    const val MANUAL = "MANUAL"
}

/** Kategori media di Media Library. */
object MediaCategory {
    const val FOTO = "FOTO"
    const val LOGO = "LOGO"
    const val BACKGROUND = "BACKGROUND"
    const val ORNAMEN = "ORNAMEN"
    const val VIDEO = "VIDEO"
    const val AUDIO = "AUDIO"
}

/** Jenis media pada slide. */
object SlideMedia {
    const val NONE = "NONE"
    const val VIDEO = "VIDEO"
    const val AUDIO = "AUDIO"

    /**
     * Materi berupa **tautan siaran** (Iterasi 82): HLS/DASH/MP4 langsung dari
     * jaringan. Disimpan di kolom `mediaPath` yang sama, jadi tidak perlu
     * migrasi basis data dan data lama tetap terbaca.
     */
    const val STREAM = "STREAM"
}

/**
 * Metadata berkas media di Media Library.
 * Berkas fisik tetap tersimpan di penyimpanan internal (lihat MediaStorage).
 */
@Serializable
@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val path: String,
    val name: String,
    val category: String = MediaCategory.FOTO,
    val sizeBytes: Long = 0,
    val addedAt: Long = System.currentTimeMillis()
)

object RunningTextPosition {
    const val TOP = "TOP"
    const val BOTTOM = "BOTTOM"
}

object DarkMode {
    const val SYSTEM = "SYSTEM"
    const val LIGHT = "LIGHT"
    const val DARK = "DARK"
}

/**
 * Jejak aksi permainan (undian, voting, papan skor) agar panitia bisa menelusuri
 * siapa melakukan apa dan kapan — dipakai untuk rekap CSV.
 */
@Serializable
@Entity(tableName = "game_actions", indices = [Index("eventId")])
data class GameActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val atMillis: Long = System.currentTimeMillis(),
    /** "Layar presentasi", "Halaman penonton", atau nama operator remote. */
    val actor: String = "",
    val action: String = "",
    val detail: String = "",
    val slideNumber: Int = 0
)
