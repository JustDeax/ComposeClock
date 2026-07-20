package com.justdeax.composeclock.data

import android.app.Application
import android.content.Intent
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

    var initialPage: Page = Page.Alarm
        private set

    fun setupInitialPage(intent: Intent?) {
        if (isReady.value) return

        val pageFromIntent = Page.entries.find { it.name == intent?.action }

        if (pageFromIntent == null) {
            viewModelScope.launch {
                val pageIndex = appStartPage.flow.first()
                initialPage = Page.entries[pageIndex]
                isReady.value = true
            }
        } else {
            initialPage = pageFromIntent
            isReady.value = true
        }
    }
}