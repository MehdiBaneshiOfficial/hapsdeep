package com.lifecore.app.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifecore.app.data.repository.DailyGoalRepository
import com.lifecore.app.domain.model.DailyGoal
import com.lifecore.app.domain.model.GoalDraft
import com.lifecore.app.domain.time.TimeProvider
import com.lifecore.app.domain.usecase.GoalValidator
import com.lifecore.app.domain.usecase.ValidationError
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class GoalsViewModel(
    private val repository: DailyGoalRepository,
    timeProvider: TimeProvider,
) : ViewModel() {
    val date: LocalDate = timeProvider.today()

    val goals = repository.observeGoals(date).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    fun save(draft: GoalDraft): ValidationError? {
        GoalValidator.validate(draft).let { error ->
            if (error != null) return error
        }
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
            if (draft.id == 0L) repository.insert(item) else repository.update(item)
        }
        return null
    }

    fun increment(goal: DailyGoal) {
        viewModelScope.launch {
            val target = goal.targetQuantity
            val next = if (target == null) {
                goal.currentProgress + 1
            } else {
                (goal.currentProgress + 1).coerceAtMost(target)
            }
            repository.update(
                goal.copy(
                    currentProgress = next,
                    isCompleted = target != null && next >= target,
                ),
            )
        }
    }

    fun decrement(goal: DailyGoal) {
        viewModelScope.launch {
            val next = (goal.currentProgress - 1).coerceAtLeast(0)
            repository.update(goal.copy(currentProgress = next, isCompleted = false))
        }
    }

    fun toggleCompleted(goal: DailyGoal) {
        viewModelScope.launch {
            if (goal.isCompleted) {
                repository.update(goal.copy(isCompleted = false))
            } else {
                val target = goal.targetQuantity
                repository.update(
                    goal.copy(
                        isCompleted = true,
                        currentProgress = if (target == null) {
                            goal.currentProgress
                        } else {
                            goal.currentProgress.coerceAtLeast(target)
                        },
                    ),
                )
            }
        }
    }

    fun delete(goal: DailyGoal) {
        viewModelScope.launch { repository.delete(goal) }
    }
}