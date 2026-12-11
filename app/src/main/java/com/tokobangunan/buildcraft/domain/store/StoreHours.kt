package com.tokobangunan.buildcraft.domain.store

/**
 * Satu rentang jam buka mingguan dari Places (`OpeningHours.getPeriods()`).
 * Hari: 0 = Minggu … 6 = Sabtu (urutan `DayOfWeek` Places). [closeDay]/[closeMinute] null =
 * buka 24 jam (Places mengirim satu periode tanpa jam tutup).
 */
data class OpenPeriod(val openDay: Int, val openMinute: Int, val closeDay: Int?, val closeMinute: Int?)

/** Status buka toko pada saat tertentu, siap ditampilkan. */
sealed interface OpenStatus {
    data object Always : OpenStatus
    /** Buka; tutup pada [closeDay] [closeMinute] (hari 0–6, menit sejak 00.00). */
    data class OpenUntil(val closeDay: Int, val closeMinute: Int, val closesToday: Boolean) : OpenStatus
    /** Tutup; buka lagi pada [openDay] [openMinute]. */
    data class ClosedUntil(val openDay: Int, val openMinute: Int, val opensToday: Boolean) : OpenStatus
    data object Unknown : OpenStatus
}

object StoreHoursMath {
    private const val WEEK = 7 * 24 * 60
    private val DAY_SHORT = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    /**
     * @param day hari lokal toko (0 = Minggu), [minute] menit sejak 00.00 waktu lokal toko.
     */
    fun status(periods: List<OpenPeriod>?, day: Int, minute: Int): OpenStatus {
        if (periods.isNullOrEmpty()) return OpenStatus.Unknown
        if (periods.any { it.closeDay == null || it.closeMinute == null }) return OpenStatus.Always
        val now = day * 24 * 60 + minute
        // Rentang [start, end) dalam menit-minggu; yang melewati Sabtu→Minggu dibungkus.
        val ranges = periods.map { p ->
            val start = p.openDay * 24 * 60 + p.openMinute
            var end = p.closeDay!! * 24 * 60 + p.closeMinute!!
            if (end <= start) end += WEEK
            start to end
        }
        for ((start, end) in ranges) {
            for (shift in intArrayOf(0, -WEEK)) {
                val s = start + shift
                val e = end + shift
                if (now in s until e) {
                    val close = ((e % WEEK) + WEEK) % WEEK
                    val closeDay = close / (24 * 60)
                    return OpenStatus.OpenUntil(closeDay, close % (24 * 60), closesToday = closeDay == day && e - now < 24 * 60)
                }
            }
        }
        val next = ranges.minOf { (start, _) -> ((start - now) % WEEK + WEEK) % WEEK }
        val at = (now + next) % WEEK
        val openDay = at / (24 * 60)
        return OpenStatus.ClosedUntil(openDay, at % (24 * 60), opensToday = openDay == day && next < 24 * 60)
    }

    /** "Buka 24 jam", "Buka hingga 21.00", "Tutup • buka Sen 09.00", atau null bila tidak diketahui. */
    fun label(status: OpenStatus): String? = when (status) {
        OpenStatus.Always -> "Buka 24 jam"
        is OpenStatus.OpenUntil ->
            "Buka hingga " + (if (status.closesToday) "" else DAY_SHORT[status.closeDay] + " ") + hhmm(status.closeMinute)
        is OpenStatus.ClosedUntil ->
            "Tutup • buka " + (if (status.opensToday) "" else DAY_SHORT[status.openDay] + " ") + hhmm(status.openMinute)
        OpenStatus.Unknown -> null
    }

    /**
     * (hari 0–6 dengan 0 = Minggu, menit sejak 00.00) pada zona toko: [utcOffsetMinutes] dari Places,
     * atau offset perangkat bila Places tidak mengirimnya.
     */
    fun localDayMinute(nowEpochMs: Long, utcOffsetMinutes: Int): Pair<Int, Int> {
        val minutes = Math.floorDiv(nowEpochMs, 60_000L) + utcOffsetMinutes
        val day = Math.floorMod(Math.floorDiv(minutes, 1440L) + 4L, 7L).toInt() // 1 Jan 1970 = Kamis
        return day to Math.floorMod(minutes, 1440L).toInt()
    }

    private fun hhmm(minute: Int): String = "%02d.%02d".format(minute / 60, minute % 60)
}
