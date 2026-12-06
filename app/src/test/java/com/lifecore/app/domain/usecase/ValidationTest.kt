package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.DailyGoal
import com.lifecore.app.domain.model.GoalDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ValidationTest {
    private val day = LocalDate.of(2024, 5, 1)

    @Test
    fun `activity title is required`() {
        assertEquals(
            ValidationError.TITLE_REQUIRED,
            ActivityValidator.validate(ActivityDraft(title = "  ", date = day)),
        )
    }

    @Test
    fun `activity end must be after start`() {
        assertEquals(
            ValidationError.INVALID_TIME_RANGE,
            ActivityValidator.validate(
                ActivityDraft(title = "x", date = day, startMinute = 600, endMinute = 600),
            ),
        )
        assertNull(
            ActivityValidator.validate(
                ActivityDraft(title = "x", date = day, startMinute = 600, endMinute = 660),
            ),
        )
    }

    @Test
    fun `activity times must stay inside the day`() {
        assertEquals(
            ValidationError.INVALID_TIME_RANGE,
            ActivityValidator.validate(
                ActivityDraft(title = "x", date = day, startMinute = 1440, endMinute = 1500),
            ),
        )
        assertNull(
            ActivityValidator.validate(
                ActivityDraft(title = "x", date = day, startMinute = 1380, endMinute = 1440),
            ),
        )
    }

    @Test
    fun `goal target must be positive`() {
        assertEquals(
            ValidationError.INVALID_TARGET,
            GoalValidator.validate(GoalDraft(title = "g", date = day, targetQuantity = 0)),
        )
    }

    @Test
    fun `goal progress cannot exceed target`() {
        assertEquals(
            ValidationError.INVALID_PROGRESS,
            GoalValidator.validate(
                GoalDraft(title = "g", date = day, targetQuantity = 5, currentProgress = 6),
            ),
        )
        assertNull(
            GoalValidator.validate(
                GoalDraft(title = "g", date = day, targetQuantity = 5, currentProgress = 5),
            ),
        )
    }

    @Test
    fun `goal progress fraction is clamped`() {
        val goal = DailyGoal(title = "g", date = day, targetQuantity = 4, currentProgress = 2)
        assertEquals(0.5f, goal.progressFraction, 0.0001f)
        assertEquals(1f, goal.copy(currentProgress = 9).progressFraction, 0.0001f)
        assertEquals(1f, goal.copy(targetQuantity = null, isCompleted = true).progressFraction, 0.0001f)
        assertEquals(0f, goal.copy(targetQuantity = null, isCompleted = false).progressFraction, 0.0001f)
    }
}