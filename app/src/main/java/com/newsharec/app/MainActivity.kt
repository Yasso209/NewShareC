package com.newsharec.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import com.newsharec.app.ui.AppRoot
import com.newsharec.app.ui.screens.IntroScreen
import com.newsharec.app.ui.theme.NewShareCTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("new_sharec_preferences", MODE_PRIVATE)
        setContent {
            var themeMode by remember {
                mutableStateOf(preferences.getString("theme_mode", "SYSTEM") ?: "SYSTEM")
            }
            var languageTag by remember { mutableStateOf(readApplicationLanguage()) }
            var showIntro by remember {
                mutableStateOf(!preferences.getBoolean("intro_seen", false))
            }
            val darkTheme = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }
            NewShareCTheme(darkTheme = darkTheme) {
                if (showIntro) {
                    IntroScreen(
                        onFinished = {
                            preferences.edit().putBoolean("intro_seen", true).apply()
                            showIntro = false
                        },
                        onSkip = {
                            preferences.edit().putBoolean("intro_seen", true).apply()
                            showIntro = false
                        }
                    )
                } else {
                    AppRoot(
                        themeMode = themeMode,
                        languageTag = languageTag,
                        onThemeModeChange = { mode ->
                            themeMode = mode
                            preferences.edit().putString("theme_mode", mode).apply()
                        },
                        onLanguageChange = { tag ->
                            languageTag = tag
                            val locales = if (tag == "system") LocaleListCompat.getEmptyLocaleList()
                            else LocaleListCompat.forLanguageTags(tag)
                            AppCompatDelegate.setApplicationLocales(locales)
                        },
                        onReplayIntro = { showIntro = true }
                    )
                }
            }
        }
    }

    private fun readApplicationLanguage(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (locales.isEmpty()) "system" else locales.get(0)?.language ?: "system"
    }
}