package com.tanwir.majelisdisplay.util

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object HijriDateFormatter {

    private val monthNames = listOf(
        "Muharam", "Safar", "Rabiul Awal", "Rabiul Akhir",
        "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    /** Mengembalikan teks tanggal Hijriah, mis. "12 Jumadil Awal 1447 H", atau "" bila tidak didukung. */
    fun format(date: java.time.LocalDate): String = try {
        val hijri = java.time.chrono.HijrahDate.from(date)
        val day = hijri.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
        val month = hijri.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)
        val year = hijri.get(java.time.temporal.ChronoField.YEAR)
        "$day ${monthNames.getOrElse(month - 1) { "" }} $year H"
    } catch (e: Exception) {
        ""
    }
}

object Format {
    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val locale: Locale = Locale("in", "ID")

    private fun zdt(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone)

    fun dateLong(millis: Long): String =
        DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale).format(zdt(millis))

    fun dateShort(millis: Long): String =
        DateTimeFormatter.ofPattern("d MMM yyyy", locale).format(zdt(millis))

    fun timeShort(millis: Long): String =
        DateTimeFormatter.ofPattern("HH:mm", locale).format(zdt(millis))

    fun dateAndTime(millis: Long): String =
        DateTimeFormatter.ofPattern("EEEE, d MMM yyyy • HH:mm", locale).format(zdt(millis))
}

/** Teks hitung mundur dari selisih milidetik, mis. "2 hari 3 jam lagi". */
fun formatCountdown(diffMillis: Long): String {
    val totalSec = diffMillis / 1000
    val d = totalSec / 86400
    val h = (totalSec % 86400) / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return when {
        d > 0 -> "$d hari $h jam lagi"
        h > 0 -> "$h jam $m menit lagi"
        m > 0 -> "$m menit $s detik lagi"
        else -> "$s detik lagi"
    }
}

private val POLA_HH_MM = Regex("^([01]?[0-9]|2[0-3]):([0-5][0-9])$")

/**
 * Membaca jam "HH:mm" secara ketat.
 *
 * Catatan audit: `LocalTime.parse` dengan pola "HH:mm" memakai SMART resolver
 * sehingga "24:00" diterima dan diam-diam berubah menjadi 00:00, sementara
 * "07:30:00" juga bisa lolos. Sekarang format diperiksa lebih dulu agar nilai
 * aneh tidak pernah masuk ke jadwal acara.
 */
fun parseHhMm(value: String): LocalTime? {
    val teks = value.trim()
    if (!POLA_HH_MM.matches(teks)) return null
    val jam = teks.substringBefore(":").toInt()
    val menit = teks.substringAfter(":").toInt()
    return LocalTime.of(jam, menit)
}

/**
 * Membaca "HH:mm" menjadi pasangan (jam, menit). Dipakai pemilih jam Tanwir
 * supaya isian jam tidak mungkin salah format.
 */
fun uraiHhMm(value: String): Pair<Int, Int>? =
    parseHhMm(value)?.let { waktu -> waktu.hour to waktu.minute }

/**
 * Pesan teks berjalan bersifat terjadwal bila jam mulai & jam selesai diisi.
 * Bila salah satu/duanya kosong, pesan selalu aktif.
 */
fun isWithinSchedule(start: String, end: String, now: LocalTime): Boolean {
    val s = parseHhMm(start) ?: return true
    val e = parseHhMm(end) ?: return true
    return if (e > s) now >= s && now <= e else now >= s || now <= e
}
