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
    val appFirstPage = preference(intPreferencesKey("FP"), 2)
    val appVibrationMode = preference(booleanPreferencesKey("IVM"), false)
    val appScreenAlwaysOn = preference(booleanPreferencesKey("SAO"), false)

    val alrDismissStyle = 0
    val alrSilenceAfter = 0
    val alrSnoozeLength = 0
    val alrGraduallyIncreaseVolume = 0
    val alrVolume = 0

    val tmSound = 0
    val tmGraduallyIncreaseVolume = 0
    val tmVibrate = 0
    val tmHideAdditionalButtons = 0

    val swNotificationMode = preference(booleanPreferencesKey("SW_NM"), true)
    val swTimeClickAction = preference(intPreferencesKey("SW_TCA"), 0)
    val swElapsedTimeBeforePause = preference(longPreferencesKey("SW_ETBP"), 0L)
    val swStartTimeStamp = preference(longPreferencesKey("SW_STT"), 0L)
    val swIsRunning = preference(booleanPreferencesKey("SW_IR"), false)
    val swLapsJson = preference(stringPreferencesKey("SW_L"), "")

    val swNotificationModeFirstTime = preference(booleanPreferencesKey("SW_NMFTD"), true)
    val swNotifyHoldStartButtonFirstTime = preference(booleanPreferencesKey("SW_LSFTD"), true)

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