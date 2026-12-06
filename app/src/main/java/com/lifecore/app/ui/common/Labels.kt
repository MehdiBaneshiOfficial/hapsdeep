package com.lifecore.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lifecore.app.R
import com.lifecore.app.domain.model.ActivityCategory
import com.lifecore.app.domain.model.ActivityPriority
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.ThemeMode
import com.lifecore.app.domain.time.formatMinuteOfDay

@StringRes
fun ActivityCategory.labelRes(): Int = when (this) {
    ActivityCategory.WORK -> R.string.category_work
    ActivityCategory.STUDY -> R.string.category_study
    ActivityCategory.PROGRAMMING -> R.string.category_programming
    ActivityCategory.EXERCISE -> R.string.category_exercise
    ActivityCategory.SLEEP -> R.string.category_sleep
    ActivityCategory.REST -> R.string.category_rest
    ActivityCategory.ENTERTAINMENT -> R.string.category_entertainment
    ActivityCategory.PERSONAL -> R.string.category_personal
    ActivityCategory.OTHER -> R.string.category_other
}

@StringRes
fun ActivityPriority.labelRes(): Int = when (this) {
    ActivityPriority.LOW -> R.string.priority_low
    ActivityPriority.MEDIUM -> R.string.priority_medium
    ActivityPriority.HIGH -> R.string.priority_high
}

@StringRes
fun ActivityStatus.labelRes(): Int = when (this) {
    ActivityStatus.PENDING -> R.string.status_pending
    ActivityStatus.COMPLETED -> R.string.status_completed
    ActivityStatus.SKIPPED -> R.string.status_skipped
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@Composable
fun categoryLabel(category: ActivityCategory): String =
    stringResource(category.labelRes())

@Composable
fun priorityLabel(priority: ActivityPriority): String =
    stringResource(priority.labelRes())

@Composable
fun statusLabel(status: ActivityStatus): String =
    stringResource(status.labelRes())

@Composable
fun minuteLabel(minute: Int): String = formatMinuteOfDay(minute)