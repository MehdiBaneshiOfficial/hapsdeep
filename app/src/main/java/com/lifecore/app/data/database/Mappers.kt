package com.lifecore.app.data.database

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.DailyGoal

fun ActivityEntity.toDomain(): Activity = Activity(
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

fun Activity.toEntity(): ActivityEntity = ActivityEntity(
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

fun DailyGoalEntity.toDomain(): DailyGoal = DailyGoal(
    id = id,
    title = title,
    description = description,
    date = date,
    targetQuantity = targetQuantity,
    currentProgress = currentProgress,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

fun DailyGoal.toEntity(): DailyGoalEntity = DailyGoalEntity(
    id = id,
    title = title,
    description = description,
    date = date,
    targetQuantity = targetQuantity,
    currentProgress = currentProgress,
    isCompleted = isCompleted,
    createdAt = createdAt,
)