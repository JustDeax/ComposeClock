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
    val appStartPage = dataStoreManager.appStartPage
    val appScreenAlwaysOn = dataStoreManager.appScreenAlwaysOn

    val tmNotificationMode = dataStoreManager.tmNotificationMode
    val tmSound = dataStoreManager.tmSound
    val tmGraduallyIncreaseVolume = dataStoreManager.tmGraduallyIncreaseVolume
    val tmVibrate = dataStoreManager.tmVibrate

    val swNotificationMode = dataStoreManager.swNotificationMode
    val swVibrationOnAction = dataStoreManager.swVibrationOnAction
    val swTimeClickAction = dataStoreManager.swTimeClickAction

//    val swNotificationModeFirstTime = dataStoreManager.swNotificationModeFirstTime
//    val swNotifyHoldStartButtonFirstTime = dataStoreManager.swNotifyHoldStartButtonFirstTime

    fun <T> set(item: PreferenceItem<T>, value: T) {
        viewModelScope.launch {
            item.set(value)
        }
    }

    var isReady = mutableStateOf(false)
        private set

    var mainInitialPage: Page = Page.Alarm
        private set

    fun mainSetupInitialPage(intent: Intent?) {
        if (isReady.value) return

        val pageFromIntent = Page.entries.find { it.name == intent?.action }

        if (pageFromIntent == null) {
            viewModelScope.launch {
                val pageIndex = appStartPage.flow.first()
                mainInitialPage = Page.entries[pageIndex]
                isReady.value = true
            }
        } else {
            mainInitialPage = pageFromIntent
            isReady.value = true
        }
    }
}