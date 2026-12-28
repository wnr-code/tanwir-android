package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.SlideLayout

/**
 * Contoh isi acara **Kajian Rutin** (Iterasi 94).
 *
 * Pengguna memberi contoh konkret dan meminta aplikasi menyiapkannya sebagai
 * contoh bawaan:
 *
 * ```
 * Kajian Rutin Setiap Malam Jum'at ke-4
 * Jam 19:30
 * Penceramah : KH. Apip Muplih Muhajir
 * Lokasi     : Masjid Cut Nyak Dhien
 * Alamat     : Ciamis – Cisaray – Margaluyu
 * Penyelenggara : Ikhwan Cigatas
 * Slogan     : #TongEurunNgaji
 * ```
 *
 * Dipakai template bawaan `kajian-rutin-jumat` (latar "Tong Eurun Ngaji"), jadi
 * pengguna bisa langsung menekan "Pakai template" lalu mengganti nama penceramah
 * atau lokasi tanpa mengetik dari nol. Teksnya sengaja dipisah per baris supaya
 * mudah disunting di editor slide.
 */
object ContohKajian {

    const val NAMA_ACARA = "Kajian Rutin Setiap Malam Jum'at ke-4"
    const val JUDUL_SLIDE = "KAJIAN RUTIN MALAM JUM'AT KE-4"
    const val JAM = "19:30"
    const val PENCERAMAH = "KH. Apip Muplih Muhajir"
    const val LOKASI = "Masjid Cut Nyak Dhien"
    const val ALAMAT = "Ciamis – Cisaray – Margaluyu"
    const val PENYELENGGARA = "Ikhwan Cigatas"
    const val SLOGAN = "#TongEurunNgaji"

    /** Satu blok teks siap tempel di slide (dipakai beberapa template & panduan). */
    fun rincian(): String = listOf(
        "Setiap Malam Jum'at ke-4 • $JAM",
        "Penceramah: $PENCERAMAH",
        "Lokasi: $LOKASI",
        "Alamat: $ALAMAT",
        "Penyelenggara: $PENYELENGGARA",
        SLOGAN
    ).joinToString("\n")

    /** Susunan acara contoh (bisa disunting di tab Agenda). */
    fun agenda(): List<TemplateAgendaItem> = listOf(
        TemplateAgendaItem("Pembukaan oleh Pembawa Acara", "MC", 5),
        TemplateAgendaItem("Tilawah & Shalawat", "Qori / Hadrah", 10),
        TemplateAgendaItem("Sambutan Penyelenggara", PENYELENGGARA, 5),
        TemplateAgendaItem("Kajian Rutin", PENCERAMAH, 60),
        TemplateAgendaItem("Tanya Jawab", "Moderator", 15),
        TemplateAgendaItem("Doa Penutup", "Imam Masjid", 10)
    )

    /** Slide contoh lengkap: judul, rincian, susunan, doa, penutup. */
    fun slides(): List<TemplateSlide> = listOf(
        TemplateSlide(
            layout = SlideLayout.TITLE,
            title = JUDUL_SLIDE,
            subtitle = "$PENYELENGGARA • $SLOGAN"
        ),
        TemplateSlide(
            layout = SlideLayout.TEXT,
            title = "Waktu & Tempat",
            body = "Malam Jum'at ke-4 • Pukul $JAM\n" +
                "Penceramah: $PENCERAMAH\n" +
                "Lokasi: $LOKASI\n" +
                "Alamat: $ALAMAT"
        ),
        TemplateSlide(
            layout = SlideLayout.TEXT,
            title = "Susunan Acara",
            body = agenda().joinToString("\n") { "• " + it.title + " (" + it.durationMinutes + " menit)" }
        ),
        TemplateSlide(
            layout = SlideLayout.ARABIC,
            title = "Pembuka Majelis",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            latin = "Bismillahirrahmanirrahim",
            translation = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang"
        ),
        TemplateSlide(
            layout = SlideLayout.TITLE,
            title = SLOGAN,
            subtitle = "Ikhwan Cigatas • Sampai jumpa di kajian berikutnya"
        )
    )

    /** Ringkasan satu baris untuk kartu template. */
    fun ringkas(): String = "$JAM • $PENCERAMAH • $LOKASI • $SLOGAN"
}
