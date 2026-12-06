package com.lifecore.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ActivityEntity::class, DailyGoalEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class LifeCoreDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun dailyGoalDao(): DailyGoalDao

    companion object {
        const val NAME = "lifecore.db"
    }
}