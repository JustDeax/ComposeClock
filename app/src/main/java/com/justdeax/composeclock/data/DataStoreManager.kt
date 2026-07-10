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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preference")

class DataStoreManager(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    private fun <T> preference(
        key: Preferences.Key<T>,
        default: T
    ) = PreferenceItem(dataStore, key, default)

    val appThemeMode = preference(intPreferencesKey("TM"), 0)
    val appStartPage = preference(intPreferencesKey("FP"), 2)
    val appScreenAlwaysOn = preference(booleanPreferencesKey("SAO"), false)

    //Alarm (ar)
    val arDismissStyle = 0
    val arSilenceAfter = 0
    val arSnoozeLength = 0
    val arGraduallyIncreaseVolume = 0
    val arVolume = 0

    //Timer (tm)
    val tmNotificationMode = preference(booleanPreferencesKey("TM_NM"), true)
    val tmSound = preference(booleanPreferencesKey("TM_S"), true)
    val tmGraduallyIncreaseVolume = preference(booleanPreferencesKey("TM_GIV"), true)
    val tmVibrate = preference(booleanPreferencesKey("TM_V"), false)

    //Stopwatch (sw)
    val swNotificationMode = preference(booleanPreferencesKey("SW_NM"), true)
    val swVibrationOnAction = preference(booleanPreferencesKey("IVM"), false)
    val swTimeClickAction = preference(intPreferencesKey("SW_TCA"), 1)

    val swElapsedTimeBeforePause = preference(longPreferencesKey("SW_ETBP"), 0L)
    val swStartTimeStamp = preference(longPreferencesKey("SW_STT"), 0L)
    val swIsRunning = preference(booleanPreferencesKey("SW_IR"), false)
    val swLapsJson = preference(stringPreferencesKey("SW_L"), "")

//    val swNotificationModeFirstTime = preference(booleanPreferencesKey("SW_NMFTD"), true)
//    val swNotifyHoldStartButtonFirstTime = preference(booleanPreferencesKey("SW_LSFTD"), true)

    //World Clock (wc)
    val wcStyle = 0
    val wsAutoHomeClock = 0
    val wsHomeTimeZone = 0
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