package com.lifecore.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifecore.app.AppContainer
import com.lifecore.app.R
import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.GoalDraft
import com.lifecore.app.domain.model.toDraft
import com.lifecore.app.domain.usecase.ValidationError
import com.lifecore.app.ui.activities.ActivitiesScreen
import com.lifecore.app.ui.activities.ActivitiesViewModel
import com.lifecore.app.ui.common.ActivityEditorDialog
import com.lifecore.app.ui.common.GenericViewModelFactory
import com.lifecore.app.ui.common.GoalEditorDialog
import com.lifecore.app.ui.dashboard.DashboardScreen
import com.lifecore.app.ui.dashboard.DashboardViewModel

@Composable
fun DashboardRoute(
    container: AppContainer,
    onManageActivities: () -> Unit,
) {
    val factory = remember {
        GenericViewModelFactory<DashboardViewModel> {
            DashboardViewModel(
                activityRepository = container.activityRepository,
                goalRepository = container.goalRepository,
                timeProvider = container.timeProvider,
                calculateSummary = container.calculateDashboardSummary,
            )
        }
    }
    val viewModel: DashboardViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    var activityEditor by remember { mutableStateOf<ActivityDraft?>(null) }
    var goalEditor by remember { mutableStateOf<GoalDraft?>(null) }
    var activityError by remember { mutableStateOf<ValidationError?>(null) }
    var goalError by remember { mutableStateOf<ValidationError?>(null) }

    activityEditor?.let { draft ->
        ActivityEditorDialog(
            initial = draft,
            date = draft.date,
            errorMessage = activityError?.let(::validationText),
            onSave = { saved ->
                val result = viewModel.saveActivity(saved)
                if (result == null) {
                    activityEditor = null
                    activityError = null
                } else {
                    activityError = result
                }
            },
            onDismiss = {
                activityEditor = null
                activityError = null
            },
        )
    }
    goalEditor?.let { draft ->
        GoalEditorDialog(
            initial = draft,
            date = draft.date,
            errorMessage = goalError?.let(::validationText),
            onSave = { saved ->
                val result = viewModel.saveGoal(saved)
                if (result == null) {
                    goalEditor = null
                    goalError = null
                } else {
                    goalError = result
                }
            },
            onDismiss = {
                goalEditor = null
                goalError = null
            },
        )
    }

    DashboardScreen(
        state = state,
        onToggleActivity = viewModel::toggleCompleted,
        onEditActivity = { activityEditor = it.toDraft() },
        onDeleteActivity = viewModel::deleteActivity,
        onManageActivities = onManageActivities,
        onAddGoal = { goalEditor = GoalDraft(date = container.timeProvider.today()) },
        onEditGoal = { goalEditor = it.toDraft() },
        onIncrementGoal = viewModel::incrementGoal,
        onDecrementGoal = viewModel::decrementGoal,
        onToggleGoal = viewModel::toggleGoal,
        onDeleteGoal = viewModel::deleteGoal,
    )
}

private fun validationText(error: ValidationError): String = when (error) {
    ValidationError.TITLE_REQUIRED -> "عنوان را وارد کنید."
    ValidationError.INVALID_TIME_RANGE -> "زمان پایان باید بعد از زمان شروع باشد."
    ValidationError.INVALID_TARGET -> "مقدار هدف باید بزرگ‌تر از صفر باشد."
    ValidationError.INVALID_PROGRESS -> "مقدار پیشرفت معتبر نیست."
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivitiesRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val factory = remember {
        GenericViewModelFactory<ActivitiesViewModel> {
            ActivitiesViewModel(container.activityRepository, container.timeProvider)
        }
    }
    val viewModel: ActivitiesViewModel = viewModel(factory = factory)
    val activities by viewModel.activities.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.activities_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        ActivitiesScreen(
            date = viewModel.date,
            activities = activities,
            onSave = viewModel::save,
            onDelete = viewModel::delete,
            onChangeStatus = viewModel::changeStatus,
            modifier = Modifier.padding(padding),
        )
    }
}