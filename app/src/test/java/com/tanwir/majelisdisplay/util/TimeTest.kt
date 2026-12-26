package com.tanwir.majelisdisplay.util

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM pertama (Iterasi 48) untuk logika jam & jadwal yang dipakai
 * pemilih jam Tanwir, form agenda, dan jadwal teks berjalan.
 */
class TimeTest {

    @Test
    fun parseHhMm_menerima_format_yang_benar() {
        assertEquals(LocalTime.of(7, 30), parseHhMm("07:30"))
        assertEquals(LocalTime.of(0, 0), parseHhMm("00:00"))
        assertEquals(LocalTime.of(23, 59), parseHhMm("23:59"))
        // Spasi di tepi dimaafkan, jam satu digit tetap boleh.
        assertEquals(LocalTime.of(16, 5), parseHhMm(" 16:05 "))
        assertEquals(LocalTime.of(7, 30), parseHhMm("7:30"))
    }

    @Test
    fun parseHhMm_menolak_format_yang_salah() {
        assertNull(parseHhMm(""))
        assertNull(parseHhMm("7.30"))
        assertNull(parseHhMm("24:00"))
        assertNull(parseHhMm("07:60"))
        assertNull(parseHhMm("jam tujuh"))
        assertNull(parseHhMm("07:30:00"))
    }

    @Test
    fun uraiHhMm_mengembalikan_pasangan_jam_menit() {
        assertEquals(7 to 30, uraiHhMm("07:30"))
        assertEquals(0 to 5, uraiHhMm("00:05"))
        assertEquals(23 to 59, uraiHhMm("23:59"))
        assertNull(uraiHhMm("abc"))
        assertNull(uraiHhMm("99:99"))
    }

    @Test
    fun jadwal_kosong_selalu_aktif() {
        assertTrue(isWithinSchedule("", "", LocalTime.NOON))
        assertTrue(isWithinSchedule("08:00", "", LocalTime.NOON))
        assertTrue(isWithinSchedule("", "10:00", LocalTime.NOON))
    }

    @Test
    fun jadwal_biasa_mengikuti_jam() {
        assertTrue(isWithinSchedule("08:00", "12:00", LocalTime.of(8, 0)))
        assertTrue(isWithinSchedule("08:00", "12:00", LocalTime.NOON))
        assertTrue(isWithinSchedule("08:00", "12:00", LocalTime.of(12, 0)))
        assertFalse(isWithinSchedule("08:00", "12:00", LocalTime.of(12, 1)))
        assertFalse(isWithinSchedule("08:00", "12:00", LocalTime.of(7, 59)))
    }

    @Test
    fun jadwal_yang_melewati_tengah_malam() {
        // 22:00–02:00 aktif lewat tengah malam, tidak aktif sore hari.
        assertTrue(isWithinSchedule("22:00", "02:00", LocalTime.of(23, 30)))
        assertTrue(isWithinSchedule("22:00", "02:00", LocalTime.of(1, 0)))
        assertTrue(isWithinSchedule("22:00", "02:00", LocalTime.of(22, 0)))
        assertFalse(isWithinSchedule("22:00", "02:00", LocalTime.of(15, 0)))
    }

    @Test
    fun hitung_mundur_terbaca_manusiawi() {
        assertTrue(formatCountdown(2 * 3600 * 1000L).contains("2 jam"))
        assertTrue(formatCountdown(90 * 1000L).contains("1 menit"))
        assertEquals("0 detik lagi", formatCountdown(0))
    }
}
