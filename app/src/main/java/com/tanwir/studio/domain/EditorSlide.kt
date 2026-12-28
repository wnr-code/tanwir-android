package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.SlideMedia
import com.tanwir.studio.data.local.entity.SlideTransition
import java.util.Locale

/**
 * Kategori (tab) **Editor Slide** — Iterasi 91.
 *
 * Permintaan pengguna: "bagian editor slide dirapikan, jangan dicampur-adukkan…
 * perkategori sesuai data slide… aku ingin rapi dan terstruktur."
 *
 * Sebelumnya semua isian bertumpuk dalam satu gulungan panjang: pilihan tata
 * letak, warna, ukuran huruf, media, tautan siaran, scene, dan isian live
 * bercampur. Pengguna harus menggulir jauh dan sulit menebak mana yang termasuk
 * "isi slide" dan mana yang "tampilan".
 *
 * Pembagiannya mengikuti **jenis data**, bukan urutan teknis:
 *  - [ISI]      → teks/angka yang tampil di layar untuk tata letak ini;
 *  - [TAMPILAN] → keputusan desain: tata letak, warna, huruf, animasi;
 *  - [MEDIA]    → berkas & tautan (gambar, video/audio, siaran);
 *  - [TAYANG]   → perilaku saat live: kelengkapan, durasi, scene, ringkasan.
 *
 * Semua di berkas ini murni Kotlin supaya bisa diuji di JVM.
 */
object KategoriEditor {
    const val ISI = "ISI"
    const val TAMPILAN = "TAMPILAN"
    const val MEDIA = "MEDIA"
    const val TAYANG = "TAYANG"

    /** Urutan tab di layar: dari isi → desain → berkas → perilaku saat live. */
    val urutan = listOf(ISI, TAMPILAN, MEDIA, TAYANG)

    fun sah(nilai: String): Boolean = nilai.uppercase() in urutan

    fun label(nilai: String): String = when (nilai.uppercase()) {
        ISI -> "Isi"
        TAMPILAN -> "Tampilan"
        MEDIA -> "Media"
        TAYANG -> "Tayang"
        else -> "Isi"
    }

    /** Satu baris alasan "kenapa isian ini di sini" — bukan istilah teknis. */
    fun penjelasan(nilai: String): String = when (nilai.uppercase()) {
        ISI -> "Tulisan yang akan dibaca penonton di layar."
        TAMPILAN -> "Warna, huruf, tata letak, dan animasi slide ini."
        MEDIA -> "Gambar, video/audio, atau tautan siaran milik slide ini."
        TAYANG -> "Perilaku saat live: kelengkapan, durasi, dan nama scene."
        else -> ""
    }

    /** Kategori awal yang paling masuk akal untuk satu tata letak. */
    fun awal(layout: String): String = ISI
}

/**
 * Daftar tata letak slide dikelompokkan agar tidak jadi deretan tombol panjang.
 *
 * Sebelumnya editor hanya menampilkan 6 dari 13 tata letak (Judul, Teks, Arab,
 * Kutipan, Gambar, Roda, Voting) — slide QR/hitung mundur/papan skor/kuis/lower
 * third tidak bisa dipilih kembali dari editor. Sekarang **semua** tata letak
 * ada, dikelompokkan menjadi tiga kelompok yang jelas.
 */
object TataLetakSlide {

    data class Kelompok(
        val nama: String,
        /** Kenapa kelompok ini ada & kapan dipakai (bahasa manusia). */
        val alasan: String,
        val isi: List<String>
    )

    val kelompok: List<Kelompok> = listOf(
        Kelompok(
            "Teks & kutipan",
            "Materi bacaan di layar: judul acara, isi teks, ayat Arab, dan kutipan.",
            listOf(SlideLayout.TITLE, SlideLayout.TEXT, SlideLayout.ARABIC, SlideLayout.QUOTE)
        ),
        Kelompok(
            "Gambar & siaran",
            "Foto, poster, objek bebas, dan lower third ala berita TV.",
            listOf(SlideLayout.IMAGE, SlideLayout.OBJECT, SlideLayout.BROADCAST)
        ),
        Kelompok(
            "Interaktif saat live",
            "Dijalankan operator dari layar atau remote — bukan sekadar dibaca.",
            listOf(
                SlideLayout.QR, SlideLayout.COUNTDOWN, SlideLayout.SCOREBOARD,
                SlideLayout.QUIZ, SlideLayout.WHEEL, SlideLayout.VOTE
            )
        )
    )

    /** Semua tata letak yang dikenali aplikasi, urut sesuai kelompok. */
    val semua: List<String> = kelompok.flatMap { it.isi }

    fun label(layout: String): String = when (layout.uppercase()) {
        SlideLayout.TITLE -> "Judul"
        SlideLayout.TEXT -> "Teks"
        SlideLayout.ARABIC -> "Arab + Latin"
        SlideLayout.QUOTE -> "Kutipan"
        SlideLayout.IMAGE -> "Gambar"
        SlideLayout.OBJECT -> "Objek bebas"
        SlideLayout.BROADCAST -> "Siaran (lower third)"
        SlideLayout.QR -> "QR siaran"
        SlideLayout.COUNTDOWN -> "Hitung mundur"
        SlideLayout.SCOREBOARD -> "Papan skor"
        SlideLayout.QUIZ -> "Kuis"
        SlideLayout.WHEEL -> "Roda undian"
        SlideLayout.VOTE -> "Voting"
        else -> "Teks"
    }

    /** Satu baris: apa yang tampil di layar untuk tata letak ini. */
    fun penjelasan(layout: String): String = when (layout.uppercase()) {
        SlideLayout.TITLE -> "Judul besar + sub judul penyelenggara."
        SlideLayout.TEXT -> "Judul kecil + isi teks panjang."
        SlideLayout.ARABIC -> "Teks Arab, transliterasi Latin, terjemahan, dan sumber."
        SlideLayout.QUOTE -> "Kutipan besar dengan sumber di bawahnya."
        SlideLayout.IMAGE -> "Gambar penuh dengan keterangan."
        SlideLayout.OBJECT -> "Teks & gambar bebas: geser, putar, atur lapisan."
        SlideLayout.BROADCAST -> "Topik & pembicara di sepertiga bawah layar."
        SlideLayout.QR -> "QR besar menuju tautan siaran/grup/formulir."
        SlideLayout.COUNTDOWN -> "Hitung mundur besar menuju acara atau babak."
        SlideLayout.SCOREBOARD -> "Papan skor dua tim untuk game show."
        SlideLayout.QUIZ -> "Pertanyaan + empat pilihan jawaban."
        SlideLayout.WHEEL -> "Roda undian peserta/hadiah."
        SlideLayout.VOTE -> "Voting penonton dengan bilah hasil."
        else -> ""
    }

    fun kelompokDari(layout: String): String =
        kelompok.firstOrNull { layout.uppercase() in it.isi }?.nama ?: "Lainnya"

    /** Tata letak yang memakai gambar utama (isian `imagePath`). */
    fun memakaiGambar(layout: String): Boolean = layout.uppercase() == SlideLayout.IMAGE

    /** Tata letak yang dijalankan operator saat live (punya isian khusus). */
    fun interaktif(layout: String): Boolean = layout.uppercase() in setOf(
        SlideLayout.QR, SlideLayout.COUNTDOWN, SlideLayout.SCOREBOARD,
        SlideLayout.QUIZ, SlideLayout.WHEEL, SlideLayout.VOTE
    )

    /**
     * True bila tata letak ini punya isian teks di tab "Isi".
     * Objek bebas diatur di editor objek tersendiri, jadi tidak punya isian di sini.
     */
    fun punyaIsianTeks(layout: String): Boolean = layout.uppercase() != SlideLayout.OBJECT
}

/**
 * Ringkasan & pemeriksaan kelengkapan satu slide.
 *
 * Tujuannya: sebelum masuk live, operator bisa melihat satu tabel kecil
 * "apa yang akan tampil" plus daftar hal yang belum diisi — supaya tidak ada
 * slide gambar tanpa gambar atau hitung mundur tanpa target yang baru ketahuan
 * saat acara berjalan.
 */
object RingkasanSlide {

    data class Baris(
        val label: String,
        val nilai: String,
        /** False = masih perlu dilengkapi (ditandai di layar). */
        val lengkap: Boolean = true
    )

    fun labelTransisi(transisi: String): String = when (transisi.uppercase()) {
        SlideTransition.FADE -> "Lebur"
        SlideTransition.SLIDE -> "Geser"
        SlideTransition.WIPE -> "Zoom"
        SlideTransition.NONE -> "Tanpa animasi"
        else -> "Lebur"
    }

    fun labelMedia(jenis: String): String = when (jenis.uppercase()) {
        SlideMedia.VIDEO -> "Video"
        SlideMedia.AUDIO -> "Audio"
        SlideMedia.STREAM -> "Siaran dari tautan"
        else -> "Tidak ada"
    }

    /** Baris-baris ringkasan untuk tab "Tayang". */
    fun baris(slide: SlideEntity): List<Baris> {
        val judul = slide.title.ifBlank { slide.body }
        val namaMedia = slide.mediaPath.substringAfterLast('/')
        return listOf(
            Baris(
                "Tata letak",
                TataLetakSlide.label(slide.layout) + " · " + TataLetakSlide.kelompokDari(slide.layout)
            ),
            Baris(
                "Isi utama",
                judul.trim().ifBlank { "belum ada teks" }.take(60)
            ),
            Baris(
                "Gambar",
                if (slide.imagePath.isBlank()) "belum ada" else slide.imagePath.substringAfterLast('/'),
                slide.imagePath.isNotBlank() || !TataLetakSlide.memakaiGambar(slide.layout)
            ),
            Baris(
                "Materi",
                if (slide.mediaPath.isBlank()) "tidak ada"
                else labelMedia(slide.mediaType).lowercase(Locale.US) + " · " + namaMedia,
                slide.mediaPath.isNotBlank() || !TataLetakSlide.interaktif(slide.layout)
            ),
            Baris("Animasi masuk", labelTransisi(slide.transition)),
            Baris("Durasi tayang", slide.durationSeconds.toString() + " detik"),
            Baris(
                "Ukuran huruf",
                String.format(Locale.US, "%.1f×", slide.fontScale)
            ),
            Baris("Scene", slide.sceneLabel.ifBlank { "belum diberi nama" })
        )
    }

    /**
     * Hal yang sebaiknya dilengkapi sebelum live — kalimat perintah yang jelas,
     * menyebut tab tempat memperbaikinya.
     */
    fun belumLengkap(slide: SlideEntity): List<String> {
        val daftar = mutableListOf<String>()
        when (slide.layout.uppercase()) {
            SlideLayout.TITLE -> if (slide.title.isBlank()) {
                daftar += "Judul utama masih kosong — isi di tab Isi."
            }
            SlideLayout.TEXT -> if (slide.body.isBlank()) {
                daftar += "Isi teks masih kosong — isi di tab Isi."
            }
            SlideLayout.ARABIC -> {
                if (slide.arabic.isBlank()) daftar += "Teks Arab masih kosong — isi di tab Isi."
                if (slide.translation.isBlank()) {
                    daftar += "Terjemahan belum diisi — penonton mungkin tidak paham."
                }
            }
            SlideLayout.QUOTE -> if (slide.body.isBlank()) {
                daftar += "Kutipan masih kosong — isi di tab Isi."
            }
            SlideLayout.IMAGE -> if (slide.imagePath.isBlank()) {
                daftar += "Slide gambar belum punya gambar — pilih di tab Media."
            }
            SlideLayout.BROADCAST -> {
                if (slide.title.isBlank()) daftar += "Topik siaran belum diisi — tab Isi."
                if (slide.subtitle.isBlank()) daftar += "Nama pembicara belum diisi — tab Isi."
            }
            SlideLayout.QR -> if (slide.qrPayload.isBlank()) {
                daftar += "Tautan QR masih kosong — isi di tab Isi."
            }
            SlideLayout.COUNTDOWN -> if (slide.targetEpochMillis <= 0L) {
                daftar += "Hitung mundur belum punya target waktu — tab Isi."
            }
            SlideLayout.SCOREBOARD -> if (slide.teamA.isBlank() || slide.teamB.isBlank()) {
                daftar += "Nama kedua tim belum lengkap — tab Isi (layar memakai Tim A/Tim B)."
            }
            SlideLayout.QUIZ -> {
                if (slide.body.isBlank()) daftar += "Pilihan jawaban belum diisi — tab Isi."
                else if (slide.quizAnswer < 0) {
                    daftar += "Jawaban benar belum ditentukan — tab Isi."
                }
            }
            SlideLayout.WHEEL -> if (slide.body.isBlank()) {
                daftar += "Daftar peserta undian masih kosong — tab Isi."
            }
            SlideLayout.VOTE -> if (slide.body.isBlank()) {
                daftar += "Pilihan voting masih kosong — tab Isi."
            }
        }
        if (slide.mediaType == SlideMedia.STREAM && slide.mediaPath.isBlank()) {
            daftar += "Jenis materi 'siaran dari tautan' tetapi tautannya kosong — tab Media."
        }
        return daftar
    }

    fun lengkap(slide: SlideEntity): Boolean = belumLengkap(slide).isEmpty()
}
