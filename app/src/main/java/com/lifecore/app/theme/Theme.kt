package com.lifecore.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.lifecore.app.domain.model.ActivityStatus
import com.lifecore.app.domain.model.ThemeMode

private val LightPrimary = Color(0xFF3D6B62)
private val LightPrimaryContainer = Color(0xFFD5E7E2)
private val LightSecondary = Color(0xFF5E655F)
private val LightBackground = Color(0xFFF6F7F9)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceVariant = Color(0xFFEDEFF1)
private val LightOutline = Color(0xFF74777B)
private val LightError = Color(0xFF8C3A35)

private val DarkPrimary = Color(0xFFA6D0C6)
private val DarkPrimaryContainer = Color(0xFF31534C)
private val DarkSecondary = Color(0xFFC3C8C2)
private val DarkBackground = Color(0xFF111418)
private val DarkSurface = Color(0xFF191C20)
private val DarkSurfaceVariant = Color(0xFF252A2E)
private val DarkOutline = Color(0xFF8E9196)
private val DarkError = Color(0xFFF2B8B5)

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF0B201C),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1E4DF),
    onSecondaryContainer = Color(0xFF1A1D1B),
    background = LightBackground,
    onBackground = Color(0xFF1A1C1E),
    surface = LightSurface,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF44474A),
    outline = LightOutline,
    error = LightError,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF17332D),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFC2EDE2),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF2D3130),
    secondaryContainer = Color(0xFF414744),
    onSecondaryContainer = Color(0xFFE1E4DF),
    background = DarkBackground,
    onBackground = Color(0xFFE3E2E6),
    surface = DarkSurface,
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC4C6CB),
    outline = DarkOutline,
    error = DarkError,
    onError = Color(0xFF601410),
)

@Immutable
data class LifeCoreStatusColors(
    val completed: Color,
    val completedContainer: Color,
    val skipped: Color,
    val skippedContainer: Color,
    val pending: Color,
    val pendingContainer: Color,
    val conflict: Color,
    val conflictContainer: Color,
)

private val LightStatusColors = LifeCoreStatusColors(
    completed = Color(0xFF286B58),
    completedContainer = Color(0xFFD4EDE3),
    skipped = Color(0xFF7A5B2E),
    skippedContainer = Color(0xFFF3E4CB),
    pending = Color(0xFF40566A),
    pendingContainer = Color(0xFFDCE6EF),
    conflict = Color(0xFF8C3A35),
    conflictContainer = Color(0xFFF6DAD7),
)

private val DarkStatusColors = LifeCoreStatusColors(
    completed = Color(0xFFA3D7C1),
    completedContainer = Color(0xFF23483D),
    skipped = Color(0xFFE4C58F),
    skippedContainer = Color(0xFF4D3D25),
    pending = Color(0xFFB1C8DC),
    pendingContainer = Color(0xFF293D4E),
    conflict = Color(0xFFF2B8B5),
    conflictContainer = Color(0xFF5C2625),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

@Composable
fun LifeCoreTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalStatusColors provides if (dark) DarkStatusColors else LightStatusColors,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = lifeCoreTypography(),
            content = content,
        )
    }
}

@Composable
fun statusColors(status: ActivityStatus): Pair<Color, Color> {
    val palette = LocalStatusColors.current
    return when (status) {
        ActivityStatus.COMPLETED -> palette.completed to palette.completedContainer
        ActivityStatus.PENDING -> palette.pending to palette.pendingContainer
        ActivityStatus.SKIPPED -> palette.skipped to palette.skippedContainer
    }
}