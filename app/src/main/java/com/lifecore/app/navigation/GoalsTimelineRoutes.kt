package com.lifecore.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifecore.app.AppContainer
import com.lifecore.app.domain.model.ThemeMode
import com.lifecore.app.ui.common.GenericViewModelFactory
import com.lifecore.app.ui.goals.GoalsScreen
import com.lifecore.app.ui.goals.GoalsViewModel
import com.lifecore.app.ui.timeline.TimelineScreen
import com.lifecore.app.ui.timeline.TimelineViewModel

@Composable
fun GoalsRoute(container: AppContainer) {
    val factory = remember {
        GenericViewModelFactory<GoalsViewModel> {
            GoalsViewModel(container.goalRepository, container.timeProvider)
        }
    }
    val viewModel: GoalsViewModel = viewModel(factory = factory)
    val goals by viewModel.goals.collectAsState()

    GoalsScreen(
        date = viewModel.date,
        goals = goals,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onIncrement = viewModel::increment,
        onDecrement = viewModel::decrement,
        onToggle = viewModel::toggleCompleted,
    )
}

@Composable
fun TimelineRoute(container: AppContainer) {
    val factory = remember {
        GenericViewModelFactory<TimelineViewModel> {
            TimelineViewModel(container.activityRepository, container.timeProvider)
        }
    }
    val viewModel: TimelineViewModel = viewModel(factory = factory)
    val now by viewModel.now.collectAsState()
    val activities by viewModel.activities.collectAsState()

    TimelineScreen(
        currentMinute = now.hour * 60 + now.minute,
        activities = activities,
        conflicts = viewModel.conflicts(activities),
    )
}

@Composable
fun SettingsRoute(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
) {
    com.lifecore.app.ui.settings.SettingsScreen(
        themeMode = themeMode,
        onThemeChange = onThemeChange,
    )
}