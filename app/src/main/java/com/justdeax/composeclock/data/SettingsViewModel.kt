package com.justdeax.composeclock.data

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager

    val appThemeMode = dataStoreManager.appThemeMode
    val appThemeColor = dataStoreManager.appThemeColor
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

    var initialThemeColor = mutableIntStateOf(-1)
        private set

    fun setupInitialData(intent: Intent?) {
        if (isReady.value) return

        viewModelScope.launch {
            dataStoreManager.apply {
                val data = preferences.first()
                initialThemeMode.intValue = data[appThemeMode.key]
                    ?: appThemeMode.default
                initialThemeColor.intValue = data[appThemeColor.key]
                    ?: appThemeColor.default
                initialPage.value = Page.entries.find { it.name == intent?.action }
                    ?: Page.entries.getOrElse(
                        data[appStartPage.key] ?: appStartPage.default
                    ) { DEFAULT_PAGE }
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

        if (intentThemeMode != defaultIntentExtra) initialThemeMode.intValue = intentThemeMode
        if (intentThemeColor != defaultIntentExtra) initialThemeColor.intValue = intentThemeColor
    }
}