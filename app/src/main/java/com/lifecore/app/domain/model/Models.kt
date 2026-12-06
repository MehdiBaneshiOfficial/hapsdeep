package com.lifecore.app.domain.model

import java.time.LocalDate

/**
 * A manual schedule item. Times are stored as minutes from midnight to avoid
 * timezone/DST ambiguity for an activity that always belongs to one local day.
 */
data class Activity(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val category: ActivityCategory = ActivityCategory.PERSONAL,
    val date: LocalDate,
    val startMinute: Int,
    val endMinute: Int,
    val priority: ActivityPriority = ActivityPriority.MEDIUM,
    val status: ActivityStatus = ActivityStatus.PENDING,
    val createdAt: Long = 0L,
) {
    val durationMinutes: Int
        get() = (endMinute - startMinute).coerceAtLeast(0)

    val isCompleted: Boolean
        get() = status == ActivityStatus.COMPLETED
}

data class ActivityConflict(
    val firstId: Long,
    val secondId: Long,
    val overlapStartMinute: Int,
    val overlapEndMinute: Int,
)

data class DailyGoal(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val targetQuantity: Int? = null,
    val currentProgress: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L,
) {
    val progressFraction: Float
        get() {
            val target = targetQuantity ?: return if (isCompleted) 1f else 0f
            if (target <= 0) return if (isCompleted) 1f else 0f
            return (currentProgress.toFloat() / target).coerceIn(0f, 1f)
        }
}

data class DashboardSummary(
    val date: LocalDate,
    val totalActivities: Int = 0,
    val completedActivities: Int = 0,
    val pendingActivities: Int = 0,
    val skippedActivities: Int = 0,
    val plannedMinutes: Int = 0,
    val progressPercent: Int = 0,
    val nextActivity: Activity? = null,
    val conflicts: List<ActivityConflict> = emptyList(),
)