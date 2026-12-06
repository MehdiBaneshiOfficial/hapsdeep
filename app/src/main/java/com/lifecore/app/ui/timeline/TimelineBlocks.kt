package com.lifecore.app.ui.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityConflict
import com.lifecore.app.domain.time.formatMinuteOfDay
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.theme.LocalStatusColors
import com.lifecore.app.theme.statusColors

/** One activity placed in a horizontal lane so overlapping items stay readable. */
data class TimelineLane(val activity: Activity, val lane: Int)

/**
 * Greedy lane packing: each activity takes the first lane whose last activity has
 * already ended. Half-open intervals mean adjacency is not an overlap.
 */
fun assignLanes(activities: List<Activity>): Pair<List<TimelineLane>, Int> {
    val ordered = activities.sortedWith(
        compareBy<Activity> { it.startMinute }.thenBy { it.endMinute },
    )
    val laneEnds = mutableListOf<Int>()
    val placement = mutableListOf<TimelineLane>()
    for (activity in ordered) {
        val free = laneEnds.indexOfFirst { it <= activity.startMinute }
        val lane = if (free == -1) {
            laneEnds += activity.endMinute
            laneEnds.lastIndex
        } else {
            laneEnds[free] = activity.endMinute
            free
        }
        placement += TimelineLane(activity, lane)
    }
    return placement to laneEnds.size.coerceAtLeast(1)
}

@Composable
fun TimelineBlock(
    activity: Activity,
    conflict: Boolean,
    lane: Int,
    laneWidth: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val (accent, container) = statusColors(activity.status)
    val background: Color = if (conflict) {
        LocalStatusColors.current.conflictContainer
    } else {
        container
    }
    val barColor: Color = if (conflict) LocalStatusColors.current.conflict else accent
    Box(
        modifier = modifier
            .offset(x = laneWidth * lane, y = hourOffset(activity.startMinute))
            .width((laneWidth - 4.dp).coerceAtLeast(24.dp))
            .height(blockHeight(activity))
            .background(background, RoundedCornerShape(LifeCoreDimens.TimelineCorner)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(3.dp)
                .background(barColor, RoundedCornerShape(LifeCoreDimens.TimelineCorner)),
        )
        Column(Modifier.padding(start = 8.dp, top = 4.dp, end = 4.dp, bottom = 4.dp)) {
            Text(
                activity.title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (activity.durationMinutes >= 45) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (activity.durationMinutes >= 30) {
                Text(
                    "${formatMinuteOfDay(activity.startMinute)} — ${formatMinuteOfDay(activity.endMinute)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun TimelineNowIndicator(currentMinute: Int) {
    Row(
        modifier = Modifier
            .offset(y = hourOffset(currentMinute))
            .fillMaxWidth()
            .height(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.error))
        Box(
            Modifier
                .weight(1f)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.error),
        )
    }
}

/** Vertical offset in dp for a minute-of-day, using the shared hour height. */
fun hourOffset(minute: Int): androidx.compose.ui.unit.Dp =
    LifeCoreDimens.TimelineHourHeight * (minute.coerceIn(0, 1440) / 60f)

/** Minimum visual height so very short activities remain tappable. */
fun blockHeight(activity: Activity): androidx.compose.ui.unit.Dp {
    val raw = LifeCoreDimens.TimelineHourHeight * (activity.durationMinutes / 60f)
    return raw.coerceAtLeast(26.dp)
}

fun conflictIds(conflicts: List<ActivityConflict>): Set<Long> =
    conflicts.flatMap { listOf(it.firstId, it.secondId) }.toSet()