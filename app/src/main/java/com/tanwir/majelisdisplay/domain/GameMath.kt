package com.tanwir.majelisdisplay.domain

/**
 * Matematika roda undian (lucky wheel): menentukan pemenang dari sudut roda.
 *
 * Konvensi gambar (lihat `WheelSlideCanvas`): segmen ke-0 mulai pada sudut
 * [angleDeg] diukur **searah jarum jam dari pukul 3** (sudut 0 pada kanvas
 * Compose), tiap segmen melebar `360/count` derajat. Penunjuk tetap berada di
 * **atas roda** = 270° pada sistem sudut tersebut.
 */
object WheelMath {

    /** Sudut penunjuk pada kanvas (atas roda, searah jarum jam dari pukul 3). */
    const val POINTER_DEG = 270f

    /** Indeks pemenang untuk [angleDeg] (sudut rotasi roda) pada [count] segmen. */
    fun indexAt(angleDeg: Float, count: Int): Int {
        if (count <= 0) return 0
        val normalized = ((angleDeg % 360f) + 360f) % 360f
        // Derajat dari awal segmen ke-0 (berputar searah jarum jam) sampai penunjuk.
        val fromPointer = (((POINTER_DEG - normalized) % 360f) + 360f) % 360f
        return ((fromPointer / 360f) * count).toInt().coerceIn(0, count - 1)
    }
}

/** Kodek hitungan suara slide VOTE: CSV "3,5,0,2". */
object VoteCodec {

    fun parse(raw: String): List<Int> =
        if (raw.isBlank()) emptyList()
        else raw.split(',').mapNotNull { it.trim().toIntOrNull()?.coerceAtLeast(0) }

    fun encode(counts: List<Int>): String = counts.joinToString(",")

    /** Tambah satu suara pada [index]. */
    fun addVote(raw: String, index: Int): String {
        val counts = parse(raw).toMutableList()
        while (counts.size <= index) counts.add(0)
        counts[index] = counts[index] + 1
        return encode(counts)
    }

    /** Total suara saat ini. */
    fun total(raw: String): Int = parse(raw).sum()

    /** Persentase suara untuk [index] (0..1) relatif terhadap total. */
    fun fraction(raw: String, index: Int): Float {
        val counts = parse(raw)
        val sum = counts.sum()
        if (sum <= 0) return 0f
        return (counts.getOrNull(index) ?: 0).toFloat() / sum
    }
}
