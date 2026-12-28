package com.tanwir.studio.remote

/**
 * Nama perintah dalam bahasa Indonesia — dipakai di HP operator (umpan balik
 * "apa yang barusan dikirim") dan di layar presentasi (pemberitahuan kecil
 * "Remote: slide berikutnya") supaya setiap tombol punya bukti nyata bahwa
 * perintahnya sampai.
 */
object RemoteLabels {

    fun nama(cmd: String): String = when (cmd) {
        RemoteCommands.NEXT -> "Slide berikutnya"
        RemoteCommands.PREV -> "Slide sebelumnya"
        RemoteCommands.JUMP -> "Lompat ke slide"
        RemoteCommands.AUTO -> "Putar otomatis"
        RemoteCommands.BLACK -> "Daya tayangan"
        RemoteCommands.RUNNING -> "Teks berjalan"
        RemoteCommands.CLOCK -> "Jam di layar"
        RemoteCommands.FILMSTRIP -> "Daftar slide"
        RemoteCommands.EMERGENCY -> "Pesan darurat"
        RemoteCommands.EXIT -> "Keluar dari tayangan"
        RemoteCommands.VOLUME_UP -> "Volume naik"
        RemoteCommands.VOLUME_DOWN -> "Volume turun"
        RemoteCommands.VOLUME_SET -> "Volume disetel"
        RemoteCommands.AUDIO_MUTE -> "Suara dibisukan"
        RemoteCommands.SCENE_NEXT -> "Bagian berikutnya"
        RemoteCommands.TIMER_TOGGLE -> "Timer mulai/jeda"
        RemoteCommands.TIMER_RESET -> "Timer diulang"
        RemoteCommands.TIMER_SHOW -> "Timer tampil"
        RemoteCommands.SCORE -> "Skor tim"
        RemoteCommands.WHEEL_SPIN -> "Roda undian"
        RemoteCommands.WHEEL_RESET -> "Roda undian diulang"
        RemoteCommands.VOTE -> "Suara voting"
        RemoteCommands.VOTE_RESET -> "Voting dikosongkan"
        RemoteCommands.BRAND -> "Logo acara"
        RemoteCommands.FRAME -> "Bingkai siaran"
        RemoteCommands.BRAND_SET -> "Brand Kit disunting"
        RemoteCommands.PLATE -> "Pelat nama"
        RemoteCommands.STREAM -> "Siaran video"
        RemoteCommands.STREAM_MODE -> "Mode siaran"
        RemoteCommands.STREAM_MUTE -> "Suara siaran"
        RemoteCommands.STREAM_LAYOUT -> "Jendela siaran"
        RemoteCommands.SPONSOR -> "Teks sponsor"
        RemoteCommands.OVERLAY -> "Kartu info"
        RemoteCommands.OVERLAY_HIDE -> "Kartu info ditutup"
        RemoteCommands.CAMERA -> "Kamera HP layar"
        RemoteCommands.CAMERA_SWITCH -> "Ganti lensa kamera layar"
        RemoteCommands.AUTO_FOLLOW -> "Ikuti agenda"
        RemoteCommands.PRACTICE -> "Mode latihan"
        RemoteCommands.MEDIA_TOGGLE -> "Putar/jeda video"
        RemoteCommands.CAMERA_FEED -> "Kamera HP operator"
        RemoteCommands.CAMERA_LAYOUT -> "Letak jendela kamera"
        RemoteCommands.CAMERA_MIRROR -> "Cermin kamera"
        RemoteCommands.GET_STATE -> "Minta data layar"
        RemoteCommands.PAIR -> "Sambungan"
        else -> cmd
    }
}

/**
 * Pencatat perintah yang dikirim operator dan jawaban dari layar.
 *
 * Kenapa perlu: layar menyiarkan seluruh keadaannya setiap kali sebuah
 * perintah dijalankan. Nomor urut ([RemoteCommand.seq]) yang dikirim balik
 * lewat [RemoteState.seq] adalah **bukti** bahwa tombol benar-benar sampai dan
 * dijalankan. Tanpa ini, operator hanya bisa menebak — dan itulah yang membuat
 * remote terasa "data palsu" (isu #12).
 *
 * Kelas ini murni (tanpa Android) supaya bisa diuji di JVM.
 */
class AckTracker(private val jedaHilangMs: Long = 2_500L) {

    /** Satu perintah yang sedang menunggu jawaban. */
    data class Kirim(val seq: Int, val cmd: String, val waktu: Long)

    private val menunggu = LinkedHashMap<Int, Kirim>()

    /** Perintah terakhir yang dikirim (null bila belum pernah). */
    var terakhir: Kirim? = null
        private set

    /** Waktu jawaban layar untuk perintah terakhir (ms), -1 bila belum dijawab. */
    var jawabMs: Long = -1L
        private set

    /** True bila perintah terakhir tidak dijawab layar sampai batas waktu. */
    var hilang: Boolean = false
        private set

    private var seq = 0

    /** Nomor urut berikutnya; catat sebagai perintah yang menunggu jawaban. */
    fun berikut(cmd: String, sekarang: Long): Int {
        seq += 1
        val kirim = Kirim(seq, cmd, sekarang)
        menunggu[seq] = kirim
        terakhir = kirim
        hilang = false
        // Jaga agar daftar tidak tumbuh tanpa batas bila layar diam saja.
        while (menunggu.size > 32) {
            val tertua = menunggu.keys.first()
            menunggu.remove(tertua)
        }
        return seq
    }

    /**
     * Layar menjawab dengan [seqLayar] (nomor urut terakhir yang dijalankannya).
     * Semua perintah dengan nomor ≤ itu dianggap sudah sampai.
     *
     * @return true bila ada perintah yang baru terkonfirmasi.
     */
    fun jawab(seqLayar: Int, sekarang: Long): Boolean {
        if (seqLayar <= 0) return false
        val cocok = menunggu.keys.filter { it <= seqLayar }
        if (cocok.isEmpty()) return false
        val kirim = menunggu[cocok.last()] ?: return false
        cocok.forEach { menunggu.remove(it) }
        jawabMs = (sekarang - kirim.waktu).coerceAtLeast(0L)
        hilang = false
        return true
    }

    /**
     * Periksa batas waktu: bila perintah terakhir belum dijawab sampai
     * [jedaHilangMs], tandai hilang.
     *
     * @return true hanya saat status berubah menjadi hilang.
     */
    fun periksa(sekarang: Long): Boolean {
        if (hilang) return false
        val kirim = terakhir ?: return false
        if (!menunggu.containsKey(kirim.seq)) return false
        if (sekarang - kirim.waktu < jedaHilangMs) return false
        hilang = true
        return true
    }

    /** Jumlah perintah yang belum dijawab. */
    val tertunda: Int get() = menunggu.size

    fun reset() {
        menunggu.clear()
        terakhir = null
        jawabMs = -1L
        hilang = false
    }
}

/**
 * Antrean perintah yang **gagal terkirim** karena sambungan putus (Iterasi 85).
 *
 * Dari laporan lapangan (`gagal kirim 67 · dijawab 0`): semua perintah operator
 * hilang saat Wi-Fi tersedot atau layar tidur. Jejaknya memang menulis
 * "tidak terkirim", tetapi tombol yang ditekan tepat pada saat itu tidak pernah
 * dijalankan — operator harus menekannya lagi dan menebak apakah tadi sampai.
 *
 * Antrean ini menyimpan perintah terakhir (maksimal 10, umur 20 detik) dan
 * mengirimnya **sekali** setelah sambungan tersambung lagi. Gambar kamera,
 * denyut keadaan, dan pairing sengaja tidak diulang: ketiganya cepat basi dan
 * hanya akan membanjiri sambungan baru.
 *
 * Kelas murni (tanpa Android) supaya bisa diuji di JVM.
 */
class AntreanTertunda(
    private val maks: Int = 10,
    private val batasUmurMs: Long = 20_000L
) {

    data class Item(val command: RemoteCommand, val waktu: Long)

    private val isi = ArrayDeque<Item>()

    /** Perintah yang layak diulang setelah sambungan pulih. */
    fun bolehDiulang(cmd: String): Boolean = when (cmd) {
        RemoteCommands.PAIR,
        RemoteCommands.GET_STATE,
        RemoteCommands.CAMERA_FRAME -> false
        else -> true
    }

    /** Simpan perintah yang gagal terkirim. False = perintah ini tidak diantrekan. */
    fun simpan(command: RemoteCommand, waktu: Long): Boolean {
        if (!bolehDiulang(command.cmd)) return false
        while (isi.size >= maks) isi.removeFirst()
        isi.addLast(Item(command, waktu))
        return true
    }

    fun jumlah(): Int = isi.size

    /** Ambil semua perintah yang masih segar (urut seperti ditekan), lalu kosongkan. */
    fun ambil(sekarang: Long): List<RemoteCommand> {
        val segar = isi.filter { sekarang - it.waktu <= batasUmurMs }.map { it.command }
        isi.clear()
        return segar
    }

    fun bersihkan() = isi.clear()
}
