package com.lifecore.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifecore.app.R
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.time.formatMinuteOfDay
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.theme.LocalStatusColors
import com.lifecore.app.theme.statusColors

@Composable
fun ActivityCard(
    activity: Activity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showActions: Boolean = true,
) {
    val (accent, _) = statusColors(activity.status)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(LifeCoreDimens.CardCorner),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(LifeCoreDimens.CardPadding),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                Modifier
                    .size(width = 4.dp, height = if (compact) 44.dp else 60.dp)
                    .background(accent, RoundedCornerShape(4.dp)),
            )
            Spacer(Modifier.width(LifeCoreDimens.ItemSpacing))
            Column(Modifier.weight(1f)) {
                TitleRow(activity, accent)
                Spacer(Modifier.height(LifeCoreDimens.TinySpacing))
                Row(horizontalArrangement = Arrangement.spacedBy(LifeCoreDimens.SmallSpacing)) {
                    Text(
                        "${formatMinuteOfDay(activity.startMinute)} — ${
                            formatMinuteOfDay(activity.endMinute)
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        categoryLabel(activity.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
                if (activity.description.isNotBlank() && !compact) {
                    Text(
                        activity.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (compact) {
                    Text(
                        statusLabel(activity.status),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
            if (showActions) {
                IconButton(onClick = onToggleCompleted, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = stringResource(R.string.action_mark_completed),
                        tint = if (activity.status == ActivityStatus.COMPLETED) {
                            LocalStatusColors.current.completed
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.action_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleRow(activity: Activity, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            activity.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textDecoration = if (activity.status == ActivityStatus.SKIPPED) {
                TextDecoration.LineThrough
            } else {
                TextDecoration.None
            },
            modifier = Modifier.weight(1f),
        )
        if (activity.status == ActivityStatus.COMPLETED) {
            Icon(Icons.Filled.Check, null, tint = accent, modifier = Modifier.size(16.dp))
        }
    }
}