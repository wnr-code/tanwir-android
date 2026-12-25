package com.tanwir.majelisdisplay.data.seed

import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.domain.PaletteSpec
import com.tanwir.majelisdisplay.domain.TemplateAgendaItem
import com.tanwir.majelisdisplay.domain.TemplateSlide
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Template acara bawaan: gaya tampilan, momen keislaman, hingga siaran live.
 */
object BuiltinTemplates {

    val defaultPalette = PaletteSpec(
        bg1 = "#0A1712", bg2 = "#123C2C", accent = "#34B27B",
        onBg = "#F1F7F3", onAccent = "#05231A", muted = "#A3C0B2",
        radius = 20, depth = 6, font = "sans"
    )

    private val json: Json = Json

    // Palet warna tiap template.
    private val pIslamicEmerald = defaultPalette
    private val pLuxuryGold = PaletteSpec("#101014", "#1C1C24", "#D4AF37", "#F5F1E6", "#201A02", "#B9B39F", 8, 6, "serif")
    private val pModernMinimal = PaletteSpec("#FAFAFA", "#EFEFEF", "#1A1A1A", "#111111", "#FFFFFF", "#6B6B6B", 12, 1, "sans")
    private val pClassicIslamic = PaletteSpec("#06302E", "#0A4A44", "#C9A227", "#F3EFE0", "#241C02", "#9CBFB8", 14, 4, "serif")
    private val pModernNeon = PaletteSpec("#0A0A12", "#14102A", "#F72585", "#F4F4F8", "#20040C", "#8E8EA8", 16, 3, "mono")
    private val pElegantEvent = PaletteSpec("#2A1216", "#3E1D24", "#D8A48F", "#F8EFEA", "#2A120C", "#C0A196", 18, 4, "serif")
    private val pRamadan = PaletteSpec("#141034", "#2A1E5C", "#F2B234", "#F6F1DE", "#221A02", "#A9A3C6", 20, 5, "sans")
    private val pIsraMikraj = PaletteSpec("#050B1E", "#0E1B3E", "#9EC3E8", "#EEF3FA", "#0A1B31", "#8FA3C0", 16, 4, "serif")
    private val pMaulid = PaletteSpec("#04240F", "#0B3D1C", "#E3C24B", "#F2F7EA", "#1E1802", "#9CC0A3", 18, 5, "serif")
    private val pPesantren = PaletteSpec("#2B1D12", "#46301C", "#D8B36A", "#F7F0E2", "#221A08", "#C2A98B", 14, 4, "sans")
    private val pWedding = PaletteSpec("#FBF6F1", "#F3E4DC", "#B76E79", "#3A2A28", "#FFF7F4", "#8C6F6A", 24, 3, "serif")
    private val pSeminar = PaletteSpec("#0B2545", "#134074", "#38B6FF", "#EAF4FF", "#06172B", "#9DBBD8", 12, 3, "sans")
    private val pHaul = PaletteSpec("#0B1F16", "#14342A", "#C8A951", "#F2F6EF", "#1C1402", "#9AB3A6", 16, 5, "serif")
    private val pTabligh = PaletteSpec("#0B1B33", "#123156", "#F2B33D", "#EFF5FF", "#201802", "#9DB4D2", 14, 4, "sans")
    private val pWalimah = PaletteSpec("#FBF3F4", "#F5E3E7", "#A85768", "#3A2429", "#FFF8F9", "#8C6A72", 24, 3, "serif")
    private val pAqiqah = PaletteSpec("#EEF7F1", "#DCEFE3", "#2E8B57", "#12291C", "#F4FFF8", "#4E7A62", 20, 3, "sans")
    private val pKhataman = PaletteSpec("#08131F", "#0F2438", "#6FB3E0", "#ECF5FC", "#04121F", "#8FA9BF", 18, 4, "serif")
    private val pHaflah = PaletteSpec("#1B1030", "#2C1A50", "#E4B33E", "#F6F1FF", "#241A02", "#A99CC4", 18, 5, "serif")
    private val pMilad = PaletteSpec("#0E1A12", "#1B3A28", "#E88C4A", "#F4F7F0", "#2A1402", "#A3B8A9", 20, 4, "sans")
    private val pTahlil = PaletteSpec("#0A0F14", "#16212B", "#8FB8A8", "#EDF2F0", "#08120F", "#93A6A0", 14, 3, "serif")

    // Susunan agenda umum kegiatan keislaman.
    private val agendaPengajian = listOf(
        TemplateAgendaItem("Pembukaan oleh Pembawa Acara", "MC", 10),
        TemplateAgendaItem("Pembacaan Ayat Suci Al-Qur'an", "Qori", 10),
        TemplateAgendaItem("Sambutan Penyelenggara", "Panitia", 10),
        TemplateAgendaItem("Tausiyah / Ceramah", "Pemateri", 45),
        TemplateAgendaItem("Sesi Tanya Jawab", "Moderator", 15),
        TemplateAgendaItem("Doa Penutup", "Imam", 5)
    )
    private val agendaSeminar = listOf(
        TemplateAgendaItem("Registrasi Peserta", "Panitia", 30),
        TemplateAgendaItem("Pembukaan & Sambutan", "MC", 15),
        TemplateAgendaItem("Materi Sesi 1", "Pemateri", 60),
        TemplateAgendaItem("Diskusi & Tanya Jawab", "Moderator", 30),
        TemplateAgendaItem("Materi Sesi 2", "Pemateri", 60),
        TemplateAgendaItem("Penutup & Dokumentasi", "MC", 15)
    )
    private val agendaWedding = listOf(
        TemplateAgendaItem("Kedatangan Tamu", "Penerima Tamu", 30),
        TemplateAgendaItem("Prosesi Pengantin", "MC", 20),
        TemplateAgendaItem("Sambutan Keluarga", "Keluarga", 15),
        TemplateAgendaItem("Ramah Tamah & Foto Bersama", "Semua", 45)
    )
    private val agendaHaul = listOf(
        TemplateAgendaItem("Pembukaan", "MC", 10),
        TemplateAgendaItem("Pembacaan Ayat Suci & Shalawat Bersama", "Qori", 15),
        TemplateAgendaItem("Sambutan Pengurus", "Pengurus", 15),
        TemplateAgendaItem("Tausiyah Peringatan Haul", "Pemateri", 40),
        TemplateAgendaItem("Doa Bersama", "Imam", 20)
    )
    private val agendaTabligh = listOf(
        TemplateAgendaItem("Pembukaan oleh MC", "MC", 10),
        TemplateAgendaItem("Tilawah & Shalawat", "Grup Hadrah", 10),
        TemplateAgendaItem("Sambutan Panitia", "Ketua Panitia", 10),
        TemplateAgendaItem("Tabligh Akbar", "Pemateri Utama", 90),
        TemplateAgendaItem("Doa Bersama", "Ulama", 10),
        TemplateAgendaItem("Penutup & Ramah Tamah", "MC", 10)
    )
    private val agendaWalimah = listOf(
        TemplateAgendaItem("Penyambutan Tamu", "Penerima Tamu", 40),
        TemplateAgendaItem("Prosesi Akad / Resepsi", "MC", 25),
        TemplateAgendaItem("Sambutan Keluarga", "Perwakilan Keluarga", 10),
        TemplateAgendaItem("Doa & Ucapan Selamat", "Ulama", 10),
        TemplateAgendaItem("Ramah Tamah & Foto", "Semua", 45)
    )
    private val agendaAqiqah = listOf(
        TemplateAgendaItem("Pembukaan", "MC", 5),
        TemplateAgendaItem("Pembacaan Kalam Ilahi", "Qori", 10),
        TemplateAgendaItem("Sambutan Tuan Rumah", "Keluarga", 10),
        TemplateAgendaItem("Tausiyah Singkat", "Ustadz", 20),
        TemplateAgendaItem("Doa Aqiqah & Syukuran", "Imam", 10),
        TemplateAgendaItem("Ramah Tamah", "Semua", 30)
    )
    private val agendaKhataman = listOf(
        TemplateAgendaItem("Pembukaan", "MC", 5),
        TemplateAgendaItem("Pembacaan Al-Qur'an Bergilir", "Santri", 120),
        TemplateAgendaItem("Doa Khatam", "Kiai / Imam", 15),
        TemplateAgendaItem("Sambutan", "Pengasuh", 10),
        TemplateAgendaItem("Penutup & Foto Bersama", "MC", 15)
    )
    private val agendaHaflah = listOf(
        TemplateAgendaItem("Pembukaan & Pembacaan Shalawat", "MC", 15),
        TemplateAgendaItem("Prosesi Wisuda Santri", "Panitia", 30),
        TemplateAgendaItem("Pembacaan Ijazah", "Pengasuh", 20),
        TemplateAgendaItem("Tausiyah", "Kiai", 30),
        TemplateAgendaItem("Doa Penutup", "Imam", 10),
        TemplateAgendaItem("Foto Bersama", "Semua", 20)
    )
    private val agendaMilad = listOf(
        TemplateAgendaItem("Registrasi & Ramah Tamah", "Panitia", 20),
        TemplateAgendaItem("Pembukaan", "MC", 10),
        TemplateAgendaItem("Pembacaan Sejarah Majelis", "Sekretaris", 15),
        TemplateAgendaItem("Tausiyah Milad", "Pemateri", 45),
        TemplateAgendaItem("Doa & Potong Tumpeng", "Ulama", 15),
        TemplateAgendaItem("Penutup", "MC", 5)
    )
    private val agendaTahlil = listOf(
        TemplateAgendaItem("Pembukaan", "MC", 5),
        TemplateAgendaItem("Tahlil & Dzikir Bersama", "Jamaah", 35),
        TemplateAgendaItem("Doa", "Imam", 10),
        TemplateAgendaItem("Ramah Tamah", "Semua", 20)
    )


    /**
     * Slide bawaan generik: judul, bismillah, susunan acara, pengumuman, doa penutup, terima kasih.
     */
    private fun defaultSlides(subtitlePlaceholder: String): List<TemplateSlide> = listOf(
        TemplateSlide(
            layout = "TITLE",
            title = "Judul Acara",
            subtitle = subtitlePlaceholder
        ),
        TemplateSlide(
            layout = "ARABIC",
            title = "Pembukaan",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            latin = "Bismillahirrahmanirrahim",
            translation = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang"
        ),
        TemplateSlide(
            layout = "TEXT",
            title = "Susunan Acara",
            body = "• Pembukaan\n• Pembacaan Al-Qur'an\n• Tausiyah\n• Doa Penutup"
        ),
        TemplateSlide(
            layout = "TEXT",
            title = "Pengumuman",
            body = "Mohon menonaktifkan suara telepon selama acara berlangsung."
        ),
        TemplateSlide(
            layout = "ARABIC",
            title = "Doa Penutup",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا أَنْتَ أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            latin = "Subhanakallahumma wa bihamdika, asyhadu alla ilaha illa anta, astaghfiruka wa atubu ilaik",
            translation = "Maha Suci Engkau ya Allah, dengan memuji-Mu aku bersaksi bahwa tiada tuhan selain Engkau; aku memohon ampun dan bertaubat kepada-Mu."
        ),
        TemplateSlide(
            layout = "TITLE",
            title = "Terima Kasih",
            subtitle = "Wassalamu'alaikum warahmatullahi wabarakatuh"
        )
    )


    /** Slide khusus siaran live (lower third ala berita TV). */
    private fun broadcastSlides(): List<TemplateSlide> = listOf(
        TemplateSlide(
            layout = "TITLE",
            title = "Judul Acara",
            subtitle = "Nama Masjid / Panitia"
        ),
        TemplateSlide(
            layout = "BROADCAST",
            title = "Nama Topik Kajian",
            subtitle = "LIVE \u2022 Kajian Langsung",
            body = "Pemateri: Ust. Fulan Fulana"
        ),
        TemplateSlide(
            layout = "BROADCAST",
            title = "Sesi Tanya Jawab",
            subtitle = "LIVE \u2022 Kajian Langsung",
            body = "Sampaikan pertanyaan melalui moderator"
        ),
        TemplateSlide(
            layout = "ARABIC",
            title = "Doa Penutup",
            arabic = "\u0628\u0627\u0631\u0643\u0627\u0644\u0644\u0647\u064f \u0641\u064a\u0643\u0645\u064e \u0648\u062c\u0632\u0627\u0643\u064f\u0645\u0652 \u0627\u0644\u0644\u0651\u064e\u0647\u064f \u062e\u064a\u0631\u0627\u064b",
            latin = "Barakallahu fikum wajazakumullahu khaira"
        )
    )

    /** Rangkaian slide standar sebuah acara besar (judul, siaran, susunan, doa, penutup). */
    private fun eventSlides(
        subtitlePlaceholder: String,
        topic: String,
        speaker: String,
        session: String = "Kajian Langsung",
        closing: String = "Terima kasih atas kehadiran dan doa hadirin."
    ): List<TemplateSlide> = listOf(
        TemplateSlide(
            layout = "TITLE",
            title = "Judul Acara",
            subtitle = subtitlePlaceholder
        ),
        TemplateSlide(
            layout = "BROADCAST",
            title = topic,
            subtitle = "LIVE \u2022 " + session,
            body = "Pemateri: " + speaker
        ),
        TemplateSlide(
            layout = "TEXT",
            title = "Susunan Acara",
            body = "\u2022 Pembukaan\n\u2022 Tilawah\n\u2022 Sambutan\n\u2022 " + topic + "\n\u2022 Doa Penutup"
        ),
        TemplateSlide(
            layout = "ARABIC",
            title = "Doa Penutup",
            arabic = "\u0628\u064e\u0627\u0631\u064e\u0643\u064e \u0627\u0644\u0644\u0651\u064e\u0647\u064f \u0641\u0650\u064a\u0652\u0643\u064f\u0645\u0652",
            latin = "Barakallahu fiikum",
            translation = "Semoga Allah memberkahi kalian"
        ),
        TemplateSlide(
            layout = "TEXT",
            title = "Terima Kasih",
            body = closing
        )
    )

    private fun entity(
        id: String,
        name: String,
        category: String,
        palette: PaletteSpec,
        agenda: List<TemplateAgendaItem>,
        slides: List<TemplateSlide>
    ) = EventTemplateEntity(
        id = id,
        name = name,
        category = category,
        builtIn = true,
        paletteJson = json.encodeToString(palette),
        agendaJson = json.encodeToString(agenda),
        slidesJson = json.encodeToString(slides)
    )

    fun all(): List<EventTemplateEntity> = listOf(
        entity(
            "islamic-emerald", "Islamic Emerald Soft Tactile", "Pengajian & majelis taklim",
            pIslamicEmerald, agendaPengajian, defaultSlides("Nama Masjid / Panitia")
        ),
        entity(
            "luxury-gold", "Luxury Gold", "Acara formal & haul",
            pLuxuryGold, agendaHaul, defaultSlides("Nama Lembaga / Keluarga")
        ),
        entity(
            "modern-minimal", "Modern Minimal", "Presentasi sederhana",
            pModernMinimal, agendaSeminar, defaultSlides("Nama Tim Penyelenggara")
        ),
        entity(
            "classic-islamic", "Classic Islamic", "Acara keislaman klasik",
            pClassicIslamic, agendaPengajian, defaultSlides("Nama Majelis / Taklim")
        ),
        entity(
            "modern-neon", "Modern Neon", "Acara modern & anak muda",
            pModernNeon, agendaSeminar, defaultSlides("Nama Komunitas")
        ),
        entity(
            "elegant-event", "Elegant Event", "Acara khusus & elegan",
            pElegantEvent, agendaWedding, defaultSlides("Nama Keluarga")
        ),
        entity(
            "ramadan-kareem", "Ramadan Kareem", "Kegiatan Ramadan",
            pRamadan, agendaPengajian, defaultSlides("Masjid / Majelis Ramadan")
        ),
        entity(
            "isra-mikraj", "Isra Mikraj", "Peringatan Isra Mikraj",
            pIsraMikraj, agendaPengajian, defaultSlides("Panitia Isra Mikraj")
        ),
        entity(
            "maulid-nabi", "Maulid Nabi", "Peringatan Maulid Nabi",
            pMaulid, agendaPengajian, defaultSlides("Panitia Maulid")
        ),
        entity(
            "pesantren", "Pesantren", "Kegiatan santri & pesantren",
            pPesantren, agendaPengajian, defaultSlides("Nama Pesantren")
        ),
        entity(
            "wedding", "Wedding", "Pernikahan & resepsi",
            pWedding, agendaWedding, defaultSlides("Kedua Mempelai")
        ),
        entity(
            "seminar", "Seminar", "Seminar, pelatihan & workshop",
            pSeminar, agendaSeminar, defaultSlides("Nama Penyelenggara")
        ),
        entity(
            "live-broadcast", "Live Broadcast (Lower Third)", "Siaran live & berita majelis",
            pSeminar, agendaPengajian, broadcastSlides()
        ),
        entity(
            "haul-akbar", "Haul Akbar", "Haul & ziarah para ulama",
            pHaul, agendaHaul, eventSlides("Panitia Haul", "Haul Akbar", "Ulama / Kiai")
        ),
        entity(
            "tabligh-akbar", "Tabligh Akbar", "Tabligh akbar & kajian umum",
            pTabligh, agendaTabligh, eventSlides("Panitia Tabligh", "Tabligh Akbar", "Pemateri Utama")
        ),
        entity(
            "walimah", "Walimah & Resepsi", "Walimah, resepsi & syukuran nikah",
            pWalimah, agendaWalimah, eventSlides("Kedua Mempelai", "Walimah", "Tuan Rumah")
        ),
        entity(
            "aqiqah", "Aqiqah & Syukuran", "Aqiqah, syukuran & selamatan",
            pAqiqah, agendaAqiqah, eventSlides("Nama Keluarga", "Aqiqah", "Tuan Rumah")
        ),
        entity(
            "khataman", "Khataman Al-Qur'an", "Khataman & khotmil Qur'an",
            pKhataman, agendaKhataman, eventSlides("Nama Masjid / Pesantren", "Khataman", "Pengasuh")
        ),
        entity(
            "haflah", "Haflah & Wisuda Santri", "Haflah, wisuda & imtihan",
            pHaflah, agendaHaflah, eventSlides("Nama Pesantren", "Haflah Wisuda", "Pengasuh")
        ),
        entity(
            "milad", "Milad Majelis", "Milad & hari jadi majelis",
            pMilad, agendaMilad, eventSlides("Nama Majelis", "Milad Majelis", "Ketua Majelis")
        ),
        entity(
            "tahlil-bersama", "Tahlil & Doa Bersama", "Tahlil, istighotsah & doa bersama",
            pTahlil, agendaTahlil, eventSlides("Nama Masjid / Keluarga", "Tahlil Bersama", "Imam / Kiai")
        )
    )
}
