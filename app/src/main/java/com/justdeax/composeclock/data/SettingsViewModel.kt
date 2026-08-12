package com.justdeax.composeclock.data

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import com.justdeax.composeclock.alarm.NULL_WEEKDAY
import com.justdeax.composeclock.alarm.WeekdaysOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager

    val appThemeMode = dataStoreManager.appThemeMode
    val appThemeColor = dataStoreManager.appThemeColor
    val appThemePaletteStyle = dataStoreManager.appThemePaletteStyle
    val appStartPage = dataStoreManager.appStartPage
    val appScreenAlwaysOn = dataStoreManager.appScreenAlwaysOn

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
            dataStoreManager.apply {
                if (dataStoreManager.arFirstWeekday.flow.first() == NULL_WEEKDAY) {
                    dataStoreManager.arFirstWeekday.set(WeekdaysOrder.getSystemFirstDayIndex())
                }
            }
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
        }
    }

    var isReady = mutableStateOf(false)
        private set

    var initialPage = mutableStateOf(DEFAULT_PAGE)
        private set

    var initialThemeMode = mutableIntStateOf(AppThemeData().mode)
        private set

    var initialThemeColor = mutableIntStateOf(AppThemeData().color)
        private set

    var initialThemePaletteStyle = mutableIntStateOf(AppThemeData().paletteStyle)
        private set

    fun setupInitialData(intent: Intent?) {
        if (isReady.value) return

        viewModelScope.launch {
            dataStoreManager.apply {
                val data = settingsPreferences.first()
                initialPage.value = Page.entries.find { it.name == intent?.action }
                    ?: Page.entries[data[appStartPage.key] ?: appStartPage.default]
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
        val appThemeData = getThemeDataIntent(intent)
        initialThemeMode.intValue = appThemeData.mode
        initialThemeColor.intValue = appThemeData.color
        initialThemePaletteStyle.intValue = appThemeData.paletteStyle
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

        fun getThemeDataFromPreferences(application: Application): AppThemeData {
            return runBlocking {
                val dataStoreManager = (application as App).dataStoreManager
                with(dataStoreManager) {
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
}