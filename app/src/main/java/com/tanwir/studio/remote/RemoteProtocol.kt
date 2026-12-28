package com.tanwir.studio.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Protokol kendali jarak jauh via Wi-Fi lokal (socket TCP, JSON per baris).
 * 100% berjalan di jaringan lokal; tidak ada data keluar dari LAN.
 *
 * Keamanan: klien harus mengirim perintah PAIR dengan kode 6 digit yang
 * ditampilkan di layar presentasi sebelum kendali diterima.
 */
@Serializable
data class RemoteCommand(
    val cmd: String = "",
    val value: Int = -1,
    val text: String = "",
    /** Nama operator (dikirim bersama perintah PAIR untuk ditampilkan di TV). */
    val who: String = "",
    /**
     * Nomor urut perintah dari HP operator (0 = perintah lama/tanpa nomor).
     * Layar mengembalikan nomor ini lewat [RemoteState.seq] supaya operator tahu
     * perintahnya benar-benar dijalankan — bukan sekadar dikirim.
     */
    val seq: Int = 0
)

@Serializable
data class RemoteSlide(
    val id: Long,
    val index: Int,
    val title: String,
    val layout: String,
    /** Isi ringkas untuk pratinjau mini-slide di remote (Tahap 2). */
    val subtitle: String = "",
    val body: String = "",
    val arabic: String = "",
    val bg: String = "#0A1712",
    val text: String = "#F1F7F3",
    val accent: String = "#34B27B",
    val scene: String = "",
    /** Skor papan skor (layout SCOREBOARD) agar operator melihat angka terbaru. */
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val teamA: String = "",
    val teamB: String = "",
    /** Voting: hitungan suara CSV (layout VOTE). */
    val voteCounts: String = "",
    /** Undian: nama pemenang terakhir (layout WHEEL). */
    val winner: String = "",
    /** Sudut roda undian saat ini (derajat) & status berputar. */
    val wheelAngle: Float = 0f,
    val wheelSpinning: Boolean = false
)

@Serializable
data class RemoteState(
    val index: Int = 0,
    val total: Int = 0,
    val title: String = "",
    val layout: String = "",
    val black: Boolean = false,
    val auto: Boolean = false,
    val running: Boolean = true,
    val clock: Boolean = true,
    val emergency: String = "",
    val timerMillis: Long = 0,
    val timerRunning: Boolean = false,
    val slides: List<RemoteSlide> = emptyList(),
    /** True bila perangkat layar sedang dalam mode latihan (data tidak disimpan). */
    val practice: Boolean = false,
    /** Alamat halaman voting penonton (kosong bila server voting tidak aktif). */
    val voteUrl: String = "",
    /** True bila jendela kamera HP operator dibalik seperti cermin. */
    val cameraMirror: Boolean = false,
    /**
     * True bila layar mengikuti agenda acara: pindah slide otomatis mengikuti
     * jadwal (Iterasi 85). Dulu hanya bisa diubah dari HP layar.
     */
    val autoFollow: Boolean = true,
    /** Logo/brand sedang tampil di layar (Iterasi 80). */
    val brand: Boolean = true,
    /** Nama & tagline merek yang sedang dipakai (Iterasi 86, untuk disunting dari remote). */
    val brandNama: String = "",
    val brandTagline: String = "",
    val brandWarna: String = "",
    /** True bila timer pemateri tampil di layar (Iterasi 86). */
    val timerVisible: Boolean = false,
    /** Teks sponsor yang sedang berjalan (kosong = tidak ada). */
    val sponsor: String = "",
    /** Id bingkai siaran yang sedang dipakai kamera (Iterasi 81). */
    val frame: String = "",
    /** Pelat nama yang diketik operator (kosong = memakai data agenda). */
    val plateName: String = "",
    val plateRole: String = "",
    /** Tautan siaran video yang sedang tampil (kosong = tidak ada siaran, Iterasi 82). */
    val stream: String = "",
    /** Mode siaran: "PENUH" (nobar) atau "JENDELA" (jendela kecil). */
    val streamMode: String = "PENUH",
    val streamMuted: Boolean = false,
    /** Nama pendek tautan siaran untuk ditampilkan di remote. */
    val streamJudul: String = "",
    /** Alasan tautan ditolak (kosong = tidak ada masalah). */
    val streamError: String = "",
    /** Jumlah suara yang sudah masuk pada slide voting yang sedang tampil. */
    val voteTotal: Int = 0,
    /** Isi kartu info/iklan yang sedang tampil (kosong = tidak ada). */
    val overlay: String = "",
    /** True bila kamera lokal HP layar sedang tampil. */
    val camera: Boolean = false,
    /** True bila kamera HP layar memakai lensa depan (dipakai label tombol remote). */
    val cameraDepan: Boolean = true,
    /** True bila HP 2 sedang mengirim gambar kamera ke layar ini. */
    val cameraFeed: Boolean = false,
    /** Sudut jendela kamera HP operator: 0 kanan atas, 1 kiri atas, 2 kiri bawah, 3 kanan bawah. */
    val cameraCorner: Int = 2,
    /**
     * Ukuran jendela kamera HP operator (Iterasi 85): "S" kecil, "M" sedang,
     * "L" besar, "T" setengah layar, "P" penuh layar.
     */
    val cameraSize: String = "M",
    /** Volume tayangan 0..100 (-1 = belum diketahui). */
    val volume: Int = -1,
    /** True bila suara tayangan sedang dibisukan. */
    val muted: Boolean = false,
    /** True bila daftar slide kecil (filmstrip) tampil di layar. */
    val filmstrip: Boolean = false,
    /**
     * Status izin sambungan. Kosong = operator berwenang. "rejected" = kode
     * pairing salah sehingga seluruh perintah diabaikan layar.
     */
    val auth: String = "",
    /** Nomor urut perintah terakhir yang sudah dijalankan layar (bukti terima). */
    val seq: Int = 0,
    /** Nama perintah terakhir yang dijalankan layar (untuk diagnosa operator). */
    val lastCmd: String = "",
    /** Operator yang mengirim perintah terakhir (kosong bila dari layar sendiri). */
    val lastWho: String = "",
    /** Jumlah operator yang sedang tersambung ke layar ini. */
    val operators: Int = 0,
    /**
     * Penanda sesi aplikasi layar (Iterasi 84), mis. "7f3a".
     *
     * Berganti = aplikasi layar ditutup/dibuka ulang (server baru). Ini bukti
     * penting saat tombol remote tidak bereaksi: operator bisa melihat bahwa
     * ia sedang memegang sambungan ke sesi yang sudah mati, atau bahwa layar
     * menjawab dari sesi yang berbeda.
     */
    val sesi: String = ""
)

val RemoteJson: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

/** Port bawaan server remote (gunakan yang sama di perangkat layar & operator). */
const val DEFAULT_REMOTE_PORT = 57823

/**
 * Port bawaan halaman voting penonton (HTTP lokal).
 * Penonton membuka `http://<ip-hp-presentasi>:8081` lewat browser HP.
 */
const val DEFAULT_VOTE_PORT = 8081

object RemoteCommands {
    const val PAIR = "pair"
    const val NEXT = "next"
    const val PREV = "prev"
    const val JUMP = "jump"
    const val AUTO = "auto"
    const val BLACK = "black"
    const val RUNNING = "running"
    const val CLOCK = "clock"
    const val FILMSTRIP = "filmstrip"
    const val EMERGENCY = "emergency"
    const val EXIT = "exit"
    const val VOLUME_UP = "volume_up"
    const val VOLUME_DOWN = "volume_down"
    const val SCENE_NEXT = "scene_next"
    const val TIMER_TOGGLE = "timer_toggle"
    const val TIMER_RESET = "timer_reset"
    const val TIMER_SHOW = "timer_show"
    const val GET_STATE = "get_state"
    /** Menambah/mengurangi skor tim pada slide papan skor (value = ±1, text = "A"/"B"). */
    const val SCORE = "score"
    /** Memutar roda undian (layout WHEEL). */
    const val WHEEL_SPIN = "wheel_spin"
    /** Menghapus pemenang lalu memutar roda lagi (satu aksi). */
    const val WHEEL_RESET = "wheel_reset"
    /** Menambah suara pilihan ke-(value) pada slide VOTE. */
    const val VOTE = "vote"
    /** Mengosongkan suara pada slide VOTE. */
    const val VOTE_RESET = "vote_reset"
    /**
     * Menampilkan kartu info/iklan di atas tayangan TANPA menghentikan acara.
     * text = "judul\nisi" (judul opsional), value = posisi (0 bawah, 1 atas,
     * 2 kiri atas, 3 kanan atas).
     */
    const val OVERLAY = "overlay"
    /** Menyembunyikan kartu info/iklan. */
    const val OVERLAY_HIDE = "overlay_hide"
    /** Menyalakan (value=1) / mematikan (value=0) logo/brand di layar (Iterasi 80). */
    const val BRAND = "brand"
    /**
     * Mengubah isi Brand Kit dari remote (Iterasi 86):
     * text = "nama|tagline|#warna" (bagian boleh kosong = biarkan).
     */
    const val BRAND_SET = "brand_set"
    /** Mengganti paket bingkai siaran kamera: text = id bingkai (Iterasi 81). */
    const val FRAME = "frame"
    /** Mengubah pelat nama kamera: text = "nama\njabatan" (kosong = pakai agenda). */
    const val PLATE = "plate"
    /**
     * Siaran video dari tautan (Iterasi 82) — "menggantikan Anicase":
     * text = URL siaran (HLS/DASH/MP4); teks kosong = hentikan siaran.
     * Langsung autoplay di layar tanpa mengubah slide.
     */
    const val STREAM = "stream"
    /** Mode siaran: value 0 = penuh layar (nobar), 1 = jendela kecil di sudut. */
    const val STREAM_MODE = "stream_mode"
    /** Suara siaran: value 1 = bisu, 0 = bersuara. */
    const val STREAM_MUTE = "stream_mute"
    /** Letak & ukuran jendela siaran: value = sudut (0..3), text = "S"/"M"/"L". */
    const val STREAM_LAYOUT = "stream_layout"
    /**
     * Teks sponsor berjalan (Iterasi 80): text = isi pesan (kosong = hentikan).
     * Tampil dengan gaya Sponsor Emas tanpa mengubah daftar pesan acara.
     */
    const val SPONSOR = "sponsor"
    /** Menyalakan (value=1) / mematikan (value=0) kamera lokal HP layar. */
    const val CAMERA = "camera"
    /** HP 2 memberi tahu bahwa siaran kamera HP 2 mulai (value=1) / berhenti (value=0). */
    const val CAMERA_FEED = "camera_feed"
    /** Satu gambar kamera HP 2 (teks = JPEG base64) untuk ditampilkan di layar. */
    const val CAMERA_FRAME = "camera_frame"
    /**
     * Mengatur letak & ukuran jendela kamera HP operator di layar:
     * value = sudut (0 kanan atas, 1 kiri atas, 2 kiri bawah, 3 kanan bawah),
     * text = ukuran ("S"/"M"/"L").
     */
    const val CAMERA_LAYOUT = "camera_layout"
    /** Mencerminkan (value=1) / mengembalikan (value=0) jendela kamera HP operator. */
    const val CAMERA_MIRROR = "camera_mirror"
    /**
     * Ikuti agenda (Iterasi 85) — dulu hanya tombol di HP layar.
     * value = 1 menyalakan, 0 mematikan; layar hanya mengubah bila berbeda.
     */
    const val AUTO_FOLLOW = "auto_follow"
    /**
     * Mode latihan (Iterasi 85) — layar berlatih tanpa menyimpan data acara.
     * value = 1 mulai latihan, 0 akhiri latihan.
     */
    const val PRACTICE = "practice"
    /** Ganti kamera HP layar ke lensa depan/belakang (Iterasi 85). */
    const val CAMERA_SWITCH = "camera_switch"
    /**
     * Putar/jeda video atau audio pada slide yang sedang tampil (Iterasi 85).
     * Sama dengan mengetuk gambar video di HP layar.
     */
    const val MEDIA_TOGGLE = "media_toggle"
    /** Menyetel volume tayangan (value = 0..100). */
    const val VOLUME_SET = "volume_set"
    /** Membisukan (value=1) / menyalakan lagi (value=0) suara tayangan. */
    const val AUDIO_MUTE = "audio_mute"

    /**
     * Perintah internal yang tidak perlu diumumkan sebagai "diterima layar"
     * (Iterasi 83): denyut keadaan, pairing, dan gambar kamera yang datang
     * puluhan kali per detik. Kalau ikut diumumkan, banner remote berubah
     * terus dan getar tiap perintah berubah menjadi getar tanpa henti.
     */
    val tanpaNotice: Set<String> = setOf(GET_STATE, PAIR, CAMERA_FRAME)

    /**
     * Perintah yang **tidak perlu** dijawab dengan keadaan layar (Iterasi 84).
     *
     * Gambar kamera datang ±5 kali per detik; kalau setiap gambar dijawab
     * keadaan penuh, Wi-Fi dipakai dua kali lipat dan HP operator menerima
     * puluhan keadaan yang tidak berubah. Perintah lain tetap dijawab langsung
     * supaya bukti terima (`✓`) tidak bergantung pada siaran umum.
     */
    val tanpaJawaban: Set<String> = setOf(CAMERA_FRAME)

    /**
     * Seluruh perintah yang dikenali layar (Iterasi 85).
     *
     * Daftar ini dipakai uji paritas: setiap tombol di HP layar harus punya
     * perintah remote (atau alasan tertulis mengapa tidak), sehingga remote
     * tidak lagi menjadi "remote setengah".
     */
    val semua: List<String> = listOf(
        PAIR, NEXT, PREV, JUMP, AUTO, AUTO_FOLLOW, PRACTICE, BLACK, RUNNING, CLOCK,
        FILMSTRIP, EMERGENCY, EXIT, VOLUME_UP, VOLUME_DOWN, VOLUME_SET, AUDIO_MUTE,
        SCENE_NEXT, TIMER_TOGGLE, TIMER_RESET, TIMER_SHOW, GET_STATE, SCORE,
        WHEEL_SPIN, WHEEL_RESET, VOTE, VOTE_RESET, OVERLAY, OVERLAY_HIDE, BRAND,
        FRAME, BRAND_SET, PLATE, STREAM, STREAM_MODE, STREAM_MUTE, STREAM_LAYOUT, SPONSOR,
        CAMERA, CAMERA_SWITCH, CAMERA_FEED, CAMERA_FRAME, CAMERA_LAYOUT,
        CAMERA_MIRROR, MEDIA_TOGGLE, RUNNING
    ).distinct()
}
