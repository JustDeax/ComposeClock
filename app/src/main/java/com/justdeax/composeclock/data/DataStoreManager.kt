package com.justdeax.composeclock.data

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.justdeax.composeclock.stopwatch.StopwatchClickAction
import com.justdeax.composeclock.ui.StandardColor
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preference")

class DataStoreManager(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    private fun <T> preference(
        key: Preferences.Key<T>,
        default: T
    ) = PreferenceItem(dataStore, key, default)

    suspend fun clearDataStore() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    val appThemeMode = preference(intPreferencesKey("TM"), AppThemeMode.System.ordinal)
    val appThemeColor = preference(intPreferencesKey("ASC"),
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -1
        else StandardColor.value.toInt()
    )
    val appStartPage = preference(intPreferencesKey("FP"), Page.Alarm.ordinal)
    val appScreenAlwaysOn = preference(booleanPreferencesKey("SAO"), false)

    //Alarm (ar)
//    val arDismissStyle = 0
//    val arSilenceAfter = 0
//    val arSnoozeLength = 0
//    val arGraduallyIncreaseVolume = 0
//    val arVolume = 0

    //Timer (tm)
    val tmSoundUri = preference(stringPreferencesKey("TM_S"), SoundUtil.DEFAULT)
    val tmGraduallyIncreaseVolume = preference(booleanPreferencesKey("TM_GIV"), false)
    val tmVibrate = preference(booleanPreferencesKey("TM_V"), false)

    val tmSavedJson = preference(stringPreferencesKey("TM_SJ"), "")

    //Pomodoro Timer (pt)
//    val ptWorkMinutes = preference(intPreferencesKey("PT_WM"), 30)
//    val ptBreakMinutes = preference(intPreferencesKey("PT_BM"), 5)
//    val ptLongBreakPeriod = preference(intPreferencesKey("PT_LBP"), 3)
//    val ptLongBreakMinutes = preference(intPreferencesKey("PT_LBM"), 15)

    //Stopwatch (sw)
    val swNotificationMode = preference(booleanPreferencesKey("SW_NM"), true)
    val swTimeClickAction =
        preference(intPreferencesKey("SW_TCA"), StopwatchClickAction.RESUME_PAUSE.ordinal)

    val swElapsedTimeBeforePause = preference(longPreferencesKey("SW_ETP"), 0L)
    val swStartTimeStamp = preference(longPreferencesKey("SW_STT"), 0L)
    val swIsRunning = preference(booleanPreferencesKey("SW_IR"), false)
    val swLapsJson = preference(stringPreferencesKey("SW_L"), "")

    //World Clock (wc)
//    val wcStyle = 0
//    val wcAutoHomeClock = 0
//    val wcHomeTimeZone = 0
}

class PreferenceItem<T>(
    private val dataStore: DataStore<Preferences>,
    private val key: Preferences.Key<T>,
    private val default: T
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