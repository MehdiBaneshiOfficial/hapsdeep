package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class CalculateDashboardSummaryUseCaseTest {
    private val useCase = CalculateDashboardSummaryUseCase()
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
    fun `counts and planned minutes are aggregated`() {
        val summary = useCase(
            listOf(
                activity(1, 540, 600, ActivityStatus.COMPLETED),
                activity(2, 600, 660),
                activity(3, 660, 720, ActivityStatus.SKIPPED),
            ),
            LocalDateTime.of(2024, 5, 1, 9, 0),
        )
        assertEquals(3, summary.totalActivities)
        assertEquals(1, summary.completedActivities)
        assertEquals(1, summary.pendingActivities)
        assertEquals(1, summary.skippedActivities)
        assertEquals(180, summary.plannedMinutes)
        assertEquals(33, summary.progressPercent)
    }

    @Test
    fun `next activity is the earliest pending one at or after now`() {
        val summary = useCase(
            listOf(
                activity(1, 540, 600),
                activity(2, 700, 760),
            ),
            LocalDateTime.of(2024, 5, 1, 10, 0),
        )
        assertEquals(2L, summary.nextActivity?.id)
    }

    @Test
    fun `no next activity when everything has passed`() {
        val summary = useCase(
            listOf(activity(1, 540, 600)),
            LocalDateTime.of(2024, 5, 1, 23, 0),
        )
        assertNull(summary.nextActivity)
    }

    @Test
    fun `empty day yields zero progress`() {
        val summary = useCase(emptyList(), LocalDateTime.of(2024, 5, 1, 12, 0))
        assertEquals(0, summary.totalActivities)
        assertEquals(0, summary.progressPercent)
        assertEquals(0, summary.plannedMinutes)
        assertNull(summary.nextActivity)
    }

    @Test
    fun `conflicts are exposed on the summary`() {
        val summary = useCase(
            listOf(activity(1, 600, 660), activity(2, 630, 690)),
            LocalDateTime.of(2024, 5, 1, 9, 0),
        )
        assertEquals(1, summary.conflicts.size)
    }
}