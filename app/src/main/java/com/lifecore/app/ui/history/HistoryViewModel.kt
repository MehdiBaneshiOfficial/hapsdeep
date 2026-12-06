package com.lifecore.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifecore.app.data.repository.ActivityRepository
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.time.TimeProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

enum class HistoryFilter {
    ALL,
    COMPLETED,
    SKIPPED,
}

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    repository: ActivityRepository,
    timeProvider: TimeProvider,
) : ViewModel() {
    val today: LocalDate = timeProvider.today()
    private val selectedDate = MutableStateFlow(today)
    private val filter = MutableStateFlow(HistoryFilter.ALL)

    val date: StateFlow<LocalDate> = selectedDate

    private val activities = selectedDate.flatMapLatest(repository::observeActivities)

    val visibleActivities = combine(activities, filter, selectedDate) { items, currentFilter, day ->
        if (day.isAfter(today)) {
            emptyList()
        } else {
            items.filter { activity ->
                when (currentFilter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.COMPLETED -> activity.status == ActivityStatus.COMPLETED
                    HistoryFilter.SKIPPED -> activity.status == ActivityStatus.SKIPPED
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    fun previousDay() {
        selectedDate.value = selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        val next = selectedDate.value.plusDays(1)
        if (!next.isAfter(today)) selectedDate.value = next
    }

    fun setFilter(value: HistoryFilter) {
        filter.value = value
    }
}