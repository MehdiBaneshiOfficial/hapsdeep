package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.DashboardSummary
import java.time.LocalDateTime

class CalculateDashboardSummaryUseCase {
    operator fun invoke(
        activities: List<Activity>,
        now: LocalDateTime,
    ): DashboardSummary {
        val total = activities.size
        val completed = activities.count { it.status == ActivityStatus.COMPLETED }
        val pending = activities.count { it.status == ActivityStatus.PENDING }
        val skipped = activities.count { it.status == ActivityStatus.SKIPPED }
        val progressPercent = if (total == 0) 0 else ((completed * 100f) / total).toInt()
        val currentMinute = now.hour * 60 + now.minute

        val next = activities
            .asSequence()
            .filter { it.status == ActivityStatus.PENDING && it.startMinute >= currentMinute }
            .minWithOrNull(compareBy<Activity> { it.startMinute }.thenBy { it.priority.ordinal })

        return DashboardSummary(
            date = now.toLocalDate(),
            totalActivities = total,
            completedActivities = completed,
            pendingActivities = pending,
            skippedActivities = skipped,
            plannedMinutes = activities.sumOf { it.durationMinutes },
            progressPercent = progressPercent,
            nextActivity = next,
            conflicts = TimelineConflictDetector.detect(activities),
        )
    }
}