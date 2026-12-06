package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TimelineConflictDetectorTest {
    private val day = LocalDate.of(2024, 5, 1)

    private fun activity(
        id: Long,
        start: Int,
        end: Int,
        status: ActivityStatus = ActivityStatus.PENDING,
    ) = Activity(
        id = id,
        title = "a$id",
        date = day,
        startMinute = start,
        endMinute = end,
        status = status,
    )

    @Test
    fun `overlapping activities are reported`() {
        val conflicts = TimelineConflictDetector.detect(
            listOf(activity(1, 600, 660), activity(2, 630, 690)),
        )
        assertEquals(1, conflicts.size)
        assertEquals(630, conflicts.first().overlapStartMinute)
        assertEquals(660, conflicts.first().overlapEndMinute)
    }

    @Test
    fun `adjacent activities do not conflict`() {
        val conflicts = TimelineConflictDetector.detect(
            listOf(activity(1, 600, 660), activity(2, 660, 720)),
        )
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `skipped activities are ignored`() {
        val conflicts = TimelineConflictDetector.detect(
            listOf(
                activity(1, 600, 660),
                activity(2, 630, 690, ActivityStatus.SKIPPED),
            ),
        )
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `three overlapping activities produce all pairs`() {
        val conflicts = TimelineConflictDetector.detect(
            listOf(
                activity(1, 600, 660),
                activity(2, 620, 680),
                activity(3, 640, 700),
            ),
        )
        assertEquals(3, conflicts.size)
    }

    @Test
    fun `empty input yields no conflicts`() {
        assertTrue(TimelineConflictDetector.detect(emptyList()).isEmpty())
    }
}