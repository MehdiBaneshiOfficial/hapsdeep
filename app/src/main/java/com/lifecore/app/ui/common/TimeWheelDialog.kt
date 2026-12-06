package com.lifecore.app.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.time.formatMinuteOfDay
import com.lifecore.app.theme.LifeCoreDimens
import kotlinx.coroutines.launch

/**
 * A lightweight, dependency-free two-wheel time picker. It uses two columns
 * (hour/minute) instead of the platform dial so the control stays RTL-friendly.
 */
@Composable
fun TimeWheelDialog(
    title: String,
    initialMinute: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hour by remember { mutableIntStateOf(initialMinute.coerceIn(0, 1439) / 60) }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 1439) % 60) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    formatMinuteOfDay(hour * 60 + minute),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
                ) {
                    WheelColumn(
                        label = "ساعت",
                        values = (0..23).toList(),
                        selected = hour,
                        onSelect = { hour = it },
                        modifier = Modifier.weight(1f),
                        useTwoDigits = true,
                    )
                    WheelColumn(
                        label = "دقیقه",
                        values = (0..59).toList(),
                        selected = minute,
                        onSelect = { minute = it },
                        modifier = Modifier.weight(1f),
                        useTwoDigits = true,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hour * 60 + minute) }) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
private fun WheelColumn(
    label: String,
    values: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    useTwoDigits: Boolean = false,
) {
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = (values.indexOf(selected) - 2).coerceAtLeast(0),
    )
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyColumn(
            state = state,
            modifier = Modifier.height(180.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(values) { value ->
                val isSelected = value == selected
                TextButton(
                    onClick = { onSelect(value) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    ),
                ) {
                    Text(
                        if (useTwoDigits) value.toString().padStart(2, '0') else value.toString(),
                        style = if (isSelected) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                    )
                }
            }
        }
    }
}