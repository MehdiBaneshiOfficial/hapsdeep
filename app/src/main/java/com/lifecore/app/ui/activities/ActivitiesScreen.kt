package com.lifecore.app.ui.activities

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
import com.lifecore.app.domain.model.Activity
import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.usecase.ValidationError
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.ui.common.ActivityCard
import com.lifecore.app.ui.common.ActivityEditorDialog
import com.lifecore.app.ui.common.ConfirmDeleteDialog
import com.lifecore.app.ui.common.EmptyState
import java.time.LocalDate

@Composable
fun ActivitiesScreen(
    date: LocalDate,
    activities: List<Activity>,
    onSave: (ActivityDraft) -> ValidationError?,
    onDelete: (Activity) -> Unit,
    onChangeStatus: (Activity, com.lifecore.app.domain.model.ActivityStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editor by remember { mutableStateOf<ActivityDraft?>(null) }
    var pendingDelete by remember { mutableStateOf<Activity?>(null) }
    var error by remember { mutableStateOf<ValidationError?>(null) }

    if (editor != null) {
        ActivityEditorDialog(
            initial = editor!!,
            date = date,
            errorMessage = error?.let { validationMessage(it) },
            onSave = { draft ->
                val result = onSave(draft)
                if (result == null) {
                    editor = null
                    error = null
                } else {
                    error = result
                }
            },
            onDismiss = {
                editor = null
                error = null
            },
        )
    }
    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_activity_title),
            message = stringResource(R.string.delete_activity_message),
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
                onClick = { editor = ActivityDraft(date = date) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.activities_add)) },
            )
        },
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier.padding(
                    start = LifeCoreDimens.ScreenPadding,
                    end = LifeCoreDimens.ScreenPadding,
                    top = LifeCoreDimens.ScreenPadding,
                ),
            ) {
                Text(
                    stringResource(R.string.activities_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    stringResource(R.string.activities_count, activities.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(LifeCoreDimens.ItemSpacing))
            }
            if (activities.isEmpty()) {
                EmptyState(stringResource(R.string.activities_empty))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = LifeCoreDimens.ScreenPadding,
                        end = LifeCoreDimens.ScreenPadding,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
                ) {
                    items(activities, key = { it.id }) { activity ->
                        ActivityCard(
                            activity = activity,
                            onEdit = {
                                editor = activity.toDraft()
                                error = null
                            },
                            onDelete = { pendingDelete = activity },
                            onToggleCompleted = {
                                val next = if (activity.status == com.lifecore.app.domain.model.ActivityStatus.COMPLETED) {
                                    com.lifecore.app.domain.model.ActivityStatus.PENDING
                                } else {
                                    com.lifecore.app.domain.model.ActivityStatus.COMPLETED
                                }
                                onChangeStatus(activity, next)
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun validationMessage(error: ValidationError): String = when (error) {
    ValidationError.TITLE_REQUIRED -> "عنوان را وارد کنید."
    ValidationError.INVALID_TIME_RANGE -> "زمان پایان باید بعد از زمان شروع باشد."
    ValidationError.INVALID_TARGET -> "مقدار هدف باید از صفر بزرگ تر باشد."
    ValidationError.INVALID_PROGRESS -> "مقدار پیشرفت معتبر نیست."
}