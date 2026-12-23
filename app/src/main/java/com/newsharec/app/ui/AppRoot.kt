package com.newsharec.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.newsharec.app.R
import com.newsharec.app.ui.screens.HomeScreen
import com.newsharec.app.ui.screens.SettingsScreen
import com.newsharec.app.ui.screens.SimpleSectionScreen

@Composable
fun AppRoot(
    themeMode: String,
    languageTag: String,
    onThemeModeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onReplayIntro: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        R.string.home to "⌂", R.string.share to "↗", R.string.scanner to "◎",
        R.string.library to "▤", R.string.settings to "⚙"
    )
    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEachIndexed { index, tab ->
                NavigationBarItem(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    icon = { Text(tab.second) },
                    label = { Text(stringResource(tab.first)) }
                )
            }
        }
    }) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(Modifier.padding(padding), onOpenShare = { selectedTab = 1 })
            1 -> SimpleSectionScreen(Modifier.padding(padding),
                stringResource(R.string.share_title), stringResource(R.string.share_description),
                stringResource(R.string.start_sharing))
            2 -> SimpleSectionScreen(Modifier.padding(padding),
                stringResource(R.string.scanner_title), stringResource(R.string.module_placeholder))
            3 -> SimpleSectionScreen(Modifier.padding(padding),
                stringResource(R.string.library_title), stringResource(R.string.module_placeholder))
            else -> SettingsScreen(Modifier.padding(padding), themeMode, languageTag,
                onThemeModeChange, onLanguageChange, onReplayIntro)
        }
    }
}