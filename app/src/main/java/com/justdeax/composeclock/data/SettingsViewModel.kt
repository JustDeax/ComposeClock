package com.justdeax.composeclock.data

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import com.justdeax.composeclock.alarm.NULL_WEEKDAY
import com.justdeax.composeclock.alarm.WeekdaysOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager

    val appThemeMode = dataStoreManager.appThemeMode
    val appThemeColor = dataStoreManager.appThemeColor
    val appThemePaletteStyle = dataStoreManager.appThemePaletteStyle
    val appStartPage = dataStoreManager.appStartPage
    val appScreenAlwaysOn = dataStoreManager.appScreenAlwaysOn
    val appSettingsLaunchedTimes = dataStoreManager.appSettingsLaunchedTimes

    val arGraduallyIncreaseVolume = dataStoreManager.arGraduallyIncreaseVolume
    val arSnoozeLength = dataStoreManager.arSnoozeLength
    val arVolumeButtonAction = dataStoreManager.arVolumeButtonAction
    val arFirstWeekday = dataStoreManager.arFirstWeekday

    val tmSoundUri = dataStoreManager.tmSoundUri
    val tmGraduallyIncreaseVolume = dataStoreManager.tmGraduallyIncreaseVolume
    val tmVibrate = dataStoreManager.tmVibrate

    val swNotificationMode = dataStoreManager.swNotificationMode
    val swTapTimeAction = dataStoreManager.swTapTimeAction

    init {
        viewModelScope.launch {
            updateArFirstWeekday()
        }
    }

    fun <T> set(item: PreferenceItem<T>, value: T) {
        viewModelScope.launch {
            item.set(value)
        }
    }

    fun clearSettings() {
        viewModelScope.launch {
            dataStoreManager.clearSettingsDataStore()
            updateArFirstWeekday()
        }
    }

    fun appSettingsLaunchedTimesIncrease() {
        viewModelScope.launch {
            appSettingsLaunchedTimes.set(appSettingsLaunchedTimes.flow.first() + 1)
        }
    }

    suspend fun updateArFirstWeekday() {
        dataStoreManager.apply {
            if (dataStoreManager.arFirstWeekday.flow.first() == NULL_WEEKDAY) {
                dataStoreManager.arFirstWeekday.set(WeekdaysOrder.getSystemFirstDayIndex())
            }
        }
    }

    private val _isReady = mutableStateOf(false)
    val isReady: State<Boolean> = _isReady

    private val _initialPage = mutableStateOf(DEFAULT_PAGE)
    val initialPage: State<Page> = _initialPage

    private val _initialThemeMode = mutableIntStateOf(AppThemeData().mode)
    val initialThemeMode: State<Int> = _initialThemeMode

    private val _initialThemeColor = mutableIntStateOf(AppThemeData().color)
    val initialThemeColor: State<Int> = _initialThemeColor

    private val _initialThemePaletteStyle = mutableIntStateOf(AppThemeData().paletteStyle)
    val initialThemePaletteStyle: State<Int> = _initialThemePaletteStyle

    fun setupInitialData(intent: Intent?) {
        if (_isReady.value) return

        viewModelScope.launch {
            dataStoreManager.apply {
                val data = settingsPreferences.first()
                _initialPage.value = Page.entries.find { it.name == intent?.action }
                    ?: Page.entries[data[appStartPage.key] ?: appStartPage.default]
                _initialThemeMode.intValue = data[appThemeMode.key]
                    ?: appThemeMode.default
                _initialThemeColor.intValue = data[appThemeColor.key]
                    ?: appThemeColor.default
                _initialThemePaletteStyle.intValue = data[appThemePaletteStyle.key]
                    ?: appThemePaletteStyle.default
            }
            _isReady.value = true
        }
    }

    fun setupActivityData(intent: Intent?) {
        val appThemeData = getThemeDataIntent(intent)
        _initialThemeMode.intValue = appThemeData.mode
        _initialThemeColor.intValue = appThemeData.color
        _initialThemePaletteStyle.intValue = appThemeData.paletteStyle
    }

    companion object {
        private const val INTENT_THEME_MODE = "theme_mode"
        private const val INTENT_THEME_COLOR = "theme color"
        private const val INTENT_THEME_PALETTE_STYLE = "theme palette style"

        fun getThemeDataIntent(intent: Intent?): AppThemeData {
            return if (intent == null) {
                AppThemeData()
            } else {
                AppThemeData(
                    intent.getIntExtra(
                        INTENT_THEME_MODE,
                        AppThemeData().mode
                    ),
                    intent.getIntExtra(
                        INTENT_THEME_COLOR,
                        AppThemeData().color
                    ),
                    intent.getIntExtra(
                        INTENT_THEME_PALETTE_STYLE,
                        AppThemeData().paletteStyle
                    )
                )
            }
        }

        fun setThemeDataIntent(
            packageContext: Context,
            cls: Class<out Any>,
            appThemeData: AppThemeData
        ): Intent {
            val intent = Intent(packageContext, cls).apply {
                putExtra(INTENT_THEME_MODE, appThemeData.mode)
                putExtra(INTENT_THEME_COLOR, appThemeData.color)
                putExtra(INTENT_THEME_PALETTE_STYLE, appThemeData.paletteStyle)
            }
            return intent
        }

        suspend fun getThemeDataFromPreferences(application: Application): AppThemeData {
            val dataStoreManager = (application as App).dataStoreManager
            return with(dataStoreManager) {
                val data = settingsPreferences.first()
                AppThemeData(
                    data[appThemeMode.key]
                        ?: appThemeMode.default,
                    data[appThemeColor.key]
                        ?: appThemeColor.default,
                    data[appThemePaletteStyle.key]
                        ?: appThemePaletteStyle.default
                )
            }
        }
    }
}
