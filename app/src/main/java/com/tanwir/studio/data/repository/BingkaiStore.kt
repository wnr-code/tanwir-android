package com.tanwir.studio.data.repository

import android.content.Context
import android.net.Uri
import com.tanwir.studio.domain.BingkaiKustom
import com.tanwir.studio.domain.BingkaiSiaran
import com.tanwir.studio.domain.KatalogBingkai
import java.io.File
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Penyimpanan **bingkai siaran buatan pengguna** (Iterasi 81).
 *
 * Disimpan di `SharedPreferences` sebagai JSON kecil + berkas gambar di
 * penyimpanan internal aplikasi. Alasan tidak memakai tabel Room baru:
 *  - isinya pengaturan tampilan panggung (bukan data acara) dan tidak ikut
 *    dicadangkan per acara;
 *  - pembacaan harus sangat murah karena dipakai saat tayang;
 *  - menghindari migrasi basis data hanya untuk belasan baris data.
 *
 * Yang disimpan: daftar bingkai buatan (maksimal [BingkaiKustom.MAKS_BINGKAI])
 * dan id bingkai yang sedang dipakai.
 */
class BingkaiStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val serializer = ListSerializer(BingkaiSiaran.serializer())

    private fun prefs() =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun folderGambar(): File = File(context.filesDir, "bingkai").apply { mkdirs() }

    /** Bingkai buatan pengguna (tanpa paket bawaan). */
    fun muatKustom(): List<BingkaiSiaran> {
        val mentah = prefs().getString(KUNCI_KUSTOM, null) ?: return emptyList()
        return runCatching { json.decodeFromString(serializer, mentah) }
            .getOrDefault(emptyList())
            .filter { it.id.isNotBlank() && it.nama.isNotBlank() }
    }

    fun simpanKustom(daftar: List<BingkaiSiaran>) {
        val bersih = daftar.take(BingkaiKustom.MAKS_BINGKAI)
        prefs().edit()
            .putString(KUNCI_KUSTOM, json.encodeToString(serializer, bersih))
            .apply()
    }

    /** Semua bingkai yang bisa dipilih: paket bawaan + buatan pengguna. */
    fun semua(): List<BingkaiSiaran> = KatalogBingkai.semua + muatKustom()

    fun cari(id: String?): BingkaiSiaran =
        semua().firstOrNull { it.id.equals(id.orEmpty(), ignoreCase = true) }
            ?: KatalogBingkai.bawaan

    /** Id bingkai yang sedang dipakai (bawaan bila belum pernah dipilih). */
    fun idTerpilih(): String =
        prefs().getString(KUNCI_TERPILIH, KatalogBingkai.BAWAAN) ?: KatalogBingkai.BAWAAN

    /**
     * Menyimpan bingkai terpilih. [manual] = true berarti pengguna memilih sendiri,
     * sehingga usulan dari tema aplikasi berhenti dipakai.
     */
    fun pilih(id: String, manual: Boolean = true) {
        prefs().edit().putString(KUNCI_TERPILIH, id).apply()
        if (manual) prefs().edit().putBoolean(KUNCI_MANUAL, true).apply()
    }

    /** True bila pengguna sudah pernah memilih bingkai sendiri (bukan usulan tema). */
    fun sudahPilihSendiri(): Boolean = prefs().getBoolean(KUNCI_MANUAL, false)

    /**
     * Menambah bingkai buatan pengguna. Mengembalikan daftar baru, atau null
     * bila batas jumlah sudah tercapai / id kembar.
     */
    fun tambah(bingkai: BingkaiSiaran): List<BingkaiSiaran>? {
        val lama = muatKustom()
        if (!BingkaiKustom.masihBisaTambah(lama.size)) return null
        if (lama.any { it.id == bingkai.id }) return null
        val baru = lama + bingkai
        simpanKustom(baru)
        return baru
    }

    /** Menghapus bingkai buatan pengguna sekaligus berkas gambarnya. */
    fun hapus(id: String): List<BingkaiSiaran> {
        val lama = muatKustom()
        val target = lama.firstOrNull { it.id == id }
        val baru = lama.filterNot { it.id == id }
        simpanKustom(baru)
        if (target != null && target.gambarPath.isNotBlank()) {
            runCatching { File(target.gambarPath).delete() }
        }
        if (idTerpilih() == id) pilih(KatalogBingkai.BAWAAN)
        return baru
    }

    /**
     * Menyalin gambar yang dipilih pengguna ke penyimpanan aplikasi.
     * Mengembalikan path berkas, atau null bila gagal (izin/berkas hilang).
     */
    fun salinGambar(uri: Uri, id: String, namaAsli: String): String? = runCatching {
        val nama = BingkaiKustom.namaBerkasAman(id, namaAsli)
        val target = File(folderGambar(), nama)
        context.contentResolver.openInputStream(uri)?.use { masuk ->
            target.outputStream().use { keluar -> masuk.copyTo(keluar) }
        } ?: return@runCatching null
        target.absolutePath
    }.getOrNull()

    companion object {
        const val PREFS = "tanwir_bingkai"
        const val KUNCI_KUSTOM = "kustom"
        const val KUNCI_TERPILIH = "terpilih"
        const val KUNCI_MANUAL = "pilih_manual"
    }
}
