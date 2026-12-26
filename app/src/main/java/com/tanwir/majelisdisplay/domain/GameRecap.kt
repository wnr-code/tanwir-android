package com.tanwir.majelisdisplay.domain

import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Satu baris rekap hasil permainan (undian, voting, papan skor) atau jejak aksi. */
data class RecapRow(
    val slideNumber: Int,
    val type: String,
    val title: String,
    val detail: String,
    val value: String,
    val note: String = "",
    /** Jam aksi (HH:mm) untuk baris jejak; kosong untuk baris hasil. */
    val time: String = "",
    /** Pelaku aksi ("Layar presentasi", nama operator, "Halaman penonton"). */
    val actor: String = "",
    /** Waktu aksi (0 untuk baris hasil yang bukan aksi). */
    val atMillis: Long = 0
)

/** Rentang waktu untuk menyaring jejak aksi pada dialog rekap. */
enum class RecapRange(val label: String, val minutes: Int) {
    SEMUA("Semua waktu", 0),
    M10("10 menit", 10),
    M30("30 menit", 30),
    M60("60 menit", 60)
}

/** Statistik ringkas acara: partisipasi penonton web vs tombol panggung. */
data class GameStats(
    val totalVotes: Int = 0,
    val votesWeb: Int = 0,
    val votesStage: Int = 0,
    val votesRemote: Int = 0,
    val spins: Int = 0,
    val voteResets: Int = 0,
    val scoreChanges: Int = 0,
    val firstActionMillis: Long = 0,
    val lastActionMillis: Long = 0
) {
    /** Lama aktivitas permainan (menit) dari aksi pertama sampai terakhir. */
    val activeMinutes: Int
        get() = if (firstActionMillis <= 0 || lastActionMillis < firstActionMillis) 0
        else ((lastActionMillis - firstActionMillis) / 60_000L).toInt()

    /** Persentase suara yang datang dari HP penonton. */
    val webSharePercent: Int
        get() = if (totalVotes > 0) votesWeb * 100 / totalVotes else 0
}

/** Jejak aksi permainan yang masuk ke rekap (tanpa bergantung pada kelas Room). */
data class GameActionRow(
    val atMillis: Long,
    val actor: String,
    val action: String,
    val detail: String,
    val slideNumber: Int = 0
)

/**
 * Rekap hasil fitur permainan sebuah acara: siapa pemenang undian, berapa suara
 * tiap pilihan voting, dan skor akhir papan skor. Dipakai untuk laporan panitia
 * dan diekspor sebagai CSV (bisa dibuka di Excel/Sheets).
 *
 * Semua perhitungan dilakukan lokal dari data slide — tidak ada jaringan.
 */
/** Penyaring tampilan rekap (tidak mempengaruhi isi CSV yang tetap lengkap). */
enum class RecapFilter(val label: String) {
    SEMUA("Semua"),
    HASIL("Hasil"),
    AKSI("Jejak aksi"),
    UNDIAN("Undian"),
    VOTING("Voting"),
    SKOR("Papan skor")
}

object GameRecap {

    private const val TYPE_WHEEL = "Undian"
    private const val TYPE_VOTE = "Voting"
    private const val TYPE_SCORE = "Papan skor"

    /** Nama peserta roda undian (satu nama per baris pada isi slide). */
    fun wheelNames(slide: SlideEntity): List<String> =
        slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }

    /** Pilihan voting (satu pilihan per baris pada isi slide). */
    fun voteOptions(slide: SlideEntity): List<String> = wheelNames(slide)

    fun build(
        slides: List<SlideEntity>,
        actions: List<GameActionRow> = emptyList()
    ): List<RecapRow> {
        val rows = mutableListOf<RecapRow>()
        slides.forEachIndexed { index, slide ->
            val number = index + 1
            when (slide.layout) {
                SlideLayout.WHEEL -> {
                    val names = wheelNames(slide)
                    val winner = slide.source.trim()
                    rows += RecapRow(
                        slideNumber = number,
                        type = TYPE_WHEEL,
                        title = slide.title.ifBlank { "Roda undian" },
                        detail = "Jumlah peserta",
                        value = names.size.toString(),
                        note = when {
                            winner.isBlank() -> "Belum diundi"
                            else -> "Pemenang: $winner"
                        }
                    )
                }

                SlideLayout.VOTE -> {
                    val options = voteOptions(slide)
                    val counts = VoteCodec.parse(slide.voteCounts)
                    val total = counts.take(options.size).sum()
                    options.forEachIndexed { optionIndex, option ->
                        val count = counts.getOrNull(optionIndex) ?: 0
                        val percent = if (total > 0) (count * 100) / total else 0
                        rows += RecapRow(
                            slideNumber = number,
                            type = TYPE_VOTE,
                            title = slide.title.ifBlank { "Voting" },
                            detail = option,
                            value = count.toString(),
                            note = "$percent% dari $total suara"
                        )
                    }
                    if (options.isEmpty()) {
                        rows += RecapRow(
                            slideNumber = number,
                            type = TYPE_VOTE,
                            title = slide.title.ifBlank { "Voting" },
                            detail = "(belum ada pilihan)",
                            value = "0"
                        )
                    }
                }

                SlideLayout.SCOREBOARD -> {
                    val teamA = slide.teamA.ifBlank { "Tim A" }
                    val teamB = slide.teamB.ifBlank { "Tim B" }
                    rows += RecapRow(
                        slideNumber = number,
                        type = TYPE_SCORE,
                        title = slide.title.ifBlank { "Papan skor" },
                        detail = "Skor akhir",
                        value = "$teamA ${slide.scoreA} : ${slide.scoreB} $teamB",
                        note = slide.subtitle
                    )
                }

                else -> Unit
            }
        }
        // Jejak aksi (kronologis): siapa memutar roda / menambah suara / reset, kapan.
        actions.sortedBy { it.atMillis }.forEach { action ->
            rows += RecapRow(
                slideNumber = action.slideNumber,
                type = "Aksi",
                title = action.action,
                detail = action.detail,
                value = "",
                time = clock(action.atMillis),
                actor = action.actor,
                atMillis = action.atMillis
            )
        }
        return rows
    }

    private fun clock(atMillis: Long): String =
        SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")).format(Date(atMillis))

    /** Menyaring baris rekap untuk ditampilkan di dialog. */
    fun filter(rows: List<RecapRow>, filter: RecapFilter): List<RecapRow> = when (filter) {
        RecapFilter.SEMUA -> rows
        RecapFilter.HASIL -> rows.filter { it.type != "Aksi" }
        RecapFilter.AKSI -> rows.filter { it.type == "Aksi" }
        RecapFilter.UNDIAN -> rows.filter { it.type == TYPE_WHEEL }
        RecapFilter.VOTING -> rows.filter { it.type == TYPE_VOTE }
        RecapFilter.SKOR -> rows.filter { it.type == TYPE_SCORE }
    }

    /**
     * Menyaring jejak aksi berdasarkan rentang waktu terakhir. Baris hasil
     * (undian/papan skor) tetap ditampilkan karena mencerminkan keadaan terakhir.
     */
    fun filterRange(
        rows: List<RecapRow>,
        range: RecapRange,
        now: Long = System.currentTimeMillis()
    ): List<RecapRow> {
        if (range.minutes <= 0) return rows
        val threshold = now - range.minutes * 60_000L
        return rows.filter { it.type != "Aksi" || it.atMillis == 0L || it.atMillis >= threshold }
    }

    /** Statistik partisipasi & aktivitas permainan dari jejak aksi. */
    fun stats(actions: List<GameActionRow>): GameStats {
        if (actions.isEmpty()) return GameStats()
        var web = 0
        var stage = 0
        var remote = 0
        actions.forEach { action ->
            if (action.action.startsWith("Tambah suara")) {
                when {
                    action.actor.contains("penonton", ignoreCase = true) -> web++
                    action.actor.contains("layar", ignoreCase = true) -> stage++
                    else -> remote++
                }
            }
        }
        val sorted = actions.sortedBy { it.atMillis }
        return GameStats(
            totalVotes = web + stage + remote,
            votesWeb = web,
            votesStage = stage,
            votesRemote = remote,
            spins = actions.count {
                it.action.contains("roda", ignoreCase = true) ||
                    it.action.contains("undian", ignoreCase = true)
            },
            voteResets = actions.count { it.action.startsWith("Reset") },
            scoreChanges = actions.count { it.action.startsWith("Ubah skor") },
            firstActionMillis = sorted.first().atMillis,
            lastActionMillis = sorted.last().atMillis
        )
    }

    /**
     * Jumlah suara per menit untuk [minutes] menit terakhir (paling lama di depan),
     * dipakai untuk grafik kecil partisipasi penonton.
     */
    fun votesPerMinute(
        actions: List<GameActionRow>,
        minutes: Int = 30,
        now: Long = System.currentTimeMillis()
    ): List<Int> {
        val span = minutes.coerceIn(1, 120)
        val buckets = IntArray(span)
        actions.forEach { action ->
            if (!action.action.startsWith("Tambah suara")) return@forEach
            val minutesAgo = ((now - action.atMillis) / 60_000L).toInt()
            if (minutesAgo in 0 until span) buckets[span - 1 - minutesAgo]++
        }
        return buckets.toList()
    }

    /** Ringkasan satu baris untuk ditampilkan di dialog (tanpa membuka CSV). */
    fun describe(row: RecapRow): String {
        if (row.type == "Aksi") {
            val who = row.actor.ifBlank { "operator" }
            val at = if (row.time.isBlank()) "" else "${row.time} · "
            val detail = if (row.detail.isBlank()) "" else " — ${row.detail}"
            return "$at$who: ${row.title}$detail"
        }
        val base = "Slide ${row.slideNumber} · ${row.type}: ${row.detail} = ${row.value}"
        return if (row.note.isBlank()) base else "$base (${row.note})"
    }

    /**
     * CSV siap Excel: BOM UTF-8, pemisah koma, semua sel dikutip aman, plus kolom
     * **waktu ekspor** supaya laporan panitia punya jejak kapan rekap dibuat.
     */
    fun toCsv(
        eventName: String,
        rows: List<RecapRow>,
        exportedAtMillis: Long = System.currentTimeMillis(),
        stats: GameStats? = null
    ): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.forLanguageTag("id-ID"))
            .format(Date(exportedAtMillis))
        val builder = StringBuilder()
        builder.append('\uFEFF')
        builder.append(
            listOf(
                "Acara", "Waktu Ekspor", "Waktu", "Operator/Pelaku",
                "Slide", "Tipe", "Judul", "Detail", "Nilai", "Keterangan"
            )
                .joinToString(",") { field(it) }
        ).append("\r\n")
        rows.forEach { row ->
            builder.append(
                listOf(
                    eventName,
                    stamp,
                    row.time,
                    row.actor,
                    row.slideNumber.toString(),
                    row.type,
                    row.title,
                    row.detail,
                    row.value,
                    row.note
                ).joinToString(",") { field(it) }
            ).append("\r\n")
        }
        // Blok ringkasan di bawah tabel: tetap terbaca manusia, tidak merusak kolom.
        if (stats != null && stats.totalVotes + stats.spins + stats.scoreChanges > 0) {
            builder.append("\r\n")
            builder.append(listOf("RINGKASAN", eventName, stamp).joinToString(",") { field(it) })
                .append("\r\n")
            fun summary(label: String, value: String) {
                builder.append(listOf(label, value).joinToString(",") { field(it) }).append("\r\n")
            }
            summary("Total suara masuk", stats.totalVotes.toString())
            summary("Suara dari HP penonton", stats.votesWeb.toString() + " (" + stats.webSharePercent + "%)")
            summary("Suara dari panggung", stats.votesStage.toString())
            summary("Suara dari remote operator", stats.votesRemote.toString())
            summary("Putaran roda undian", stats.spins.toString())
            summary("Reset suara", stats.voteResets.toString())
            summary("Perubahan skor", stats.scoreChanges.toString())
            if (stats.activeMinutes > 0) summary("Aktivitas permainan (menit)", stats.activeMinutes.toString())
        }
        return builder.toString()
    }

    private fun field(value: String): String {
        val safe = value.replace("\r", " ").replace("\n", " ")
        return "\"" + safe.replace("\"", "\"\"") + "\""
    }
}
