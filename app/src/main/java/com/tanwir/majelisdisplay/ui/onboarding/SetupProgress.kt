package com.tanwir.majelisdisplay.ui.onboarding

import android.content.Context
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.domain.Brand

/**
 * Progres "mulai dari nol" yang dihitung dari **data nyata**, bukan centang manual:
 * sebagian besar langkah terdeteksi dari isi basis data, sisanya dari penanda lokal
 * (pernah membuka layar presentasi, remote, permainan, ekspor rekap).
 */
data class SetupStep(
    val number: Int,
    val title: String,
    val hint: String,
    val done: Boolean
)

/** Penanda lokal untuk langkah yang tidak bisa disimpulkan dari basis data. */
object StepFlags {

    private const val PREFS = "setup_progress"

    const val PLAYER = "player_opened"
    const val REMOTE = "remote_opened"
    const val GAME = "game_used"
    const val RECAP = "recap_exported"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun mark(context: Context, flag: String) {
        if (!prefs(context).getBoolean(flag, false)) {
            prefs(context).edit().putBoolean(flag, true).apply()
        }
    }

    fun isMarked(context: Context, flag: String): Boolean =
        prefs(context).getBoolean(flag, false)

    fun clear(context: Context, flag: String) {
        prefs(context).edit().putBoolean(flag, false).apply()
    }
}

/**
 * Menghitung 9 langkah panduan memulai. Semua akses basis data ringan (hitung baris),
 * dipanggil dari coroutine IO dan tidak pernah melempar.
 */
object SetupProgress {

    private const val DISMISS_FLAG = "setup_dismissed"

    fun isDismissed(context: Context): Boolean = StepFlags.isMarked(context, DISMISS_FLAG)

    fun markDismissed(context: Context) = StepFlags.mark(context, DISMISS_FLAG)

    fun resetDismissed(context: Context) = StepFlags.clear(context, DISMISS_FLAG)


    suspend fun compute(container: AppContainer): List<SetupStep> {
        val context = container.appContext
        val settings = runCatching { container.settingsRepo.getSnapshot() }.getOrNull()
        val events = runCatching { container.eventRepo.count() }.getOrDefault(0)
        val agenda = runCatching { container.agendaRepo.count() }.getOrDefault(0)
        val slides = runCatching { container.slideRepo.count() }.getOrDefault(0)
        val media = runCatching { container.mediaRepo.count() }.getOrDefault(0)

        return listOf(
            SetupStep(
                1, "Buat acara",
                "Tekan \"Acara Baru\" di Beranda.",
                done = events > 0
            ),
            SetupStep(
                2, "Susun agenda & timer",
                "Acara → tab Agenda: tambah item dan durasinya.",
                done = agenda > 0
            ),
            SetupStep(
                3, "Pilih & susun slide",
                "Studio untuk template, atau Acara → Slide.",
                done = slides > 0
            ),
            SetupStep(
                4, "Rapikan tampilan & brand",
                "Pengaturan → Brand Kit: ganti nama majelis & pasang logo.",
                // Nilai bawaan ("Studio Tanwir") bukan tanda sudah disesuaikan:
                // dihitung selesai bila logo dipasang atau identitas diubah.
                done = !settings?.brandLogoPath.isNullOrBlank() ||
                    (!settings?.brandName.isNullOrBlank() &&
                        settings?.brandName?.trim() != Brand.NAME)
            ),
            SetupStep(
                5, "Siapkan media",
                "Navigasi → Media: impor gambar/video/audio.",
                done = media > 0
            ),
            SetupStep(
                6, "Tayangkan di layar",
                "Acara → Tayangkan (sekali saja sudah tercatat).",
                done = StepFlags.isMarked(context, StepFlags.PLAYER)
            ),
            SetupStep(
                7, "Kendalikan dari HP lain",
                "Navigasi → Remote: pindai QR di layar presentasi.",
                done = StepFlags.isMarked(context, StepFlags.REMOTE)
            ),
            SetupStep(
                8, "Undian, voting & skor",
                "Bilah kendali bawah: putar roda atau tambah suara/skor.",
                done = StepFlags.isMarked(context, StepFlags.GAME)
            ),
            SetupStep(
                9, "Tutup acara & simpan rekap",
                "Ringkasan acara → Ekspor CSV / Bagikan.",
                done = StepFlags.isMarked(context, StepFlags.RECAP)
            )
        )
    }

    fun nextStep(steps: List<SetupStep>): SetupStep? = steps.firstOrNull { !it.done }
}
