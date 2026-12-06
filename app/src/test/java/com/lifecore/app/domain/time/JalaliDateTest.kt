package com.lifecore.app.domain.time

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class JalaliDateTest {
    @Test
    fun `known gregorian dates map to expected jalali dates`() {
        assertEquals(JalaliDate(1403, 1, 1), JalaliDate.from(LocalDate.of(2024, 3, 20)))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate.from(LocalDate.of(2025, 3, 21)))
        assertEquals(JalaliDate(1357, 11, 22), JalaliDate.from(LocalDate.of(1979, 2, 11)))
    }

    @Test
    fun `round trip preserves the gregorian date`() {
        val samples = listOf(
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2024, 3, 20),
            LocalDate.of(2024, 12, 31),
            LocalDate.of(2025, 6, 15),
            LocalDate.of(2026, 12, 6),
            LocalDate.of(2000, 2, 29),
        )
        samples.forEach { date ->
            assertEquals(date, JalaliDate.from(date).toLocalDate())
        }
    }

    @Test
    fun `consecutive days stay consecutive across a year boundary`() {
        var date = LocalDate.of(2024, 3, 15)
        repeat(20) {
            val jalali = JalaliDate.from(date)
            assertEquals(date, jalali.toLocalDate())
            date = date.plusDays(1)
        }
    }

    @Test
    fun `persian digits are applied per character`() {
        assertEquals("۱۴۰۳", toPersianDigits(1403))
        assertEquals("۰۱:۰۵", formatMinuteOfDay(65))
        assertEquals("۲۴:۰۰", formatMinuteOfDay(1440))
    }

    @Test
    fun `duration formatting covers hours and minutes`() {
        assertEquals("۴۵ دقیقه", formatDuration(45))
        assertEquals("۲ ساعت", formatDuration(120))
        assertEquals("۱ ساعت و ۳۰ دقیقه", formatDuration(90))
        assertEquals("۰ دقیقه", formatDuration(0))
    }
}