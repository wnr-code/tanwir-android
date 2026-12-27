package com.tanwir.studio.data.repository

import android.content.Context
import com.tanwir.studio.domain.KunciNav
import com.tanwir.studio.domain.NavigasiBackup

/**
 * Menyimpan & memulihkan pengaturan **tampilan navigasi** untuk berkas cadangan
 * (Iterasi 67).
 *
 * Sengaja hanya menyentuh `SharedPreferences` — tidak ada ketergantungan ke
 * lapisan UI — agar `BackupManager` tetap bisa diuji tanpa Compose. Setelah
 * pemulihan, lapisan UI memanggil `NavDockPrefs.muatUlang()` supaya dock dan
 * rel langsung memakai nilai baru tanpa menutup aplikasi.
 */
class NavPrefsStore(private val context: Context) {

    private fun nav() = context.getSharedPreferences(KunciNav.PREFS_NAV, Context.MODE_PRIVATE)
    private fun panel() = context.getSharedPreferences(KunciNav.PREFS_PANEL, Context.MODE_PRIVATE)

    /** Keadaan navigasi saat ini, siap dimasukkan ke berkas cadangan. */
    fun snapshot(): NavigasiBackup = NavigasiBackup(
        posisi = nav().getString(KunciNav.POSISI, "KANAN") ?: "KANAN",
        dockTerbuka = nav().getBoolean(KunciNav.TERBUKA, true),
        panel = KunciNav.PANEL_DIKENAL.associateWith { panel().getBoolean(it, true) }
    )

    /**
     * Menuliskan kembali pengaturan navigasi dari berkas cadangan.
     * Nilai yang tidak dikenal diabaikan (lihat [NavigasiBackup.posisiSah] dan
     * [NavigasiBackup.panelSah]) sehingga berkas asing tidak merusak tampilan.
     */
    fun pulihkan(nav: NavigasiBackup) {
        nav().edit()
            .putString(KunciNav.POSISI, nav.posisiSah())
            .putBoolean(KunciNav.TERBUKA, nav.dockTerbuka)
            .apply()
        val panelBaru = nav.panelSah()
        if (panelBaru.isNotEmpty()) {
            panelBaru.forEach { (kunci, nilai) ->
                panel().edit().putBoolean(kunci, nilai).apply()
            }
        }
    }
}
