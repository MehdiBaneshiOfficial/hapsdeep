package com.lifecore.app.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifecore.app.domain.model.DashboardSummary
import java.time.LocalDateTime
import com.lifecore.app.domain.time.toPersianDigits
import com.lifecore.app.theme.LifeCoreDimens

@Composable
fun DateHeader(now: LocalDateTime, jalaliLabel: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(
                "امروز",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                jalaliLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            "${toPersianDigits(now.hour.toString().padStart(2, '0'))}:${
                toPersianDigits(now.minute.toString().padStart(2, '0'))
            }",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ProgressCard(summary: DashboardSummary?) {
    val percent = summary?.progressPercent ?: 0
    val animated by androidx.compose.animation.core.animateFloatAsState(
        targetValue = percent / 100f,
        label = "dashboard-progress",
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(LifeCoreDimens.CardCorner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(LifeCoreDimens.CardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "پیشرفت امروز",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${toPersianDigits(percent)}٪",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Metric("انجام‌شده", toPersianDigits(summary?.completedActivities ?: 0))
                Metric("باقی‌مانده", toPersianDigits(summary?.pendingActivities ?: 0))
                Metric("کل", toPersianDigits(summary?.totalActivities ?: 0))
                Metric(
                    "زمان برنامه",
                    com.lifecore.app.domain.time.formatDuration(summary?.plannedMinutes ?: 0),
                )
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
        )
    }
}

@Composable
fun NextActivityCard(summary: DashboardSummary?) {
    val next = summary?.nextActivity
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(LifeCoreDimens.CardCorner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(LifeCoreDimens.CardPadding)) {
            Text(
                "فعالیت بعدی",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (next == null) {
                Text(
                    "فعالیت بعدی برای امروز ثبت نشده است.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(next.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${com.lifecore.app.domain.time.formatMinuteOfDay(next.startMinute)} — ${
                        com.lifecore.app.domain.time.formatMinuteOfDay(next.endMinute)
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}