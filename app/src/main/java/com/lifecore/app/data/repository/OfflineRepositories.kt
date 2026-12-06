package com.lifecore.app.data.repository

import com.lifecore.app.data.database.ActivityDao
import com.lifecore.app.data.database.DailyGoalDao
import com.lifecore.app.data.database.toDomain
import com.lifecore.app.data.database.toEntity
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.DailyGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class OfflineActivityRepository(
    private val dao: ActivityDao,
) : ActivityRepository {
    override fun observeActivities(date: LocalDate): Flow<List<Activity>> =
        dao.observeByDate(date).map { entities -> entities.map { it.toDomain() } }

    override fun observeAllActivities(): Flow<List<Activity>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getActivities(date: LocalDate): List<Activity> =
        dao.getByDate(date).map { it.toDomain() }

    override suspend fun getActivity(id: Long): Activity? = dao.getById(id)?.toDomain()

    override suspend fun insert(activity: Activity): Long = dao.insert(activity.toEntity())

    override suspend fun update(activity: Activity) = dao.update(activity.toEntity())

    override suspend fun delete(activity: Activity) = dao.delete(activity.toEntity())

    override suspend fun deleteById(id: Long) = dao.deleteById(id)

    override suspend fun updateStatus(id: Long, status: ActivityStatus) =
        dao.updateStatus(id, status)
}

class OfflineDailyGoalRepository(
    private val dao: DailyGoalDao,
) : DailyGoalRepository {
    override fun observeGoals(date: LocalDate): Flow<List<DailyGoal>> =
        dao.observeByDate(date).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getGoal(id: Long): DailyGoal? = dao.getById(id)?.toDomain()

    override suspend fun insert(goal: DailyGoal): Long = dao.insert(goal.toEntity())

    override suspend fun update(goal: DailyGoal) = dao.update(goal.toEntity())

    override suspend fun delete(goal: DailyGoal) = dao.delete(goal.toEntity())

    override suspend fun deleteById(id: Long) = dao.deleteById(id)
}