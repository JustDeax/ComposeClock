package com.justdeax.composeclock.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("preference")

class DataStoreManager(context: Context) {
    private val app = context.applicationContext
    private val default = AppSettings()

    companion object {
        private val KEY_SW_NOTIFICATION_MODE = booleanPreferencesKey("SW_NM")
    }

    val appSettings: Flow<AppSettings> = app.dataStore.data
        .map { preferences ->
            AppSettings(
                isNotificationMode = preferences[KEY_SW_NOTIFICATION_MODE]
                    ?: default.isNotificationMode
            )
        }

    val isNotificationMode: Flow<Boolean> =
        app.dataStore.data.map { preferences ->
            preferences[KEY_SW_NOTIFICATION_MODE] ?: default.isNotificationMode
        }

    suspend fun setNotificationMode(enabled: Boolean) {
        app.dataStore.edit { preferences ->
            preferences[KEY_SW_NOTIFICATION_MODE] = enabled
        }
    }
}