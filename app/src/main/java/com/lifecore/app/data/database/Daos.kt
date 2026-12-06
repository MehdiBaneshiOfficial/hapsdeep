package com.lifecore.app.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ActivityDao {
    @Query(
        "SELECT * FROM activities WHERE date = :date " +
            "ORDER BY startMinute ASC, priority DESC, id ASC",
    )
    fun observeByDate(date: LocalDate): Flow<List<ActivityEntity>>

    @Query(
        "SELECT * FROM activities WHERE date = :date " +
            "ORDER BY startMinute ASC, priority DESC, id ASC",
    )
    suspend fun getByDate(date: LocalDate): List<ActivityEntity>

    @Query("SELECT * FROM activities WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ActivityEntity?

    @Insert
    suspend fun insert(activity: ActivityEntity): Long

    @Update
    suspend fun update(activity: ActivityEntity)

    @Delete
    suspend fun delete(activity: ActivityEntity)

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE activities SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: com.lifecore.app.domain.model.ActivityStatus)

    @Query("SELECT * FROM activities ORDER BY date DESC, startMinute ASC")
    fun observeAll(): Flow<List<ActivityEntity>>
}

@Dao
interface DailyGoalDao {
    @Query("SELECT * FROM daily_goals WHERE date = :date ORDER BY isCompleted ASC, createdAt ASC")
    fun observeByDate(date: LocalDate): Flow<List<DailyGoalEntity>>

    @Query("SELECT * FROM daily_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DailyGoalEntity?

    @Insert
    suspend fun insert(goal: DailyGoalEntity): Long

    @Update
    suspend fun update(goal: DailyGoalEntity)

    @Delete
    suspend fun delete(goal: DailyGoalEntity)

    @Query("DELETE FROM daily_goals WHERE id = :id")
    suspend fun deleteById(id: Long)
}