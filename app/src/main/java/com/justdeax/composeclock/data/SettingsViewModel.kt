package com.justdeax.composeclock.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.justdeax.composeclock.App

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager

    val appThemeMode = dataStoreManager.appThemeMode
    val appFirstPage = dataStoreManager.appFirstPage
    val appVibrationMode = dataStoreManager.appVibrationMode
    val appScreenAlwaysOn = dataStoreManager.appScreenAlwaysOn

    val swNotificationMode = dataStoreManager.swNotificationMode
    val swTapOnClock = dataStoreManager.swTapOnClock

    val swElapsedTimeBeforePause = dataStoreManager.swElapsedTimeBeforePause
    val swStartTimeStamp = dataStoreManager.swStartTimeStamp
    val swIsRunning = dataStoreManager.swIsRunning
    val swLaps = dataStoreManager.swLaps
    val swNotificationModeFirstTime = dataStoreManager.swNotificationModeFirstTime
    val swNotifyHoldStartButtonFirstTime = dataStoreManager.swNotifyHoldStartButtonFirstTime
}