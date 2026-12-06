package com.lifecore.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifecore.app.data.repository.ActivityRepository
import com.lifecore.app.data.repository.DailyGoalRepository
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.DailyGoal
import com.lifecore.app.domain.model.DashboardSummary
import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.GoalDraft
import com.lifecore.app.domain.time.TimeProvider
import com.lifecore.app.domain.usecase.CalculateDashboardSummaryUseCase
import com.lifecore.app.domain.usecase.ActivityValidator
import com.lifecore.app.domain.usecase.GoalValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class DashboardUiState(
    val now: LocalDateTime? = null,
    val summary: DashboardSummary? = null,
    val activities: List<Activity> = emptyList(),
    val goals: List<DailyGoal> = emptyList(),
    val isLoading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val activityRepository: ActivityRepository,
    private val goalRepository: DailyGoalRepository,
    private val timeProvider: TimeProvider,
    private val calculateSummary: CalculateDashboardSummaryUseCase,
) : ViewModel() {
    private val ticker = flow {
        while (true) {
            emit(timeProvider.now())
            delay(1_000L)
        }
    }

    private val currentDate = ticker
        .map(LocalDateTime::toLocalDate)
        .distinctUntilChanged()

    private val activities = currentDate.flatMapLatest(activityRepository::observeActivities)
    private val goals = currentDate.flatMapLatest(goalRepository::observeGoals)

    val uiState = combine(activities, goals, ticker) { dayActivities, dayGoals, now ->
        DashboardUiState(
            now = now,
            summary = calculateSummary(dayActivities, now),
            activities = dayActivities,
            goals = dayGoals,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DashboardUiState(now = timeProvider.now()),
    )

    fun toggleCompleted(activity: Activity) {
        val next = if (activity.status == ActivityStatus.COMPLETED) {
            ActivityStatus.PENDING
        } else {
            ActivityStatus.COMPLETED
        }
        viewModelScope.launch { activityRepository.updateStatus(activity.id, next) }
    }

    fun deleteActivity(activity: Activity) {
        viewModelScope.launch { activityRepository.delete(activity) }
    }

    fun incrementGoal(goal: DailyGoal) {
        viewModelScope.launch {
            val target = goal.targetQuantity
            val next = if (target == null) {
                goal.currentProgress + 1
            } else {
                (goal.currentProgress + 1).coerceAtMost(target)
            }
            goalRepository.update(
                goal.copy(
                    currentProgress = next,
                    isCompleted = target != null && next >= target,
                ),
            )
        }
    }

    fun decrementGoal(goal: DailyGoal) {
        viewModelScope.launch {
            goalRepository.update(
                goal.copy(
                    currentProgress = (goal.currentProgress - 1).coerceAtLeast(0),
                    isCompleted = false,
                ),
            )
        }
    }

    fun toggleGoal(goal: DailyGoal) {
        viewModelScope.launch {
            val completing = !goal.isCompleted
            val target = goal.targetQuantity
            goalRepository.update(
                goal.copy(
                    isCompleted = completing,
                    currentProgress = if (completing && target != null) {
                        goal.currentProgress.coerceAtLeast(target)
                    } else {
                        goal.currentProgress
                    },
                ),
            )
        }
    }

    fun deleteGoal(goal: DailyGoal) {
        viewModelScope.launch { goalRepository.delete(goal) }
    }

    /** Returns null on success or the first validation error for the editor. */
    fun saveActivity(draft: ActivityDraft): com.lifecore.app.domain.usecase.ValidationError? {
        ActivityValidator.validate(draft)?.let { return it }
        viewModelScope.launch {
            val createdAt = if (draft.createdAt > 0) draft.createdAt else System.currentTimeMillis()
            val item = Activity(
                id = draft.id,
                title = draft.title.trim(),
                description = draft.description.trim(),
                category = draft.category,
                date = draft.date,
                startMinute = draft.startMinute,
                endMinute = draft.endMinute,
                priority = draft.priority,
                status = draft.status,
                createdAt = createdAt,
            )
            if (draft.id == 0L) activityRepository.insert(item) else activityRepository.update(item)
        }
        return null
    }

    fun saveGoal(draft: GoalDraft): com.lifecore.app.domain.usecase.ValidationError? {
        GoalValidator.validate(draft)?.let { return it }
        viewModelScope.launch {
            val createdAt = if (draft.createdAt > 0) draft.createdAt else System.currentTimeMillis()
            val item = DailyGoal(
                id = draft.id,
                title = draft.title.trim(),
                description = draft.description.trim(),
                date = draft.date,
                targetQuantity = draft.targetQuantity,
                currentProgress = draft.currentProgress,
                isCompleted = draft.isCompleted,
                createdAt = createdAt,
            )
            if (draft.id == 0L) goalRepository.insert(item) else goalRepository.update(item)
        }
        return null
    }
}