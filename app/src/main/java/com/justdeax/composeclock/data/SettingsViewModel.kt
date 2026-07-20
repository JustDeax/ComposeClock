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

    var initialPage = mutableStateOf(Page.Alarm)
        private set

    var initialThemeMode = mutableIntStateOf(AppThemeMode.System.ordinal)
        private set

    var initialThemeColor = mutableIntStateOf(0xFF6750A4.toInt())
        private set

    fun setupInitialPage(intent: Intent?) {
        if (isReady.value) return

        viewModelScope.launch {
            initialThemeMode.intValue = appThemeMode.flow.first()
            initialThemeColor.intValue = appThemeColor.flow.first()

            val pageFromIntent = Page.entries.find { it.name == intent?.action }
            if (pageFromIntent == null) {
                val pageIndex = appStartPage.flow.first()
                initialPage.value = Page.entries[pageIndex]
            } else {
                initialPage.value = pageFromIntent
            }

            isReady.value = true
        }
    }
}