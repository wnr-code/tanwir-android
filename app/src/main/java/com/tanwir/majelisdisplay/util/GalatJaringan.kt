package com.tanwir.majelisdisplay.util

/**
 * Pengenal "kegagalan jaringan yang wajar" — soket ditutup, pipa putus, tugas
 * dibatalkan, aliran ditutup.
 *
 * Kenapa penting: Android mematikan **seluruh proses** bila ada exception yang
 * tidak tertangkap di thread latar (bukan hanya thread itu). Sebelum Iterasi 52,
 * `SocketException: Socket closed` dari klien remote — yang muncul setiap kali
 * sambungan diputus dengan sengaja — membuat aplikasi tertutup sendiri dan
 * terkirim sebagai "Aplikasi berhenti mendadak" (isu #4 & #5).
 *
 * Kelas ini murni Kotlin agar bisa diuji unit test JVM.
 */
object GalatJaringan {

    /** Jenis exception yang menandakan sambungan berakhir, bukan kesalahan logika. */
    val JENIS_JINAK: Set<String> = setOf(
        "SocketException",
        "ClosedChannelException",
        "AsynchronousCloseException",
        "ClosedByInterruptException",
        "EOFException",
        "InterruptedException",
        "CancellationException"
    )

    /** Pesan IOException umum yang juga berarti "sambungan ditutup". */
    private val KATA_KUNCI_IO = listOf(
        "socket", "closed", "broken pipe", "reset", "stream", "cancel"
    )

    /** True bila exception (atau penyebabnya) adalah kegagalan sambungan wajar. */
    fun jinak(throwable: Throwable?): Boolean {
        var now = throwable
        var langkah = 0
        while (now != null && langkah < 6) {
            val nama = now.javaClass.simpleName
            if (nama in JENIS_JINAK) return true
            if (nama == "IOException" || nama == "SocketTimeoutException") {
                val pesan = (now.message ?: "").lowercase()
                if (KATA_KUNCI_IO.any { pesan.contains(it) }) return true
            }
            now = now.cause
            langkah++
        }
        return false
    }

    /** Ringkasan satu baris untuk catatan diagnosa (tanpa jejak penuh). */
    fun ringkas(throwable: Throwable): String =
        throwable.javaClass.simpleName + ": " + (throwable.message ?: "-")
}
