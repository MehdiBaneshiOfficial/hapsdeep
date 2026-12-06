package com.lifecore.app.domain.time

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Pure Gregorian <-> Jalali conversion based on the widely used Jalaali
 * arithmetic algorithm. Keeping this in the domain makes it unit-testable
 * without Android's ICU classes.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
) {
    init {
        require(month in 1..12) { "Jalali month must be between 1 and 12" }
        require(day in 1..31) { "Jalali day must be between 1 and 31" }
    }

    fun longLabel(): String {
        val weekday = persianWeekday(gregorianDayOfWeek())
        return "$weekday ${toPersianDigits(day)} ${PERSIAN_MONTHS[month - 1]} ${toPersianDigits(year)}"
    }

    fun shortLabel(): String =
        "${toPersianDigits(day)} ${PERSIAN_MONTHS[month - 1]} ${toPersianDigits(year)}"

    fun numericLabel(): String =
        listOf(year, month, day).joinToString("/") { toPersianDigits(it) }

    fun toLocalDate(): LocalDate {
        val jy = year + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + ((jy % 33 + 3) / 4) + day
        days += if (month < 7) (month - 1) * 31 else (month - 7) * 30 + 186

        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days -= 1
            gy += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days += 1
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }

        val gd = days + 1
        val monthLengths = intArrayOf(
            31,
            if ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31,
        )
        var gm = 0
        var remaining = gd
        while (gm < 12) {
            val length = monthLengths[gm]
            if (remaining <= length) break
            remaining -= length
            gm += 1
        }
        return LocalDate.of(gy, gm + 1, remaining)
    }

    private fun gregorianDayOfWeek(): DayOfWeek = toLocalDate().dayOfWeek

    companion object {
        val PERSIAN_MONTHS = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
        )

        fun from(date: LocalDate): JalaliDate {
            val gy = date.year
            val gm = date.monthValue
            val gd = date.dayOfMonth
            val daysBeforeMonth = intArrayOf(
                0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334,
            )
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) -
                ((gy2 + 99) / 100) + ((gy2 + 399) / 400) +
                gd + daysBeforeMonth[gm - 1]
            var jy = -1595 + (33 * (days / 12053))
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                jy += (days - 1) / 365
                days = (days - 1) % 365
            }
            return if (days < 186) {
                JalaliDate(jy, 1 + days / 31, 1 + days % 31)
            } else {
                JalaliDate(jy, 7 + (days - 186) / 30, 1 + (days - 186) % 30)
            }
        }

        fun persianWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
            DayOfWeek.SATURDAY -> "شنبه"
            DayOfWeek.SUNDAY -> "یکشنبه"
            DayOfWeek.MONDAY -> "دوشنبه"
            DayOfWeek.TUESDAY -> "سه‌شنبه"
            DayOfWeek.WEDNESDAY -> "چهارشنبه"
            DayOfWeek.THURSDAY -> "پنجشنبه"
            DayOfWeek.FRIDAY -> "جمعه"
        }
    }
}

/** Converts Latin digits to Persian digits for display. */
fun toPersianDigits(value: Number): String = toPersianDigits(value.toString())

/** String overload: converts Latin digits in [source] to Persian digits. */
fun toPersianDigits(source: String): String {
    val builder = StringBuilder(source.length)
    for (character in source) {
        builder.append(
            when (character) {
                '0' -> '۰'
                '1' -> '۱'
                '2' -> '۲'
                '3' -> '۳'
                '4' -> '۴'
                '5' -> '۵'
                '6' -> '۶'
                '7' -> '۷'
                '8' -> '۸'
                '9' -> '۹'
                else -> character
            },
        )
    }
    return builder.toString()
}

fun formatMinuteOfDay(minute: Int): String {
    val normalized = minute.coerceIn(0, 1440)
    if (normalized == 1440) return "۲۴:۰۰"
    val hour = normalized / 60
    val minutePart = normalized % 60
    return "${toPersianDigits(hour.toString().padStart(2, '0'))}:${
        toPersianDigits(minutePart.toString().padStart(2, '0'))
    }"
}

fun formatDuration(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val hours = safe / 60
    val remaining = safe % 60
    return when {
        hours > 0 && remaining > 0 -> "${toPersianDigits(hours)} ساعت و ${toPersianDigits(remaining)} دقیقه"
        hours > 0 -> "${toPersianDigits(hours)} ساعت"
        else -> "${toPersianDigits(remaining)} دقیقه"
    }
}