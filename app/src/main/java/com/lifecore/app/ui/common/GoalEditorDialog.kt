package com.lifecore.app.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.lifecore.app.domain.model.GoalDraft
import com.lifecore.app.theme.LifeCoreDimens
import java.time.LocalDate

@Composable
fun GoalEditorDialog(
    initial: GoalDraft?,
    date: LocalDate,
    errorMessage: String? = null,
    onSave: (GoalDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val base = initial ?: GoalDraft(date = date)
    var title by remember(base) { mutableStateOf(base.title) }
    var description by remember(base) { mutableStateOf(base.description) }
    var targetText by remember(base) { mutableStateOf(base.targetQuantity?.toString() ?: "") }
    var targetError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (base.id == 0L) "هدف جدید" else "ویرایش هدف") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.SmallSpacing),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان هدف") },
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
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input ->
                        targetText = input.filter(Char::isDigit).take(5)
                        targetError = targetText.isNotEmpty() && (targetText.toIntOrNull() ?: 0) <= 0
                    },
                    label = { Text("مقدار هدف (اختیاری)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = targetError,
                    supportingText = {
                        if (targetError) Text("مقدار هدف باید بزرگ‌تر از صفر باشد.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "پیشرفت فعلی: ${if (base.id == 0L) "۰" else base.currentProgress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        base.copy(
                            title = title,
                            description = description,
                            date = date,
                            targetQuantity = targetText.toIntOrNull(),
                        ),
                    )
                },
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("حذف", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}