package com.lifecore.app.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifecore.app.R
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.time.JalaliDate
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.ui.common.ActivityCard
import com.lifecore.app.ui.common.EmptyState
import java.time.LocalDate

@Composable
fun HistoryScreen(
    date: LocalDate,
    today: LocalDate,
    filter: HistoryFilter,
    activities: List<Activity>,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectFilter: (HistoryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isToday = date == today
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            Modifier.padding(
                start = LifeCoreDimens.ScreenPadding,
                end = LifeCoreDimens.ScreenPadding,
                top = LifeCoreDimens.ScreenPadding,
            ),
        ) {
            Text(
                stringResource(R.string.history_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPreviousDay) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_previous_day),
                    )
                }
                Text(
                    JalaliDate.from(date).shortLabel(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onNextDay, enabled = !isToday) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = stringResource(R.string.action_next_day),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LifeCoreDimens.SmallSpacing)) {
                FilterChip(
                    selected = filter == HistoryFilter.ALL,
                    onClick = { onSelectFilter(HistoryFilter.ALL) },
                    label = { Text(stringResource(R.string.history_filter_all)) },
                )
                FilterChip(
                    selected = filter == HistoryFilter.COMPLETED,
                    onClick = { onSelectFilter(HistoryFilter.COMPLETED) },
                    label = { Text(stringResource(R.string.history_filter_completed)) },
                )
                FilterChip(
                    selected = filter == HistoryFilter.SKIPPED,
                    onClick = { onSelectFilter(HistoryFilter.SKIPPED) },
                    label = { Text(stringResource(R.string.history_filter_skipped)) },
                )
            }
        }
        Spacer(Modifier.height(LifeCoreDimens.ItemSpacing))
        if (activities.isEmpty()) {
            EmptyState(stringResource(R.string.history_empty))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = LifeCoreDimens.ScreenPadding,
                    end = LifeCoreDimens.ScreenPadding,
                    bottom = LifeCoreDimens.SectionSpacing,
                ),
                verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
            ) {
                items(activities, key = { it.id }) { activity ->
                    ActivityCard(
                        activity = activity,
                        onEdit = {},
                        onDelete = {},
                        onToggleCompleted = {},
                        showActions = false,
                    )
                }
            }
        }
    }
}