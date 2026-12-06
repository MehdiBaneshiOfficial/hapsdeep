package com.lifecore.app.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.model.ActivityCategory
import com.lifecore.app.domain.model.ActivityPriority

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun CategorySelector(selected: ActivityCategory, onSelect: (ActivityCategory) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ActivityCategory.entries.forEach { item ->
            FilterChip(
                selected = selected == item,
                onClick = { onSelect(item) },
                label = { Text(categoryLabel(item), style = MaterialTheme.typography.labelSmall) },
            )
        }
    }
}

@Composable
fun PrioritySelector(selected: ActivityPriority, onSelect: (ActivityPriority) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ActivityPriority.entries.forEach { item ->
            FilterChip(
                selected = selected == item,
                onClick = { onSelect(item) },
                label = { Text(priorityLabel(item)) },
            )
        }
    }
}