package com.lifecore.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifecore.app.AppContainer
import com.lifecore.app.ui.common.GenericViewModelFactory
import com.lifecore.app.ui.history.HistoryFilter
import com.lifecore.app.ui.history.HistoryScreen
import com.lifecore.app.ui.history.HistoryViewModel

@Composable
fun HistoryRoute(container: AppContainer) {
    val factory = remember {
        GenericViewModelFactory<HistoryViewModel> {
            HistoryViewModel(container.activityRepository, container.timeProvider)
        }
    }
    val viewModel: HistoryViewModel = viewModel(factory = factory)
    val date by viewModel.date.collectAsState()
    val activities by viewModel.visibleActivities.collectAsState()
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    HistoryScreen(
        date = date,
        today = viewModel.today,
        filter = filter,
        activities = activities,
        onPreviousDay = viewModel::previousDay,
        onNextDay = viewModel::nextDay,
        onSelectFilter = { selected ->
            filter = selected
            viewModel.setFilter(selected)
        },
    )
}