package com.tanwir.studio.util

/**
 * Pemuatan gambar bingkai siaran (Iterasi 88).
 *
 * Bingkai buatan pengguna bisa beresolusi 4000×4000 (hasil kamera HP). Dulu
 * `BingkaiKamera` memanggil `BitmapFactory.decodeFile()` **langsung di dalam
 * composition** — di thread utama. Akibatnya tayangan membeku sesaat setiap kali
 * bingkai dipasang atau dialog dibuka-tutup, dan bitmap 4000 px memakan ±64 MB
 * memori grafis.
 *
 * Aturan di sini:
 *  - gambar selalu diperkecil dengan `inSampleSize` (pangkat dua) sampai sisi
 *    terpanjang ≤ [BATAS_PX], jadi cukup tajam untuk jendela kamera;
 *  - pemuatan dilakukan di `Dispatchers.IO` oleh pemanggil (lihat
 *    `BingkaiKamera`) — fungsi ini sendiri tidak menyentuh UI;
 *  - berkas yang rusak/tidak ada menghasilkan `null`, bukan pengecualian.
 */
object GambarBingkai {

    /** Sisi terpanjang maksimum yang dipakai di layar (cukup untuk 1080p). */
    const val BATAS_PX = 1280

    /**
     * Faktor sampel (1, 2, 4, 8, …) agar [sisiTerpanjang] turun sampai ≤
     * [batasPx]. Selalu pangkat dua — syarat `inSampleSize` Android.
     */
    fun sampel(sisiTerpanjang: Int, batasPx: Int = BATAS_PX): Int {
        if (sisiTerpanjang <= 0 || batasPx <= 0) return 1
        // Naikkan faktor selama hasil *sekarang* masih lebih besar dari batas.
        // (Versi pertama memeriksa faktor berikutnya, sehingga 4000 px berhenti di
        // sampel 2 → 2000 px, masih di atas batas.)
        var faktor = 1
        while (sisiTerpanjang / faktor > batasPx) faktor *= 2
        return faktor
    }

    /** Muat gambar (boleh dipanggil dari thread IO). */
    fun muat(path: String, batasPx: Int = BATAS_PX): android.graphics.Bitmap? {
        if (path.isBlank()) return null
        val ukuran = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { android.graphics.BitmapFactory.decodeFile(path, ukuran) }
        val opsi = android.graphics.BitmapFactory.Options().apply {
            inSampleSize = sampel(maxOf(ukuran.outWidth, ukuran.outHeight), batasPx)
        }
        return runCatching { android.graphics.BitmapFactory.decodeFile(path, opsi) }.getOrNull()
    }
}
