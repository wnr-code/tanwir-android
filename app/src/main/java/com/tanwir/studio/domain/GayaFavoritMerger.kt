package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.RunningTextPosition
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity

/**
 * Penggabung gaya teks berjalan favorit (Iterasi 63).
 *
 * Dipakai dua jalur:
 * 1. **Salin dari acara lain** — satu gaya dipindahkan ke acara yang sedang dibuka.
 * 2. **Impor berkas gaya (.json)** — banyak gaya sekaligus, mis. kiriman panitia lain.
 *
 * Alasan logikanya dipisah dari ViewModel/UI: aturan ini menentukan data yang
 * benar-benar disimpan, jadi harus bisa diuji tanpa Android (lihat
 * `GayaFavoritMergerTest`). Kesalahan di sini bisa membuat daftar gaya
 * penuh duplikat atau malah menghapus gaya yang sudah ada.
 *
 * Aturan yang dijaga:
 * - nama kosong dilewati (tidak disimpan sebagai gaya tanpa nama);
 * - nama sama (tanpa membedakan huruf besar/kecil) **memperbarui** gaya lama,
 *   bukan menambah duplikat;
 * - batas [batas] gaya per acara dihormati; kelebihan dilaporkan, bukan dipaksa;
 * - nilai dari berkas luar dibersihkan (warna, posisi, opasitas, kecepatan,
 *   ukuran) agar satu berkas rusak tidak membuat tampilan aneh.
 */
object GayaFavoritMerger {

    const val BATAS_PER_ACARA = 12
    private const val PANJANG_NAMA = 28

    /** Hasil penggabungan: apa yang disimpan + apa yang tidak muat. */
    data class Hasil(
        /** Baris yang harus di-upsert (id 0 = baris baru). */
        val tersimpan: List<RunningTextPresetEntity>,
        /** Jumlah baris yang memperbarui gaya lama (nama sama). */
        val diperbarui: Int,
        /** Jumlah baris yang ditolak karena batas per acara sudah penuh. */
        val ditolakKarenaBatas: Int,
        /** Jumlah baris yang dilewati karena namanya kosong. */
        val dilewatiTanpaNama: Int
    ) {
        val jumlahTersimpan: Int get() = tersimpan.size
    }

    fun gabung(
        yangAda: List<RunningTextPresetEntity>,
        masuk: List<RunningTextPresetEntity>,
        eventId: Long,
        batas: Int = BATAS_PER_ACARA
    ): Hasil {
        val isi = yangAda.toMutableList()
        val berubah = mutableListOf<RunningTextPresetEntity>()
        var diperbarui = 0
        var ditolak = 0
        var tanpaNama = 0

        masuk.forEach { mentah ->
            val nama = mentah.name.trim().take(PANJANG_NAMA)
            if (nama.isEmpty()) {
                tanpaNama++
                return@forEach
            }
            val bersih = bersihkan(mentah, eventId, nama)
            val posisiLama = isi.indexOfFirst { it.name.equals(nama, ignoreCase = true) }
            if (posisiLama >= 0) {
                val gabung = bersih.copy(id = isi[posisiLama].id, name = isi[posisiLama].name)
                isi[posisiLama] = gabung
                berubah += gabung
                diperbarui++
            } else if (isi.size >= batas) {
                ditolak++
            } else {
                isi += bersih
                berubah += bersih
            }
        }
        return Hasil(berubah, diperbarui, ditolak, tanpaNama)
    }

    /**
     * Membersihkan satu gaya dari sumber luar. Nilai di luar rentang yang masuk
     * akal dikembalikan ke batas terdekat, bukan ditolak — supaya berkas lama
     * tetap bisa dipakai.
     */
    fun bersihkan(
        preset: RunningTextPresetEntity,
        eventId: Long,
        nama: String = preset.name.trim().take(PANJANG_NAMA)
    ): RunningTextPresetEntity = preset.copy(
        id = 0,
        eventId = eventId,
        name = nama,
        bgColor = warnaAman(preset.bgColor, "#000000"),
        textColor = warnaAman(preset.textColor, "#FFC24B"),
        opacityPercent = preset.opacityPercent.coerceIn(30, 100),
        speedLevel = preset.speedLevel.coerceIn(1, 5),
        textSizeSp = preset.textSizeSp.coerceIn(12, 40),
        position = if (preset.position.equals(RunningTextPosition.TOP, ignoreCase = true)) {
            RunningTextPosition.TOP
        } else {
            RunningTextPosition.BOTTOM
        },
        gapSeconds = preset.gapSeconds.coerceIn(0, 10)
    )

    /** `#RRGGBB` saja yang diterima; selain itu memakai [cadangan]. */
    private fun warnaAman(nilai: String, cadangan: String): String {
        val teks = nilai.trim()
        val cocok = Regex("^#[0-9a-fA-F]{6}$")
        return if (cocok.matches(teks)) teks.uppercase() else cadangan
    }
}
