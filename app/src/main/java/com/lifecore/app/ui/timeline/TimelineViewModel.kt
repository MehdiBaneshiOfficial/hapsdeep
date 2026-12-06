package com.lifecore.app.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifecore.app.data.repository.ActivityRepository
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityConflict
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.time.TimeProvider
import com.lifecore.app.domain.usecase.TimelineConflictDetector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

class TimelineViewModel(
    private val repository: ActivityRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {
    val today: LocalDate = timeProvider.today()

    private val ticker = flow {
        while (true) {
            emit(timeProvider.now())
            delay(30_000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = timeProvider.now(),
    )

    val now = ticker

    val activities = repository.observeActivities(today).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    fun conflicts(dayActivities: List<Activity>): List<ActivityConflict> =
        TimelineConflictDetector.detect(dayActivities)

    fun changeStatus(activity: Activity, status: ActivityStatus) {
        viewModelScope.launch { repository.updateStatus(activity.id, status) }
    }

    fun currentMinute(): Int = now.value.let { it.hour * 60 + it.minute }

    fun nowDateTime(): LocalDateTime = now.value
}