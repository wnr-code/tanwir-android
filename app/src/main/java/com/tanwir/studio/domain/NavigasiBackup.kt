package com.tanwir.studio.domain

import kotlinx.serialization.Serializable

/**
 * Kunci penyimpanan pengaturan tampilan (Iterasi 67).
 *
 * Dikumpulkan di satu tempat karena dipakai oleh tiga pihak: dock navigasi (UI),
 * penyimpan preferensi untuk cadangan (data), dan pengujian. Sebelumnya kunci
 * ini tersebar sebagai konstanta privat, sehingga mudah melenceng saat cadangan
 * ikut menyimpan nilainya.
 */
object KunciNav {
    const val PREFS_NAV = "tanwir_nav_dock"
    const val PREFS_PANEL = "tanwir_panel"

    const val POSISI = "posisi"
    const val TERBUKA = "terbuka"

    val POSISI_DIKENAL = listOf("KANAN", "KIRI", "BAWAH")

    /** Panel pendamping yang keadaannya layak diingat & dicadangkan. */
    val PANEL_DIKENAL = listOf("beranda_ringkas", "studio_daftar", "media_detail", "remote_kanan")
}

/**
 * Bagian `navigasi` pada berkas cadangan (Iterasi 67).
 *
 * Berkas cadangan lama tidak punya bagian ini; karena semua properti punya nilai
 * bawaan, pemulihan berkas lama tetap berjalan. Sebaliknya, versi aplikasi lama
 * yang membaca berkas baru akan mengabaikan bagian ini (`ignoreUnknownKeys`).
 */
@Serializable
data class NavigasiBackup(
    val posisi: String = "KANAN",
    val dockTerbuka: Boolean = true,
    val panel: Map<String, Boolean> = emptyMap()
) {
    /** Nama posisi yang sah; nilai asing dari berkas rusak/asing jatuh ke KANAN. */
    fun posisiSah(): String =
        posisi.trim().uppercase().takeIf { it in KunciNav.POSISI_DIKENAL } ?: "KANAN"

    /** Hanya kunci panel yang dikenal, agar berkas asing tidak menulis kunci liar. */
    fun panelSah(): Map<String, Boolean> = panel.filterKeys { it in KunciNav.PANEL_DIKENAL }

    /** Ringkasan satu baris untuk ditampilkan di Pengaturan setelah memulihkan. */
    fun ringkas(): String {
        val nama = when (posisiSah()) {
            "KIRI" -> "kiri"
            "BAWAH" -> "bawah"
            else -> "kanan"
        }
        // Iterasi 74 (perbaikan bug): kunci yang TIDAK ada di berkas dianggap
        // terbuka — sama seperti `PanelPrefs.terbuka(kunci, bawaan = true)` dan
        // `RingkasanPanel`. Sebelumnya peta panel kosong dilaporkan "0/4 panel
        // terbuka", bertentangan dengan keadaan sebenarnya di HP pengguna.
        // Iterasi 75: hitungan & daftar panel diserahkan ke RingkasanPanel supaya
        // baris Pengaturan dan pratinjau cadangan memakai satu penulisan saja.
        val terbuka = RingkasanPanel.jumlahTerbuka(panelSah())
        val ekor = RingkasanPanel.ekorTersembunyi(panelSah())
        return "Navigasi $nama • dock ${if (dockTerbuka) "terbuka" else "tersembunyi"} • " +
            "$terbuka/${KunciNav.PANEL_DIKENAL.size} panel terbuka$ekor"
    }

    /**
     * Nama panel yang disembunyikan, urut sesuai [KunciNav.PANEL_DIKENAL]
     * (Iterasi 73) — supaya pratinjau berkas menyebut *panel mana*, bukan hanya
     * jumlahnya.
     */
    fun panelTersembunyi(): List<String> = RingkasanPanel.tersembunyi(panelSah())

    companion object {
        /**
         * Iterasi 72: berkas cadangan sebelum 0.7.0 belum punya bagian `navigasi`.
         * Pratinjau tetap menyebut keadaannya supaya pengguna tidak mengira
         * pengaturan tampilannya hilang atau ikut terhapus.
         */
        fun ringkasAtauLama(navigasi: NavigasiBackup?): String =
            navigasi?.ringkas() ?: "tidak tercatat (berkas lama)"
    }
}
