package com.lifecore.app.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.time.formatMinuteOfDay
import com.lifecore.app.theme.LifeCoreDimens
import java.time.LocalDate

@Composable
fun ActivityEditorDialog(
    initial: ActivityDraft,
    date: LocalDate,
    errorMessage: String?,
    onSave: (ActivityDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial.title) }
    var description by remember(initial) { mutableStateOf(initial.description) }
    var category by remember(initial) { mutableStateOf(initial.category) }
    var startMinute by remember(initial) { mutableIntStateOf(initial.startMinute) }
    var endMinute by remember(initial) { mutableIntStateOf(initial.endMinute) }
    var priority by remember(initial) { mutableStateOf(initial.priority) }
    var picker by remember { mutableStateOf<String?>(null) }

    if (picker != null) {
        TimeWheelDialog(
            title = if (picker == "start") "زمان شروع" else "زمان پایان",
            initialMinute = if (picker == "start") startMinute else endMinute,
            onConfirm = { selected ->
                if (picker == "start") {
                    startMinute = selected
                    if (endMinute <= startMinute) endMinute = (selected + 60).coerceAtMost(1440)
                } else {
                    endMinute = selected
                }
                picker = null
            },
            onDismiss = { picker = null },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0L) "فعالیت جدید" else "ویرایش فعالیت") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.SmallSpacing),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان") },
                    singleLine = true,
                    isError = title.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium)
                CategorySelector(category) { category = it }
                Row(horizontalArrangement = Arrangement.spacedBy(LifeCoreDimens.SmallSpacing)) {
                    TimeSelector("شروع", startMinute, { picker = "start" }, Modifier.weight(1f))
                    TimeSelector("پایان", endMinute, { picker = "end" }, Modifier.weight(1f))
                }
                Text("اولویت", style = MaterialTheme.typography.labelMedium)
                PrioritySelector(priority) { priority = it }
                if (startMinute >= endMinute) {
                    Text(
                        "زمان پایان باید بعد از زمان شروع باشد.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (errorMessage != null) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            description = description,
                            category = category,
                            date = date,
                            startMinute = startMinute,
                            endMinute = endMinute,
                            priority = priority,
                            status = if (initial.id == 0L) ActivityStatus.PENDING else initial.status,
                        ),
                    )
                },
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
private fun TimeSelector(
    label: String,
    minute: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(56.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(formatMinuteOfDay(minute), style = MaterialTheme.typography.titleSmall)
        }
    }
}