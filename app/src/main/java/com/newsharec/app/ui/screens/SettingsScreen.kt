package com.newsharec.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.newsharec.app.R

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    themeMode: String,
    languageTag: String,
    onThemeModeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onReplayIntro: () -> Unit
) {
    Column(modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
        Card {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleLarge)
                SettingChoice(stringResource(R.string.theme_system), themeMode == "SYSTEM") { onThemeModeChange("SYSTEM") }
                SettingChoice(stringResource(R.string.theme_light), themeMode == "LIGHT") { onThemeModeChange("LIGHT") }
                SettingChoice(stringResource(R.string.theme_dark), themeMode == "DARK") { onThemeModeChange("DARK") }
            }
        }
        Card {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleLarge)
                SettingChoice(stringResource(R.string.language_system), languageTag == "system") { onLanguageChange("system") }
                SettingChoice(stringResource(R.string.language_english), languageTag == "en") { onLanguageChange("en") }
                SettingChoice(stringResource(R.string.language_arabic), languageTag == "ar") { onLanguageChange("ar") }
            }
        }
        OutlinedButton(onClick = onReplayIntro, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.replay_intro))
        }
        Text(stringResource(R.string.settings_saved),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SettingChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyLarge)
    }
}