package com.lifecore.app.data.database

import androidx.room.TypeConverter
import com.lifecore.app.domain.model.ActivityCategory
import com.lifecore.app.domain.model.ActivityPriority
import com.lifecore.app.domain.model.ActivityStatus
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun localDateToEpochDay(value: LocalDate?): Long? = value?.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun categoryToString(value: ActivityCategory): String = value.name

    @TypeConverter
    fun stringToCategory(value: String?): ActivityCategory =
        ActivityCategory.entries.firstOrNull { it.name == value } ?: ActivityCategory.OTHER

    @TypeConverter
    fun priorityToString(value: ActivityPriority): String = value.name

    @TypeConverter
    fun stringToPriority(value: String?): ActivityPriority =
        ActivityPriority.entries.firstOrNull { it.name == value } ?: ActivityPriority.MEDIUM

    @TypeConverter
    fun statusToString(value: ActivityStatus): String = value.name

    @TypeConverter
    fun stringToStatus(value: String?): ActivityStatus =
        ActivityStatus.entries.firstOrNull { it.name == value } ?: ActivityStatus.PENDING
}