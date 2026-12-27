package com.tanwir.studio.remote

import java.io.EOFException
import java.io.InputStream
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test pembaca baris remote (Iterasi 83).
 *
 * `BufferedReader.readLine()` menyimpan potongan baris di variabel lokal; bila
 * soket ber-timeout di tengah baris, potongan itu hilang dan sisa barisnya
 * terbaca sebagai JSON rusak. Itulah sebabnya data layar "kadang rusak" lalu
 * remote menyambung ulang terus. Uji ini mengunci perbaikan tersebut.
 */
class PembacaBarisTest {

    /** Sumber data berskrip: potongan byte, jeda (timeout), atau galat. */
    private class AliranBerskrip(private vararg val langkah: Any) : InputStream() {
        private var i = 0
        private var buf: ByteArray = ByteArray(0)
        private var pos = 0

        override fun read(): Int = error("tidak dipakai")

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            while (true) {
                if (pos >= buf.size) {
                    if (i >= langkah.size) return -1
                    when (val l = langkah[i++]) {
                        is ByteArray -> { buf = l; pos = 0 }
                        is String -> throw SocketTimeoutException(l)
                        is Throwable -> throw l
                        else -> error("langkah tak dikenal")
                    }
                    continue
                }
                val n = minOf(len, buf.size - pos)
                System.arraycopy(buf, pos, b, off, n)
                pos += n
                return n
            }
        }
    }

    @Test
    fun baris_utuh_kembali_tanpa_enter() {
        val pembaca = PembacaBaris(AliranBerskrip("{\"index\":1}\n".toByteArray()))
        assertEquals("{\"index\":1}", pembaca.baris())
    }

    @Test
    fun dua_baris_dalam_satu_bacaan_dipisah_benar() {
        val pembaca = PembacaBaris(AliranBerskrip("a\nb\n".toByteArray()))
        assertEquals("a", pembaca.baris())
        assertEquals("b", pembaca.baris())
    }

    @Test
    fun enter_windows_dibuang() {
        val pembaca = PembacaBaris(AliranBerskrip("satu\r\ndua\r\n".toByteArray()))
        assertEquals("satu", pembaca.baris())
        assertEquals("dua", pembaca.baris())
    }

    /**
     * Kasus inti: timeout di tengah baris (persis yang dulu merusak JSON).
     * Potongan harus disimpan, dan baris berikutnya tetap utuh.
     */
    @Test
    fun timeout_di_tengah_baris_tidak_membuang_potongan() {
        val pembaca = PembacaBaris(
            AliranBerskrip(
                "{\"index\":2,\"to".toByteArray(),
                "jeda",
                "tal\":9}\n".toByteArray()
            )
        )
        var timeout = false
        try {
            pembaca.baris()
        } catch (e: SocketTimeoutException) {
            timeout = true
        }
        assertTrue("bacaan pertama harus timeout", timeout)
        assertEquals("{\"index\":2,\"total\":9}", pembaca.baris())
    }

    @Test
    fun sambungan_habis_di_tengah_baris_dilempar_sebagai_eof() {
        val pembaca = PembacaBaris(AliranBerskrip("{\"setengah\":".toByteArray()))
        assertTrue(
            runCatching { pembaca.baris() }.exceptionOrNull() is EOFException
        )
    }

    @Test
    fun baris_panjang_gambar_kamera_utuh() {
        val isi = "x".repeat(80_000)
        val pembaca = PembacaBaris(AliranBerskrip((isi + "\n").toByteArray()))
        assertEquals(80_000, pembaca.baris().length)
    }

    @Test
    fun banyak_baris_besar_dibaca_berurutan() {
        val satu = "a".repeat(20_000)
        val dua = "b".repeat(20_000)
        val pembaca = PembacaBaris(AliranBerskrip(("$satu\n$dua\n").toByteArray()))
        assertEquals(satu, pembaca.baris())
        assertEquals(dua, pembaca.baris())
    }
}
