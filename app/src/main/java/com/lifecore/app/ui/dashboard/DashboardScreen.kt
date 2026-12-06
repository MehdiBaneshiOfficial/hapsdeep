package com.lifecore.app.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.DailyGoal
import com.lifecore.app.domain.time.JalaliDate
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.ui.common.ActivityCard
import com.lifecore.app.ui.common.EmptyState
import com.lifecore.app.ui.common.GoalCard
import com.lifecore.app.ui.common.SectionHeader
import java.time.LocalDateTime

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onToggleActivity: (Activity) -> Unit,
    onEditActivity: (Activity) -> Unit,
    onDeleteActivity: (Activity) -> Unit,
    onManageActivities: () -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (DailyGoal) -> Unit,
    onIncrementGoal: (DailyGoal) -> Unit,
    onDecrementGoal: (DailyGoal) -> Unit,
    onToggleGoal: (DailyGoal) -> Unit,
    onDeleteGoal: (DailyGoal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = state.now ?: LocalDateTime.now()
    val jalali = JalaliDate.from(now.toLocalDate()).longLabel()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = LifeCoreDimens.ScreenPadding,
            end = LifeCoreDimens.ScreenPadding,
            top = LifeCoreDimens.ScreenPadding,
            bottom = LifeCoreDimens.SectionSpacing,
        ),
        verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
    ) {
        item { DateHeader(now, jalali) }
        item { ProgressCard(state.summary) }
        item { NextActivityCard(state.summary) }
        item {
            SectionHeader(
                title = "برنامه امروز",
                trailing = {
                    TextButton(onClick = onManageActivities) { Text("مدیریت فعالیت‌ها") }
                },
            )
        }
        if (state.activities.isEmpty()) {
            item { EmptyState("هنوز فعالیتی برای امروز ثبت نشده است.") }
        } else {
            items(state.activities, key = { "activity-${it.id}" }) { activity ->
                ActivityCard(
                    activity = activity,
                    onEdit = { onEditActivity(activity) },
                    onDelete = { onDeleteActivity(activity) },
                    onToggleCompleted = { onToggleActivity(activity) },
                    compact = true,
                )
            }
        }
        item {
            SectionHeader(
                title = "اهداف امروز",
                trailing = {
                    TextButton(onClick = onAddGoal) { Text("افزودن") }
                },
            )
        }
        if (state.goals.isEmpty()) {
            item { EmptyState("هنوز هدفی برای امروز ثبت نشده است.") }
        } else {
            items(state.goals, key = { "goal-${it.id}" }) { goal ->
                GoalCard(
                    title = goal.title,
                    description = goal.description,
                    progressText = goal.progressText(),
                    progress = goal.progressFraction,
                    completed = goal.isCompleted,
                    onIncrement = { onIncrementGoal(goal) },
                    onDecrement = { onDecrementGoal(goal) },
                    onToggle = { onToggleGoal(goal) },
                    onDelete = { onDeleteGoal(goal) },
                    modifier = Modifier.padding(bottom = 0.dp),
                )
            }
        }
    }
}

private fun DailyGoal.progressText(): String {
    val target = targetQuantity
    return if (target != null) {
        "پیشرفت: ${com.lifecore.app.domain.time.toPersianDigits(currentProgress)} از ${
            com.lifecore.app.domain.time.toPersianDigits(target)
        }"
    } else {
        "پیشرفت: ${com.lifecore.app.domain.time.toPersianDigits(currentProgress)}"
    }
}