package com.example.project.ui.common

import androidx.compose.ui.graphics.Color
import com.example.project.data.entity.StudySessionEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.TimeZone

private val zone: ZoneId = TimeZone.getDefault().toZoneId()
private val today = LocalDate.now(zone)

fun Long.toDate(): LocalDate = Instant.ofEpochSecond(this).atZone(zone).toLocalDate()
fun Long.toYearMonth(): YearMonth = YearMonth.from(this.toDate())

fun YearMonth.toEpochRange(): LongRange {
    val start = this.atDay(1).atStartOfDay(zone).toEpochSecond()
    val end = this.plusMonths(1).atDay(1).atStartOfDay(zone).toEpochSecond()
    return start until end
}

fun LocalDate.toEpochRange(): LongRange {
    val start = this.atStartOfDay(zone).toEpochSecond()
    val end = this.plusDays(1).atStartOfDay(zone).toEpochSecond()
    return start until end
}

fun getTodayEpochRange(): LongRange = today.toEpochRange()
fun getThisWeekEpochRange(): LongRange {
    val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val start = startOfWeek.atStartOfDay(zone).toEpochSecond()
    val end = startOfWeek.plusWeeks(1).atStartOfDay(zone).toEpochSecond()
    return start until end
}

fun getThisMonthEpochRange(): LongRange = YearMonth.now(zone).toEpochRange()

data class Streaks(val current: Int, val longest: Int)

fun calculateStreaks(activeDates: Set<LocalDate>): Streaks {
    if (activeDates.isEmpty()) return Streaks(0, 0)

    var currentStreak = 0
    var date = if (activeDates.contains(today)) today else today.minusDays(1)

    while (activeDates.contains(date)) {
        currentStreak++
        date = date.minusDays(1)
    }

    var longestStreak = 0
    var currentSeq = 0
    var prevDate: LocalDate? = null

    for (activeDate in activeDates.sorted()) {
        if (prevDate?.plusDays(1) == activeDate) {
            currentSeq++
        } else {
            currentSeq = 1
        }
        longestStreak = maxOf(longestStreak, currentSeq)
        prevDate = activeDate
    }

    return Streaks(currentStreak, longestStreak)
}

fun Long.toDuration(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60

    return if (hours > 0) "${hours}h ${minutes}m"
    else if (minutes > 0) "${minutes}m"
    else "${this % 60}s"
}

fun Long?.toRelativeTime(): String {
    if (this == null) return "never"
    val difference = System.currentTimeMillis() / 1000 - this
    return if (difference > 86400) {
        this.toDate().toString()
    } else {
        "${difference.toDuration()} ago"
    }
}

fun List<StudySessionEntity>.aggregateByDate() = this.groupBy { session ->
    session.startEpoch.toDate()
}.mapValues { entry ->
    entry.value.sumOf { it.seconds }
}


// Represent a month as a grid of 7 columns for calendar display,
// with null padding at the beginning and end as needed
fun YearMonth.toCalendarGrid(): List<LocalDate?> {
    val firstDayOfWeek = this.atDay(1).dayOfWeek.value % 7
    val totalDays = this.lengthOfMonth()

    val grid = MutableList<LocalDate?>(42) { null }
    for (i in 0 until totalDays) {
        grid[firstDayOfWeek + i] = this.atDay(i + 1)
    }

    return grid
}

enum class HeatLevel(val color: Color) {
    NONE(Color(0xFFE0E0E0)), // gray
    LOW(Color(0xFFB2FF59)), // light green
    HIGH(Color(0xFF388E3C)) // dark green
}

fun Long?.toHeatLevel(): HeatLevel = when {
    this == 0L || this == null -> HeatLevel.NONE
    this < 3600L -> HeatLevel.LOW
    else -> HeatLevel.HIGH
}