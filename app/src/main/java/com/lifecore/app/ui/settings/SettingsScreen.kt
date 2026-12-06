package com.lifecore.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifecore.app.BuildConfig
import com.lifecore.app.R
import com.lifecore.app.domain.model.ThemeMode
import com.lifecore.app.theme.LifeCoreDimens
import com.lifecore.app.ui.common.SectionHeader

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = LifeCoreDimens.ScreenPadding,
                end = LifeCoreDimens.ScreenPadding,
                top = LifeCoreDimens.ScreenPadding,
                bottom = LifeCoreDimens.SectionSpacing,
            ),
        verticalArrangement = Arrangement.spacedBy(LifeCoreDimens.ItemSpacing),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        SectionHeader(title = stringResource(R.string.settings_appearance))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(vertical = LifeCoreDimens.SmallSpacing)) {
                Text(
                    stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(
                        start = LifeCoreDimens.CardPadding,
                        end = LifeCoreDimens.CardPadding,
                        bottom = LifeCoreDimens.TinySpacing,
                    ),
                )
                ThemeMode.entries.forEach { mode ->
                    ThemeOption(
                        label = themeLabel(mode),
                        selected = mode == themeMode,
                        onSelect = { onThemeChange(mode) },
                    )
                }
            }
        }

        SectionHeader(title = stringResource(R.string.settings_language))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(LifeCoreDimens.CardPadding)) {
                Text(
                    stringResource(R.string.settings_language_persian),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    stringResource(R.string.settings_language_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionHeader(title = stringResource(R.string.settings_storage))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Text(
                stringResource(R.string.settings_storage_value),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(LifeCoreDimens.CardPadding),
            )
        }

        SectionHeader(title = stringResource(R.string.settings_about))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(LifeCoreDimens.CardPadding)) {
                Text(
                    stringResource(R.string.app_name) + " " + stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    stringResource(R.string.settings_about_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(LifeCoreDimens.SmallSpacing))
                Text(
                    stringResource(R.string.settings_version) + ": " + BuildConfig.VERSION_NAME,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = LifeCoreDimens.CardPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(LifeCoreDimens.SmallSpacing))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
}