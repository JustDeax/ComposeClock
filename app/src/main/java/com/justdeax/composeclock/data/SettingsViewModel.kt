package com.justdeax.composeclock.data

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager

    val appThemeMode = dataStoreManager.appThemeMode
    val appThemeColor = dataStoreManager.appThemeColor
    val appThemePaletteStyle = dataStoreManager.appThemePaletteStyle
    val appStartPage = dataStoreManager.appStartPage
    val appScreenAlwaysOn = dataStoreManager.appScreenAlwaysOn

    val tmSoundUri = dataStoreManager.tmSoundUri
    val tmGraduallyIncreaseVolume = dataStoreManager.tmGraduallyIncreaseVolume
    val tmVibrate = dataStoreManager.tmVibrate

    val swNotificationMode = dataStoreManager.swNotificationMode
    val swTimeClickAction = dataStoreManager.swTimeClickAction

    fun <T> set(item: PreferenceItem<T>, value: T) {
        viewModelScope.launch {
            item.set(value)
        }
    }

    fun clearSettings() {
        viewModelScope.launch {
            dataStoreManager.clearDataStore()
        }
    }

    var isReady = mutableStateOf(false)
        private set

    var initialPage = mutableStateOf(DEFAULT_PAGE)
        private set

    var initialThemeMode = mutableIntStateOf(AppThemeMode.System.ordinal)
        private set

    var initialThemeColor = mutableIntStateOf(DYNAMIC_COLOR_HEX)
        private set

    var initialThemePaletteStyle = mutableIntStateOf(PaletteStyle.TonalSpot.ordinal)
        private set

    fun setupInitialData(intent: Intent?) {
        if (isReady.value) return

        viewModelScope.launch {
            dataStoreManager.apply {
                val data = preferences.first()
                initialPage.value = Page.entries.find { it.name == intent?.action }
                    ?: Page.entries.getOrElse(
                        data[appStartPage.key] ?: appStartPage.default
                    ) { DEFAULT_PAGE }
                initialThemeMode.intValue = data[appThemeMode.key]
                    ?: appThemeMode.default
                initialThemeColor.intValue = data[appThemeColor.key]
                    ?: appThemeColor.default
                initialThemePaletteStyle.intValue = data[appThemePaletteStyle.key]
                    ?: appThemePaletteStyle.default
            }
            isReady.value = true
        }
    }

    fun setupActivityData(intent: Intent?) {
        val defaultIntentExtra = -1488

        val intentThemeMode = intent?.getIntExtra(INTENT_THEME_MODE, defaultIntentExtra)
            ?: defaultIntentExtra
        val intentThemeColor = intent?.getIntExtra(INTENT_THEME_COLOR, defaultIntentExtra)
            ?: defaultIntentExtra
        val intentThemePaletteStyle =
            intent?.getIntExtra(INTENT_THEME_PALETTE_STYLE, defaultIntentExtra)
                ?: defaultIntentExtra

        if (intentThemeMode != defaultIntentExtra) initialThemeMode.intValue = intentThemeMode
        if (intentThemeColor != defaultIntentExtra) initialThemeColor.intValue = intentThemeColor
        if (intentThemePaletteStyle != defaultIntentExtra) initialThemePaletteStyle.intValue =
            intentThemePaletteStyle
    }
}