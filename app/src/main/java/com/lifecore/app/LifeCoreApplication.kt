package com.lifecore.app

import android.app.Application
import androidx.room.Room
import com.lifecore.app.data.database.LifeCoreDatabase
import com.lifecore.app.data.repository.DailyGoalRepository
import com.lifecore.app.data.repository.OfflineActivityRepository
import com.lifecore.app.data.repository.OfflineDailyGoalRepository
import com.lifecore.app.data.repository.ActivityRepository
import com.lifecore.app.domain.time.SystemTimeProvider
import com.lifecore.app.domain.time.TimeProvider
import com.lifecore.app.domain.usecase.CalculateDashboardSummaryUseCase

/**
 * Manual dependency injection keeps v0.1 small and transparent. Every dependency
 * is process-scoped; screens receive only repositories and pure use cases.
 */
class LifeCoreApplication : Application() {
    val database: LifeCoreDatabase by lazy {
        Room.databaseBuilder(this, LifeCoreDatabase::class.java, LifeCoreDatabase.NAME)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }

    val timeProvider: TimeProvider = SystemTimeProvider()

    val activityRepository: ActivityRepository by lazy {
        OfflineActivityRepository(database.activityDao())
    }

    val goalRepository: DailyGoalRepository by lazy {
        OfflineDailyGoalRepository(database.dailyGoalDao())
    }

    val calculateDashboardSummary: CalculateDashboardSummaryUseCase by lazy {
        CalculateDashboardSummaryUseCase()
    }
}