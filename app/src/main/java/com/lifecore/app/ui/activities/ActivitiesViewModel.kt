package com.lifecore.app.ui.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifecore.app.data.repository.ActivityRepository
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.time.TimeProvider
import com.lifecore.app.domain.usecase.ActivityValidator
import com.lifecore.app.domain.usecase.ValidationError
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ActivitiesViewModel(
    private val repository: ActivityRepository,
    timeProvider: TimeProvider,
) : ViewModel() {
    val date: LocalDate = timeProvider.today()

    val activities = repository.observeActivities(date).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    /**
     * Validation is synchronous and returned to the editor; persistence happens
     * asynchronously so the dialog can close immediately on valid input.
     */
    fun save(draft: ActivityDraft): ValidationError? {
        ActivityValidator.validate(draft).let { error ->
            if (error != null) return error
        }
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
            if (draft.id == 0L) repository.insert(item) else repository.update(item)
        }
        return null
    }

    fun delete(activity: Activity) {
        viewModelScope.launch { repository.delete(activity) }
    }

    fun changeStatus(activity: Activity, status: ActivityStatus) {
        viewModelScope.launch { repository.updateStatus(activity.id, status) }
    }
}