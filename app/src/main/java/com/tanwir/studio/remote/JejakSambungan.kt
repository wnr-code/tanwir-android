package com.tanwir.studio.remote

/**
 * Jejak sambungan remote yang **menunjukkan arah** (Iterasi 84).
 *
 * Keluhan lapangan: "jangan kebalik — layar malah mengirim data ke remote".
 * Penyebab kesannya begitu: jejak lama mencatat setiap baris mentah
 * (`terima: {"index":0,...}`) sehingga 40 baris terakhir **hanya berisi data
 * dari layar**, sedangkan perintah yang dikirim operator tenggelam dan tidak
 * pernah terlihat. Operator pun menyimpulkan tombolnya tidak pernah mengirim
 * apa pun.
 *
 * Aturan di kelas ini (murni, teruji JVM):
 *  - arah selalu ditulis: `→` HP operator ke layar, `←` layar ke HP operator;
 *  - baris yang sama berulang diringkas `(×12)`, jadi banjir data tidak
 *    menghapus bukti perintah;
 *  - denyut tidak memenuhi jejak; hanya kegagalannya yang dicatat;
 *  - hitungan (`terkirim`, `dijawab`, `diterima`) selalu tersedia untuk laporan.
 *
 * **Aman dari dua thread (Iterasi 88).** Kelas ini ditulis dari thread pembaca
 * sambungan *dan* dari thread UI (tombol operator mengirim di thread utama),
 * sementara `ringkasan()` dibaca layar diagnosa. Tanpa penguncian,
 * `mutableListOf` bisa melempar `ConcurrentModificationException` — aplikasi
 * tertutup justru saat operator sedang melaporkan masalah. Semua metode yang
 * menyentuh keadaan kini `@Synchronized`.
 */
class JejakSambungan(private val batas: Int = 60) {

    private data class Baris(val panah: String, val isi: String, var ulang: Int = 1) {
        fun teks(): String = if (ulang > 1) "$panah $isi (×$ulang)" else "$panah $isi"
    }

    private val baris = mutableListOf<Baris>()

    /** Jumlah kegagalan per penyebab (nama galat di dalam tanda kurung). */
    private val sebab = mutableMapOf<String, Int>()

    /** Perintah yang benar-benar terkirim ke layar (bukan denyut). */
    var terkirim: Int = 0
        private set

    /** Perintah yang dijawab layar (bukti terima). */
    var dijawab: Int = 0
        private set

    /** Data keadaan yang diterima dari layar. */
    var diterima: Int = 0
        private set

    /** Denyut yang gagal dikirim (tanda sambungan menulis sudah mati). */
    var denyutGagal: Int = 0
        private set

    /** Perintah yang gagal dikirim. */
    var gagalKirim: Int = 0
        private set

    /** Satu perintah operator berhasil ditulis ke sambungan. */
    @Synchronized
    fun keLayar(label: String) {
        terkirim += 1
        tambah("→", label)
    }

    /** Denyut berkala: tidak memenuhi jejak, kecuali gagal. */
    @Synchronized
    fun denyut(berhasil: Boolean) {
        if (!berhasil) {
            denyutGagal += 1
            tambah("!", "denyut gagal terkirim")
        }
    }

    /** Data keadaan dari layar, diringkas agar bisa dibaca manusia. */
    @Synchronized
    fun dariLayar(ringkas: String) {
        diterima += 1
        tambah("←", ringkas)
    }

    /** Layar menjawab sebuah perintah (bukti terima). */
    @Synchronized
    fun jawaban(ms: Long) {
        dijawab += 1
        tambah("✓", if (ms >= 0) "dijawab layar · $ms ms" else "dijawab layar")
    }

    /**
     * Perintah gagal ditulis ke sambungan.
     *
     * Iterasi 96: penyebabnya **dihitung per jenis**. Sebelumnya laporan hanya
     * berbunyi "gagal kirim 39" dengan alasan "sambungan menulis gagal" tanpa
     * menyebut galat apa yang sebenarnya terjadi — sehingga isu #27 tidak bisa
     * ditelusuri dari laporan. Sekarang teks alasan memuat nama galatnya
     * (`JenisGalat: pesan`), dan ringkasan menghitungnya.
     */
    @Synchronized
    fun gagal(label: String, alasan: String) {
        gagalKirim += 1
        val kunci = sebabDari(alasan)
        sebab[kunci] = (sebab[kunci] ?: 0) + 1
        tambah("!", "$label tidak terkirim: $alasan")
    }

    /** Ringkasan penyebab kegagalan, mis. "SocketException ×12 · IOException ×3". */
    @Synchronized
    fun sebabRingkas(): String = sebab.entries
        .sortedByDescending { it.value }
        .joinToString(" · ") { "${it.key} ×${it.value}" }

    /** Catatan lain (status, kode pairing, galat) — tidak dihitung sebagai perintah. */
    @Synchronized
    fun catatan(teks: String) {
        tambah("·", teks)
    }

    /** True bila tidak ada satu pun perintah yang pernah terkirim. */
    @Synchronized
    fun tidakAdaPerintah(): Boolean = terkirim == 0

    /** Ringkasan satu baris untuk laporan: arah + jumlahnya jelas. */
    @Synchronized
    fun ringkasan(): String =
        "perintah terkirim $terkirim · dijawab $dijawab · data dari layar $diterima" +
            (if (gagalKirim > 0) " · gagal kirim $gagalKirim" else "") +
            (if (denyutGagal > 0) " · denyut gagal $denyutGagal" else "") +
            (if (gagalKirim > 0 && sebab.isNotEmpty()) " · sebab ${sebabRingkas()}" else "")

    /** Isi jejak yang siap ditampilkan/dilaporkan (terlama → terbaru). */
    @Synchronized
    fun hasil(): List<String> = baris.map { it.teks() }

    /** Dipakai saat sambungan dibuat ulang dari nol (bukan sekadar putus sebentar). */
    @Synchronized
    fun bersihkan() {
        baris.clear()
        terkirim = 0
        dijawab = 0
        diterima = 0
        denyutGagal = 0
        gagalKirim = 0
        sebab.clear()
    }

    /**
     * Mengambil nama galat dari teks alasan, mis.
     * "sambungan menulis gagal (SocketException: broken pipe)" →
     * "SocketException: broken pipe".
     *
     * Teks tanpa kurung (laporan dari versi lama) dihitung sebagai
     * "tanpa keterangan" — tetap muncul di ringkasan, jadi tidak ada laporan
     * yang hilang.
     */
    internal fun sebabDari(alasan: String): String {
        val buka = alasan.indexOf('(')
        val tutup = alasan.lastIndexOf(')')
        if (buka < 0 || tutup <= buka + 1) return "tanpa keterangan"
        return alasan.substring(buka + 1, tutup).trim().ifBlank { "tanpa keterangan" }
    }

    private fun tambah(panah: String, isi: String) {
        val akhir = baris.lastOrNull()
        if (akhir != null && akhir.panah == panah && akhir.isi == isi) {
            akhir.ulang += 1
            return
        }
        baris.add(Baris(panah, isi))
        while (baris.size > batas) baris.removeAt(0)
    }
}
