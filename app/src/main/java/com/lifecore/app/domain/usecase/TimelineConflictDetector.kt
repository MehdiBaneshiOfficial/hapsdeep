package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityConflict

object TimelineConflictDetector {
    /**
     * Two activities conflict when their half-open intervals intersect.
     * End-to-start adjacency is not a conflict. Skipped activities are excluded
     * because they are no longer part of the planned day.
     */
    fun detect(activities: List<Activity>): List<ActivityConflict> {
        val active = activities
            .filter { it.status != com.lifecore.app.domain.model.ActivityStatus.SKIPPED }
            .sortedWith(compareBy<Activity> { it.startMinute }.thenBy { it.endMinute })
        val conflicts = mutableListOf<ActivityConflict>()
        for (firstIndex in active.indices) {
            val first = active[firstIndex]
            for (secondIndex in firstIndex + 1 until active.size) {
                val second = active[secondIndex]
                if (second.startMinute >= first.endMinute) break
                val overlapStart = maxOf(first.startMinute, second.startMinute)
                val overlapEnd = minOf(first.endMinute, second.endMinute)
                if (overlapStart < overlapEnd) {
                    conflicts += ActivityConflict(
                        firstId = first.id,
                        secondId = second.id,
                        overlapStartMinute = overlapStart,
                        overlapEndMinute = overlapEnd,
                    )
                }
            }
        }
        return conflicts
    }
}