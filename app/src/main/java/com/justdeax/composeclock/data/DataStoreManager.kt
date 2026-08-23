package com.justdeax.composeclock.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.justdeax.composeclock.alarm.AlarmVolumeButtonAction
import com.justdeax.composeclock.alarm.NULL_WEEKDAY
import com.justdeax.composeclock.stopwatch.StopwatchTapAction
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settingsDataStore")
val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "userDataStore")

class DataStoreManager(context: Context) {
    private val settingsDataStore = context.applicationContext.settingsDataStore
    private val userDataStore = context.applicationContext.userDataStore

    val settingsPreferences: Flow<Preferences> = settingsDataStore.data
    val userPreferences: Flow<Preferences> = userDataStore.data

    val appThemeMode = preference(intPreferencesKey("A_TM"), AppThemeMode.System.ordinal)
    val appThemeColor = preference(intPreferencesKey("A_TC"), AppThemeColor.STANDARD.hex)
    val appThemePaletteStyle =
        preference(intPreferencesKey("AT_PS"), AppThemePaletteStyle.TonalSpot.ordinal)
    val appStartPage = preference(intPreferencesKey("A_SP"), DEFAULT_PAGE.ordinal)
    val appScreenAlwaysOn = preference(booleanPreferencesKey("A_SAO"), false)
    val appSettingsLaunchedTimes = userPreference(intPreferencesKey("A_SLT"), 0)

    //Alarm (ar)
    val arGraduallyIncreaseVolume = preference(booleanPreferencesKey("AR_GIV"), false)
    val arSnoozeLength = preference(intPreferencesKey("AR_SL"), 10)
    val arVolumeButtonAction =
        preference(intPreferencesKey("AR_VBA"), AlarmVolumeButtonAction.CONTROL_VOLUME.ordinal)
    val arFirstWeekday = preference(intPreferencesKey("AR_FW"), NULL_WEEKDAY)
    val arPreviousSoundUri = preference(stringPreferencesKey("AR_PSU"), SoundUtil.ALARM_IS_RINGING)
    val arPreviousVibrate = preference(booleanPreferencesKey("AR_PV"), false)
    val arAlarmsJson = userPreference(stringPreferencesKey("AR_AJ"), EMPTY_LIST)
    //ADD ALARM VOLUME IN THE SETTINGS

    //Timer (tm)
    val tmSoundUri = preference(stringPreferencesKey("TM_SU"), SoundUtil.TIMER_EXPIRED)
    val tmGraduallyIncreaseVolume = preference(booleanPreferencesKey("TM_GIV"), false)
    val tmVibrate = preference(booleanPreferencesKey("TM_V"), false)
    val tmSavedJson = userPreference(stringPreferencesKey("TM_SJ"), EMPTY_LIST)

    //Pomodoro Timer (pt)
//    val ptWorkMinutes = preference(intPreferencesKey("PT_WM"), 30)
//    val ptBreakMinutes = preference(intPreferencesKey("PT_BM"), 5)
    //WITHOUT LONG BREAK TIME

    //Stopwatch (sw)
    val swNotificationMode = userPreference(booleanPreferencesKey("SW_NM"), true)
    val swTapTimeAction =
        preference(intPreferencesKey("SW_TTA"), StopwatchTapAction.RESUME_PAUSE.ordinal)
    val swElapsedTimeBeforePause = userPreference(longPreferencesKey("SW_ETP"), 0L)
    val swStartTimeStamp = userPreference(longPreferencesKey("SW_STT"), 0L)
    val swIsRunning = userPreference(booleanPreferencesKey("SW_IR"), false)
    val swLapsJson = userPreference(stringPreferencesKey("SW_L"), EMPTY_LIST)

    //World clock (wc)
    //val wcAnalogStyle = preference(booleanPreferencesKey("WS_AS"), true)
    //CHANGE IN THE SETTINGS
    //> DATE AND TIME, TEMPERATURE UNITS SETTINGS, HOME TIME ZONE

    private fun <T> preference(key: Preferences.Key<T>, default: T) =
        PreferenceItem(settingsDataStore, key, default)

    private fun <T> userPreference(key: Preferences.Key<T>, default: T) =
        PreferenceItem(userDataStore, key, default)

    suspend fun clearSettingsDataStore() {
        settingsDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

fun <T> Flow<T>.standardStateIn(scope: CoroutineScope, default: T): StateFlow<T> =
    this.stateIn(scope, SharingStarted.WhileSubscribed(5000), default)

inline fun <reified T> PreferenceItem<String>.flowOnIO(default: T) = this.flow
    .map { json ->
        if (json.isBlank() || json == EMPTY_LIST) {
            default
        } else {
            runCatching { AppJson.decodeFromString<T>(json) }.getOrElse {
                default
            }
        }
    }
    .flowOn(Dispatchers.IO)

class PreferenceItem<T>(
    private val dataStore: DataStore<Preferences>,
    val key: Preferences.Key<T>,
    val default: T
) {
    val flow: Flow<T> = dataStore.data.map { preferences ->
        preferences[key] ?: default
    }

    suspend fun set(value: T) {
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    suspend fun reset() {
        dataStore.edit { preferences ->
            preferences.remove(key)
        }
    }
}
