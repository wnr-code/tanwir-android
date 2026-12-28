package com.tanwir.studio.data.seed

import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.domain.ContohKajian
import com.tanwir.studio.domain.PaletteSpec
import com.tanwir.studio.domain.TemplateAgendaItem
import com.tanwir.studio.domain.TemplateSlide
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
    // Tanwir Live Studio
    private val pLiveKajian = PaletteSpec("#07160F", "#0E2A1D", "#4BD38C", "#F0FBF4", "#04150C", "#9BC7AE", 16, 5, "sans")
    private val pYouTube = PaletteSpec("#0A0A0A", "#1A1A1A", "#FF3D3D", "#FFFFFF", "#2A0202", "#9E9E9E", 10, 4, "sans")
    private val pFacebook = PaletteSpec("#0A1428", "#10305E", "#3B82F6", "#F5F9FF", "#03101F", "#A3B7CC", 12, 4, "sans")
    private val pWebinar = PaletteSpec("#0E1224", "#1A2242", "#7C9CFF", "#EDF1FF", "#0A1330", "#A6B2D9", 14, 3, "sans")
    private val pQuiz = PaletteSpec("#101A3D", "#1B2A63", "#FFD166", "#EEF3FF", "#20180A", "#A9B6DE", 20, 5, "sans")
    private val pGameShow = PaletteSpec("#180A2B", "#2A1250", "#FF7AC8", "#FFF3FB", "#24021A", "#B49CCB", 16, 6, "sans")
    // Iterasi 94: contoh kajian rutin malam Jum'at (diminta pengguna).
    private val pKajianRutin = PaletteSpec(
        "#071A14", "#0F3327", "#E9C46A", "#F3F7F1", "#201A02", "#A9BFB2", 18, 5, "serif"
    )
    private val pOverlay = PaletteSpec("#000000", "#0A0A0A", "#F2C879", "#FFFFFF", "#1A1202", "#9A9A9A", 8, 0, "sans")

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

    /** Slide live kajian/streaming: judul, lower third, QR, jadwal. */
    private fun liveSlides(
        subtitlePlaceholder: String,
        url: String,
        session: String = "Kajian Langsung",
        speaker: String = "Ust. Fulan Fulana"
    ): List<TemplateSlide> = listOf(
        TemplateSlide(
            layout = "TITLE",
            title = "Judul Kajian",
            subtitle = subtitlePlaceholder
        ),
        TemplateSlide(
            layout = "BROADCAST",
            title = "Nama Topik Kajian",
            subtitle = "LIVE \u2022 " + session,
            body = "Pemateri: " + speaker
        ),
        TemplateSlide(
            layout = "QR",
            title = "Tonton & Ikuti Siaran",
            subtitle = "Pindai untuk membuka tautan siaran, grup, atau formulir peserta",
            qrPayload = url
        ),
        TemplateSlide(
            layout = "TEXT",
            title = "Susunan Singkat",
            body = "\u2022 Pembukaan\n\u2022 Tilawah\n\u2022 Tausiyah\n\u2022 Tanya Jawab\n\u2022 Doa"
        )
    )

    /** Slide kuis: pertanyaan + 4 pilihan (jawaban benar ditandai). */
    private fun quizSlide(question: String, options: List<String>, answer: Int): TemplateSlide =
        TemplateSlide(
            layout = "QUIZ",
            title = question,
            subtitle = "Kuis",
            body = options.joinToString("\n"),
            quizAnswer = answer
        )

    /** Slide papan skor dua tim. */
    private fun scoreboardSlide(
        teamA: String,
        teamB: String,
        scoreA: Int,
        scoreB: Int,
        round: String
    ): TemplateSlide = TemplateSlide(
        layout = "SCOREBOARD",
        title = "$teamA vs $teamB",
        subtitle = round,
        teamA = teamA,
        teamB = teamB,
        scoreA = scoreA,
        scoreB = scoreB
    )

    /** Slide hitung mundur (target beberapa jam dari sekarang). */
    private fun countdownSlide(title: String, subtitle: String, minutesFromNow: Long = 15): TemplateSlide =
        TemplateSlide(
            layout = "COUNTDOWN",
            title = title,
            subtitle = subtitle,
            targetEpochMillis = System.currentTimeMillis() + minutesFromNow * 60_000L
        )

    /** Slide roda undian (lucky wheel) dengan daftar peserta. */
    private fun wheelSlide(title: String, subtitle: String, peserta: List<String>): TemplateSlide =
        TemplateSlide(
            layout = "WHEEL",
            title = title,
            subtitle = subtitle,
            body = peserta.joinToString("\n")
        )

    /** Slide voting penonton dengan daftar pilihan. */
    private fun voteSlide(title: String, subtitle: String, pilihan: List<String>): TemplateSlide =
        TemplateSlide(
            layout = "VOTE",
            title = title,
            subtitle = subtitle,
            body = pilihan.joinToString("\n")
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
        // Iterasi 94: contoh konkret dari pengguna — kajian rutin malam Jum'at.
        entity(
            "kajian-rutin-jumat", "Kajian Rutin Malam Jum'at", "Kajian rutin mingguan",
            pKajianRutin, ContohKajian.agenda(), ContohKajian.slides()
        ),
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
        ),
        // ---------------------------------------------------------------- Live Studio
        entity(
            "live-kajian", "Islamic Live (Kajian)", "Live Kajian",
            pLiveKajian, agendaPengajian,
            liveSlides("Nama Masjid / Majelis", "https://youtube.com/@majelis")
        ),
        entity(
            "youtube-live", "YouTube Live", "Live Kajian",
            pYouTube, agendaPengajian,
            liveSlides("Nama Channel", "https://youtube.com/live", "YouTube Live", "Ust. Fulan")
        ),
        entity(
            "facebook-live", "Facebook Live", "Live Kajian",
            pFacebook, agendaPengajian,
            liveSlides("Nama Komunitas", "https://facebook.com/majelis", "Facebook Live", "Ust. Fulan")
        ),
        entity(
            "webinar-panel", "Webinar Panel (Zoom/Meet)", "Webinar",
            pWebinar, agendaSeminar,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Judul Webinar", subtitle = "Nama Penyelenggara"),
                TemplateSlide(
                    layout = "TEXT",
                    title = "Panel Pembicara",
                    body = "\u2022 Moderator: Nama Moderator\n\u2022 Pembicara 1: Nama & topik\n" +
                        "\u2022 Pembicara 2: Nama & topik\n\u2022 Peserta: Nama komunitas"
                ),
                TemplateSlide(
                    layout = "BROADCAST",
                    title = "Sesi Materi",
                    subtitle = "LIVE \u2022 Webinar",
                    body = "Pembicara: Nama Pembicara"
                ),
                TemplateSlide(
                    layout = "QR",
                    title = "Gabung & Tanya Jawab",
                    subtitle = "Pindai untuk tautan Zoom atau formulir pertanyaan",
                    qrPayload = "https://zoom.us/j/000000000"
                )
            )
        ),
        entity(
            "quiz-islami", "Quiz Islami", "Game & Quiz",
            pQuiz, agendaPengajian,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Quiz Islami", subtitle = "Nama Majelis"),
                quizSlide(
                    "Surah yang wajib dibaca pada setiap rakaat shalat adalah?",
                    listOf("Al-Fatihah", "Al-Ikhlas", "An-Nas", "Al-Kautsar"), 0
                ),
                quizSlide(
                    "Ada berapa jumlah juz dalam Al-Qur'an?",
                    listOf("20 juz", "25 juz", "30 juz", "40 juz"), 2
                ),
                scoreboardSlide("Tim A", "Tim B", 0, 0, "Babak 1"),
                TemplateSlide(layout = "TEXT", title = "Terima Kasih", body = "Semoga ilmu yang dipelajari berkah.")
            )
        ),
        entity(
            "tebak-ayat", "Tebak Ayat", "Game & Quiz",
            pQuiz, agendaPengajian,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Tebak Ayat", subtitle = "Nama Majelis"),
                TemplateSlide(
                    layout = "ARABIC",
                    title = "Lanjutkan ayat berikut",
                    arabic = "وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً ...",
                    latin = "Wa maa arsalnaaka illaa rahmatan ...",
                    translation = "Lengkapi potongan ayat di atas"
                ),
                quizSlide(
                    "Lanjutan yang benar adalah?",
                    listOf("لِّلْعَالَمِينَ", "لِّلْمُؤْمِنِينَ", "لِّلنَّاسِ", "لِّلْمُتَّقِينَ"), 0
                )
            )
        ),
        entity(
            "cerdas-cermat", "Cerdas Cermat", "Game & Quiz",
            pQuiz, agendaSeminar,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Cerdas Cermat", subtitle = "Nama Pesantren"),
                scoreboardSlide("Regu Merah", "Regu Hijau", 10, 8, "Babak Penyisihan"),
                quizSlide(
                    "Siapa penulis kitab Shahih Bukhari?",
                    listOf("Imam Muslim", "Imam Bukhari", "Imam Tirmidzi", "Imam Nasai"), 1
                ),
                scoreboardSlide("Regu Merah", "Regu Hijau", 10, 8, "Babak Final")
            )
        ),
        entity(
            "undian-hadiah", "Undian Berhadiah", "Undian & Voting",
            pHaul, agendaHaul,
            listOf(
                TemplateSlide(
                    layout = "TITLE",
                    title = "Undian Berhadiah",
                    subtitle = "Nama Majelis / Panitia"
                ),
                wheelSlide(
                    "Roda Undian", "Hadiah utama",
                    listOf(
                        "Peserta 01", "Peserta 02", "Peserta 03", "Peserta 04",
                        "Peserta 05", "Peserta 06", "Peserta 07", "Peserta 08"
                    )
                ),
                voteSlide(
                    "Siapa pemenang favorit?", "Voting penonton",
                    listOf("Peserta 01", "Peserta 02", "Peserta 03")
                ),
                TemplateSlide(
                    layout = "TEXT",
                    title = "Terima Kasih",
                    body = "Selamat kepada para pemenang undian."
                )
            )
        ),
        entity(
            "voting-penonton", "Voting Penonton", "Undian & Voting",
            pSeminar, agendaSeminar,
            listOf(
                TemplateSlide(
                    layout = "TITLE",
                    title = "Voting Penonton",
                    subtitle = "Nama Majelis"
                ),
                voteSlide(
                    "Materi mana yang paling bermanfaat?", "Sesi 1",
                    listOf("Adab sehari-hari", "Ilmu tauhid", "Sirah Nabi", "Fikih ibadah")
                ),
                TemplateSlide(
                    layout = "QR",
                    title = "Hasil Voting",
                    subtitle = "Pindai untuk rekap daring",
                    qrPayload = "https://linktr.ee/majelis"
                )
            )
        ),
        entity(
            "game-show-score", "Game Show Scoreboard", "Game Show",
            pGameShow, agendaSeminar,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Nama Game Show", subtitle = "Nama Majelis"),
                scoreboardSlide("Tim A", "Tim B", 0, 0, "Babak 1"),
                countdownSlide("Babak Dimulai", "Bersiaplah!", 10),
                scoreboardSlide("Tim A", "Tim B", 0, 0, "Final")
            )
        ),
        entity(
            "hitung-mundur-lomba", "Countdown & Aturan Lomba", "Game Show",
            pGameShow, agendaSeminar,
            listOf(
                TemplateSlide(layout = "TITLE", title = "Nama Lomba", subtitle = "Nama Majelis"),
                countdownSlide("Hitung Mundur Mulai", "Peserta bersiap di garis mulai", 5),
                TemplateSlide(
                    layout = "TEXT",
                    title = "Aturan Lomba",
                    body = "\u2022 Satu peserta satu kesempatan\n\u2022 Jawaban dinilai juri\n" +
                        "\u2022 Waktu per soal 60 detik\n\u2022 Keputusan juri mutlak"
                )
            )
        ),
        entity(
            "overlay-obs", "Broadcast Overlay (OBS)", "Broadcast Overlay",
            pOverlay, agendaPengajian,
            listOf(
                TemplateSlide(
                    layout = "BROADCAST",
                    title = "Judul Kajian Live",
                    subtitle = "LIVE \u2022 Kajian Langsung",
                    body = "Pemateri: Ust. Fulan Fulana"
                ),
                TemplateSlide(
                    layout = "BROADCAST",
                    title = "Sesi Tanya Jawab",
                    subtitle = "LIVE \u2022 Tanya Jawab",
                    body = "Kirim pertanyaan lewat komentar / WhatsApp panitia"
                ),
                TemplateSlide(
                    layout = "QR",
                    title = "Ikuti & Dukung Siaran",
                    subtitle = "Pindai untuk grup atau tautan donasi",
                    qrPayload = "https://wa.me/62800000000"
                )
            )
        ),
        entity(
            "overlay-lower-third-pro", "Lower Third Pro", "Broadcast Overlay",
            pOverlay, agendaPengajian,
            listOf(
                TemplateSlide(
                    layout = "BROADCAST",
                    title = "Nama Pembicara",
                    subtitle = "LIVE \u2022 Kajian",
                    body = "Lembaga / majelis"
                ),
                TemplateSlide(
                    layout = "BROADCAST",
                    title = "Nama Moderator",
                    subtitle = "LIVE \u2022 Moderator",
                    body = "Sesi tanya jawab"
                ),
                TemplateSlide(
                    layout = "QR",
                    title = "Tautan Siaran",
                    subtitle = "Pindai untuk menonton ulang",
                    qrPayload = "https://youtube.com/@majelis"
                )
            )
        ),
        entity(
            "live-qr-sosial", "QR & Info Sosial", "Broadcast Overlay",
            pLiveKajian, agendaPengajian,
            listOf(
                TemplateSlide(
                    layout = "QR",
                    title = "Ikuti Majelis Kami",
                    subtitle = "YouTube \u2022 WhatsApp \u2022 Instagram",
                    qrPayload = "https://linktr.ee/majelis"
                ),
                TemplateSlide(
                    layout = "TEXT",
                    title = "Jadwal Rutin",
                    body = "\u2022 Kajian Ahad pagi\n\u2022 Tahlil malam Jumat\n\u2022 Tahsin ba'da Maghrib"
                )
            )
        )
    )
}
