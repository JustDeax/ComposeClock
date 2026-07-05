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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preference")

class DataStoreManager(context: Context) {
    private val dataStore = context.applicationContext.dataStore
    private val scope = CoroutineScope(Dispatchers.IO)

    private fun <T> preference(
        key: Preferences.Key<T>,
        default: T
    ) = PreferenceItem(dataStore, key, default, scope)

    val appThemeMode = preference(intPreferencesKey("TM"), 0)
    val appFirstPage = preference(intPreferencesKey("FP"), 0)
    val appVibrationMode = preference(booleanPreferencesKey("IVM"), false)
    val appScreenAlwaysOn = preference(booleanPreferencesKey("SAO"), false)

    val swNotificationMode = preference(booleanPreferencesKey("SW_NM"), true)
    val swTapOnClock = preference(intPreferencesKey("SW_TOC"), 0)
    val swElapsedTimeBeforePause = preference(longPreferencesKey("SW_ETBP"), 0L)
    val swStartTimeStamp = preference(longPreferencesKey("SW_STT"), 0L)
    val swIsRunning = preference(booleanPreferencesKey("SW_IR"), false)
    val swLaps = preference(stringPreferencesKey("SW_L"), "")

    val swNotificationModeFirstTime = preference(booleanPreferencesKey("SW_NMFTD"), true)
    val swNotifyHoldStartButtonFirstTime = preference(booleanPreferencesKey("SW_LSFTD"), true)
}

class PreferenceItem<T>(
    private val dataStore: DataStore<Preferences>,
    private val key: Preferences.Key<T>,
    private val default: T,
    private val scope: CoroutineScope
) {
    val flow: Flow<T> = dataStore.data.map { preferences ->
        preferences[key] ?: default
    }

    fun set(value: T) {
        scope.launch {
            dataStore.edit { preferences ->
                preferences[key] = value
            }
        }
    }
}