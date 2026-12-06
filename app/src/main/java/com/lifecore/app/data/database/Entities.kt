package com.lifecore.app.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lifecore.app.domain.model.ActivityCategory
import com.lifecore.app.domain.model.ActivityPriority
import com.lifecore.app.domain.model.ActivityStatus
import java.time.LocalDate

@Entity(
    tableName = "activities",
    indices = [
        Index(value = ["date"]),
        Index(value = ["date", "startMinute"]),
        Index(value = ["status"]),
    ],
)
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val category: ActivityCategory,
    val date: LocalDate,
    val startMinute: Int,
    val endMinute: Int,
    val priority: ActivityPriority,
    val status: ActivityStatus,
    val createdAt: Long,
)

@Entity(
    tableName = "daily_goals",
    indices = [Index(value = ["date"])],
)
data class DailyGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val targetQuantity: Int? = null,
    val currentProgress: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long,
)