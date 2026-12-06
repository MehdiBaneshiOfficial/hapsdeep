package com.lifecore.app.data.repository

import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.DailyGoal
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ActivityRepository {
    fun observeActivities(date: LocalDate): Flow<List<Activity>>
    fun observeAllActivities(): Flow<List<Activity>>
    suspend fun getActivities(date: LocalDate): List<Activity>
    suspend fun getActivity(id: Long): Activity?
    suspend fun insert(activity: Activity): Long
    suspend fun update(activity: Activity)
    suspend fun delete(activity: Activity)
    suspend fun deleteById(id: Long)
    suspend fun updateStatus(id: Long, status: ActivityStatus)
}

interface DailyGoalRepository {
    fun observeGoals(date: LocalDate): Flow<List<DailyGoal>>
    suspend fun getGoal(id: Long): DailyGoal?
    suspend fun insert(goal: DailyGoal): Long
    suspend fun update(goal: DailyGoal)
    suspend fun delete(goal: DailyGoal)
    suspend fun deleteById(id: Long)
}