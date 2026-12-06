package com.lifecore.app.domain.model

import java.time.LocalDate

/** Editable activity fields. ID = 0 means a new activity. */
data class ActivityDraft(
    val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    val category: ActivityCategory = ActivityCategory.PERSONAL,
    val date: LocalDate,
    val startMinute: Int = 9 * 60,
    val endMinute: Int = 10 * 60,
    val priority: ActivityPriority = ActivityPriority.MEDIUM,
    val status: ActivityStatus = ActivityStatus.PENDING,
    val createdAt: Long = 0L,
)

data class GoalDraft(
    val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    val date: LocalDate,
    val targetQuantity: Int? = null,
    val currentProgress: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L,
)

fun Activity.toDraft(): ActivityDraft = ActivityDraft(
    id = id,
    title = title,
    description = description,
    category = category,
    date = date,
    startMinute = startMinute,
    endMinute = endMinute,
    priority = priority,
    status = status,
    createdAt = createdAt,
)

fun DailyGoal.toDraft(): GoalDraft = GoalDraft(
    id = id,
    title = title,
    description = description,
    date = date,
    targetQuantity = targetQuantity,
    currentProgress = currentProgress,
    isCompleted = isCompleted,
    createdAt = createdAt,
)