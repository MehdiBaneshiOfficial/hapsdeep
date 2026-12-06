package com.lifecore.app.ui.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifecore.app.R
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityConflict
import com.lifecore.app.domain.time.formatMinuteOfDay
import com.lifecore.app.domain.time.toPersianDigits
import com.lifecore.app.theme.LifeCoreDimens

/**
 * A 24-hour vertical timeline. Hour rows are drawn first, then activity blocks are
 * laid over them using absolute offsets. Lanes prevent overlap from hiding items.
 */
@Composable
fun TimelineScreen(
    currentMinute: Int,
    activities: List<Activity>,
    conflicts: List<ActivityConflict>,
    modifier: Modifier = Modifier,
) {
    val (placement, laneCount) = assignLanes(activities)
    val conflicting = conflictIds(conflicts)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = LifeCoreDimens.ScreenPadding,
                    end = LifeCoreDimens.ScreenPadding,
                    top = LifeCoreDimens.ScreenPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.timeline_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    stringResource(R.string.timeline_now) + " " + formatMinuteOfDay(currentMinute),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (conflicts.isNotEmpty()) {
                Text(
                    stringResource(R.string.timeline_conflict_count, conflicts.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        Spacer(Modifier.height(LifeCoreDimens.ItemSpacing))
        TimelineLegend()
        Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))

        val scroll = rememberScrollState()
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .verticalScroll(scroll),
        ) {
            val hourColumn = 56.dp
            val laneWidth =
                (((this.maxWidth - hourColumn) / laneCount).coerceAtLeast(48.dp))

            Column {
                for (hour in 0 until 24) {
                    HourRow(hour, hourColumn)
                }
            }
            Box(
                Modifier
                    .offset(x = hourColumn)
                    .fillMaxWidth()
                    .height(LifeCoreDimens.TimelineHourHeight * 24),
            ) {
                for (laneLane in placement) {
                    TimelineBlock(
                        activity = laneLane.activity,
                        conflict = laneLane.activity.id in conflicting,
                        lane = laneLane.lane,
                        laneWidth = laneWidth,
                    )
                }
                if (currentMinute in 0..1440) {
                    TimelineNowIndicator(currentMinute)
                }
            }
        }
    }
}

@Composable
private fun HourRow(hour: Int, hourColumn: androidx.compose.ui.unit.Dp) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(LifeCoreDimens.TimelineHourHeight),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "${toPersianDigits(hour.toString().padStart(2, '0'))}:۰۰",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .width(hourColumn)
                .padding(top = 2.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
        )
    }
}

@Composable
private fun TimelineLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeCoreDimens.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
    ) {
        LegendDot(stringResource(R.string.timeline_legend_completed), com.lifecore.app.theme.LocalStatusColors.current.completed)
        LegendDot(stringResource(R.string.timeline_legend_pending), com.lifecore.app.theme.LocalStatusColors.current.pending)
        LegendDot(stringResource(R.string.timeline_legend_conflict), com.lifecore.app.theme.LocalStatusColors.current.conflict)
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .background(color),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}