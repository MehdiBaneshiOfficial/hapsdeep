package com.lifecore.app.ui.goals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifecore.app.R
import com.lifecore.app.domain.model.DailyGoal
import com.lifecore.app.domain.model.GoalDraft
import com.lifecore.app.domain.usecase.ValidationError
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.ui.common.ConfirmDeleteDialog
import com.lifecore.app.ui.common.EmptyState
import com.lifecore.app.ui.common.GoalCard
import com.lifecore.app.ui.common.GoalEditorDialog
import java.time.LocalDate

@Composable
fun GoalsScreen(
    date: LocalDate,
    goals: List<DailyGoal>,
    onSave: (GoalDraft) -> ValidationError?,
    onDelete: (DailyGoal) -> Unit,
    onIncrement: (DailyGoal) -> Unit,
    onDecrement: (DailyGoal) -> Unit,
    onToggle: (DailyGoal) -> Unit,
    modifier: Modifier = Modifier,
    initialEditorOpen: Boolean = false,
) {
    var editor by remember(initialEditorOpen) { mutableStateOf<GoalDraft?>(null) }
    var pendingDelete by remember { mutableStateOf<DailyGoal?>(null) }

    if (initialEditorOpen && editor == null) {
        LaunchedEffect(Unit) { editor = GoalDraft(date = date) }
    }
    if (editor != null) {
        GoalEditorDialog(
            initial = editor,
            date = date,
            onSave = { draft ->
                if (onSave(draft) == null) {
                    editor = null
                    onBackFromEditor()
                }
            },
            onDismiss = { editor = null },
        )
    }
    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_goal_title),
            message = stringResource(R.string.delete_goal_message),
            onConfirm = {
                pendingDelete?.let(onDelete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editor = GoalDraft(date = date) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.goals_add)) },
            )
        },
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                Modifier.padding(
                    start = LifeCoreDimens.ScreenPadding,
                    end = LifeCoreDimens.ScreenPadding,
                    top = LifeCoreDimens.ScreenPadding,
                ),
            ) {
                Text(stringResource(R.string.goals_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.goal_count, goals.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(LifeCoreDimens.ItemSpacing))
            }
            if (goals.isEmpty()) {
                EmptyState(stringResource(R.string.goals_empty))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = LifeCoreDimens.ScreenPadding,
                        end = LifeCoreDimens.ScreenPadding,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
                ) {
                    items(goals, key = { it.id }) { goal ->
                        GoalCard(
                            title = goal.title,
                            description = goal.description,
                            progressText = goalProgressLabel(goal),
                            progress = goal.progressFraction,
                            completed = goal.isCompleted,
                            onIncrement = { onIncrement(goal) },
                            onDecrement = { onDecrement(goal) },
                            onToggle = { onToggle(goal) },
                            onDelete = { pendingDelete = goal },
                        )
                    }
                }
            }
        }
    }
}

private fun onBackFromEditor() {
    // Editor dismissal is local to this screen; navigation is unaffected.
}

private fun goalProgressLabel(goal: DailyGoal): String {
    val digits = com.lifecore.app.domain.time.toPersianDigits
    return if (goal.targetQuantity != null) {
        "پیشرفت: ${digits(goal.currentProgress)} از ${digits(goal.targetQuantity)}"
    } else {
        "پیشرفت: ${digits(goal.currentProgress)}"
    }
}