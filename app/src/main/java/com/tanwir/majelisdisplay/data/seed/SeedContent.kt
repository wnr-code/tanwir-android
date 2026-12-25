package com.tanwir.majelisdisplay.data.seed

import com.tanwir.majelisdisplay.data.local.entity.IslamicContentEntity

/**
 * Pustaka konten Islami bawaan. Hanya memuat teks yang sangat umum dan
 * beredar luas (Al-Qur'an, hadis sahih, doa harian) beserta sumbernya.
 * Pengguna dapat menambah/memperluas konten pada pengembangan berikutnya.
 */
object IslamicContentSeed {

    val items: List<IslamicContentEntity> = listOf(
        IslamicContentEntity(
            category = "AYAT",
            title = "Ayat Kursi (QS. Al-Baqarah: 255)",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            latin = "Allahu la ilaha illa huwal hayyul qayyum, la ta'khudzuhu sinatun wala naum, lahu ma fis samawati wa ma fil ardhi, man dzalladzi yasyfa'u 'indahu illa bi idznihi, ya'lamu ma baina aidihim wa ma khalfahum, wala yuhithuna bisyai'im min 'ilmihi illa bima sya'a, wasi'a kursiyyuhus samawati wal ardha, wala ya'uduhu hifzhuhuma, wahuwal 'aliyyul 'azhim.",
            translation = "Allah, tidak ada tuhan (yang berhak disembah) melainkan Dia, Yang Mahahidup, Yang terus-menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur. Milik-Nya apa yang ada di langit dan apa yang ada di bumi. Tidak ada yang dapat memberi syafaat di hadapan-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan mereka dan apa yang di belakang mereka, dan mereka tidak mengetahui apa-apa dari ilmu-Nya melainkan apa yang dikehendaki-Nya. Kursi-Nya meliputi langit dan bumi. Dan Dia tidak merasa berat memelihara keduanya, dan Dia Maha Tinggi, Maha Besar.",
            source = "QS. Al-Baqarah: 255"
        ),
        IslamicContentEntity(
            category = "AYAT",
            title = "Ta'awudz & Bismillah",
            arabic = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ، بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            latin = "A'udzu billahi minasy syaithanirrajim, bismillahirrahmanirrahim",
            translation = "Aku berlindung kepada Allah dari setan yang terkutuk, dengan nama Allah Yang Maha Pengasih, Maha Penyayang.",
            source = "Bacaan pembuka"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Memohon Kecukupan yang Halal",
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            latin = "Allahummak-fini bi halalika 'an haramika wa aghnini bi fadhlika 'amman siwak",
            translation = "Ya Allah, cukupkanlah aku dengan yang halal dari yang haram, dan cukupkanlah aku dengan karunia-Mu dari selain-Mu.",
            source = "HR. Tirmidzi no. 3511"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Penutup Majelis (Kaffaratul Majelis)",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا أَنْتَ أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            latin = "Subhanakallahumma wa bihamdika, asyhadu alla ilaha illa anta, astaghfiruka wa atubu ilaik",
            translation = "Maha Suci Engkau ya Allah dengan memuji-Mu, aku bersaksi bahwa tiada tuhan selain Engkau, aku memohon ampun dan bertaubat kepada-Mu.",
            source = "HR. Tirmidzi no. 3433"
        ),
        IslamicContentEntity(
            category = "SHALAWAT",
            title = "Shalawat Ibrahimiyah",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            latin = "Allahumma shalli 'ala Muhammad wa 'ala ali Muhammad kama shallaita 'ala Ibrahim wa 'ala ali Ibrahim innaka hamidum majid",
            translation = "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad dan keluarga Nabi Muhammad, sebagaimana telah Engkau limpahkan kepada Nabi Ibrahim dan keluarga Nabi Ibrahim. Sesungguhnya Engkau Maha Terpuji, Maha Mulia.",
            source = "Bacaan shalawat dalam shalat"
        ),
        IslamicContentEntity(
            category = "HADIS",
            title = "Setiap Amal Tergantung Niatnya",
            arabic = "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            latin = "Innamal a'malu binniyati wa innama likullim ri'im ma nawa",
            translation = "Sesungguhnya setiap amal tergantung pada niatnya, dan setiap orang hanya mendapatkan apa yang dia niatkan.",
            source = "HR. Bukhari no. 1 dan Muslim no. 1907"
        ),
        IslamicContentEntity(
            category = "ASMAUL_HUSNA",
            title = "Asmaul Husna (bagian pertama)",
            arabic = "الرَّحْمَنُ الرَّحِيمُ الْمَلِكُ الْقُدُّوسُ السَّلَامُ الْمُؤْمِنُ الْمُهَيْمِنُ الْعَزِيزُ الْجَبَّارُ الْمُتَكَبِّرُ الْخَالِقُ الْبَارِئُ الْمُصَوِّرُ الْغَفَّارُ الْقَهَّارُ الْوَهَّابُ الرَّزَّاقُ اللَّطِيفُ الْعَلِيمُ",
            latin = "Ar-Rahman, Ar-Rahim, Al-Malik, Al-Quddus, As-Salam, Al-Mu'min, Al-Muhaimin, Al-'Aziz, Al-Jabbar, Al-Mutakabbir, Al-Khaliq, Al-Bari', Al-Musawwir, Al-Ghaffar, Al-Qahhar, Al-Wahhab, Ar-Razzaq, Al-Lathif, Al-'Alim",
            translation = "Maha Pengasih, Maha Penyayang, Maha Raja, Maha Suci, Maha Selamat, Maha Pemberi Iman, Maha Pengawas, Maha Perkasa, Maha Paksa, Maha Agung, Maha Pencipta, Maha Membuat, Maha Membentuk, Maha Pengampun, Maha Merajai, Maha Pemberi, Maha Pemberi Rezeki, Maha Halus, Maha Mengetahui.",
            source = "Daftar nama Allah yang baik (QS. Al-A'raf: 180)"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Memohon Ilmu yang Bermanfaat",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            latin = "Allahumma inni as'aluka 'ilman nafi'an wa rizqan thayyiban wa 'amalan mutaqabbalan",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik, dan amal yang diterima.",
            source = "HR. Ibnu Majah no. 925"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Kepada Kedua Orang Tua",
            arabic = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            latin = "Rabbirhamhuma kama rabbayani shaghira",
            translation = "Ya Tuhanku, sayangilah keduanya sebagaimana mereka menyayangiku di waktu kecil.",
            source = "QS. Al-Isra: 24"
        ),
        IslamicContentEntity(
            category = "SHALAWAT",
            title = "Shalawat Umum kepada Nabi Muhammad",
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ",
            latin = "Allahumma shalli 'ala sayyidina Muhammad wa 'ala ali sayyidina Muhammad",
            translation = "Ya Allah, limpahkanlah rahmat kepada junjungan kami Nabi Muhammad dan keluarga junjungan kami Nabi Muhammad.",
            source = "Bacaan shalawat yang ma'mul"
        ),
        IslamicContentEntity(
            category = "AYAT",
            title = "Persaudaraan Kaum Mukminin",
            arabic = "إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ فَأَصْلِحُوا بَيْنَ أَخَوَيْكُمْ",
            latin = "Innamal mu'minuna ikhwatun fa aslihu baina akhawaikum",
            translation = "Sesungguhnya orang-orang mukmin itu bersaudara, maka damaikanlah antara saudara-saudaramu.",
            source = "QS. Al-Hujurat: 10"
        ),
        IslamicContentEntity(
            category = "AYAT",
            title = "Ingatlah Allah, Niscaya Allah Mengingatmu",
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            latin = "Fadzkuruni adzkurkum wasykuru li wala takfurun",
            translation = "Maka ingatlah kepada-Ku, Aku pun akan ingat kepadamu, dan bersyukurlah kepada-Ku, serta janganlah kamu mengingkari (nikmat-Ku).",
            source = "QS. Al-Baqarah: 152"
        ),
        IslamicContentEntity(
            category = "HADIS",
            title = "Menuntut Ilmu Adalah Kewajiban",
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            latin = "Thalabul 'ilmi faridhatun 'ala kulli muslim",
            translation = "Menuntut ilmu adalah kewajiban bagi setiap muslim.",
            source = "HR. Ibnu Majah no. 224"
        ),
        IslamicContentEntity(
            category = "HADIS",
            title = "Jalan Ilmu Menuju Surga",
            arabic = "وَمَنْ سَلَكَ طَرِيقًا يَطْلُبُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ طَرِيقًا إِلَى الْجَنَّةِ",
            latin = "Wa man salaka thariqan yathlubu fihi 'ilman sahhalallahu lahu thariqan ilal jannah",
            translation = "Dan siapa yang menempuh jalan untuk mencari ilmu, Allah akan memudahkan baginya jalan menuju surga.",
            source = "HR. Muslim no. 2699"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Sebelum Makan",
            arabic = "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            latin = "Bismillahi wa 'ala barakatillah",
            translation = "Dengan nama Allah dan dengan berkah Allah.",
            source = "HR. Ibnu Sunni"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Sesudah Makan",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            latin = "Alhamdulillahilladzi ath'amana wa saqana waja'alana muslimin",
            translation = "Segala puji bagi Allah yang telah memberi kami makan dan minum, serta menjadikan kami muslim.",
            source = "HR. Tirmidzi"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Naik Kendaraan",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            latin = "Subhanalladzi sakhkhara lana hadza wa ma kunna lahu muqrinin, wa inna ila rabbina lamunqalibun",
            translation = "Maha Suci Allah yang telah menundukkan (kendaraan) ini bagi kami, padahal kami tidak mampu menguasainya, dan sesungguhnya hanya kepada Tuhan kami kami akan kembali.",
            source = "HR. Muslim no. 1342"
        ),
        IslamicContentEntity(
            category = "AYAT",
            title = "Perintah Istiqamah",
            arabic = "فَاسْتَقِمْ كَمَا أُمِرْتَ وَمَنْ تَابَ مَعَكَ وَلَا تَطْغَوْا",
            latin = "Faastaqim kama umirta wa man taba ma'aka wala tatghau",
            translation = "Maka tetaplah engkau (istiqamah) di atas jalan yang benar sebagaimana diperintahkan kepadamu, (juga) orang yang bertobat bersamamu, dan janganlah kamu melampaui batas.",
            source = "QS. Hud: 112"
        ),
        IslamicContentEntity(
            category = "DOA",
            title = "Doa Keluarga Sakinah",
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            latin = "Rabbana hab lana min azwajina wa dzurriyyatina qurrata a'yunin waj'alna lilmuttaqina imama",
            translation = "Ya Tuhan kami, anugerahkanlah kepada kami pasangan dan keturunan sebagai penyederhana (hati), dan jadikanlah kami pemimpin bagi orang-orang yang bertakwa.",
            source = "QS. Al-Furqan: 74"
        )
    )
}
