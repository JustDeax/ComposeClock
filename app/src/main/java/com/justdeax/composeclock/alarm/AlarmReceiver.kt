package com.justdeax.composeclock.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.justdeax.composeclock.App
import com.justdeax.composeclock.data.AppThemeData
import com.justdeax.composeclock.data.DataStoreManager
import com.justdeax.composeclock.data.EMPTY_LIST
import com.justdeax.composeclock.data.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name)

        if (action == ACTION_BOOT_COMPLETED || action == ACTION_LOCKED_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    rescheduleAllAlarms(context)
                } finally {
                    pendingResult.finish()
                }
            }
        } else if (action == AlarmAction.RINGING.name && alarmId != null) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dataStoreManager = (context.applicationContext as App).dataStoreManager
                    dataStoreManager.apply {
                        val data = preferences.first()
                        val appThemeMode = data[appThemeMode.key]
                            ?: appThemeMode.default
                        val appThemeColor = data[appThemeColor.key]
                            ?: appThemeColor.default
                        val appThemePaletteStyle = data[appThemePaletteStyle.key]
                            ?: appThemePaletteStyle.default

                        val alarm = getAlarmsFromDataStore {
                            data[arAlarmsJson.key] ?: arAlarmsJson.default
                        }.find { it.id == alarmId }
                        val snoozeLength = data[arSnoozeLength.key] ?: arSnoozeLength.default

                        val serviceIntent = SettingsViewModel.setThemeDataIntent(
                            context,
                            AlarmService::class.java,
                            AppThemeData(
                                appThemeMode,
                                appThemeColor,
                                appThemePaletteStyle
                            )
                        ).apply {
                            this.action = AlarmAction.RINGING.name
                            putExtra(AlarmAction.SET_ID.name, alarmId)
                            putExtra(AlarmAction.SET_NAME.name, alarm?.name)
                            putExtra(AlarmAction.SET_SNOOZE_LENGTH.name, snoozeLength)
                        }
                        ContextCompat.startForegroundService(context, serviceIntent)

                        if (alarm == null) return@launch

                        rescheduleAlarm(this, context, alarmId)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun rescheduleAllAlarms(context: Context) {
        val dataStoreManager = (context.applicationContext as App).dataStoreManager
        val alarmScheduler = AlarmScheduler(context)

        val alarms = getAlarmsFromDataStore {
            dataStoreManager.arAlarmsJson.flow.first()
        }
        alarms.filter { it.enable }.forEach { alarmScheduler.schedule(it) }
    }

    private suspend fun rescheduleAlarm(
        dataStoreManager: DataStoreManager,
        context: Context,
        alarmId: String
    ) {
        val alarmScheduler = AlarmScheduler(context)
        val alarms = getAlarmsFromDataStore {
            dataStoreManager.arAlarmsJson.flow.first()
        }.toMutableList()

        val index = alarms.indexOfFirst { it.id == alarmId }
        if (index != -1) {
            val alarm = alarms[index]
            if (alarm.weekdays.isEmpty()) {
                alarms[index] = alarm.copy(enable = false)
                val newJson = Json.encodeToString(alarms)
                dataStoreManager.arAlarmsJson.set(newJson)
            } else {
                alarmScheduler.schedule(alarm)
            }
        }
    }

    private suspend fun getAlarmsFromDataStore(
        action: suspend () -> String
    ): List<Alarm> {
        return try {
            val json = action()
            if (json != EMPTY_LIST) Json.decodeFromString<List<Alarm>>(json) else emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    companion object {
        private const val ACTION_BOOT_COMPLETED = Intent.ACTION_BOOT_COMPLETED
        private const val ACTION_LOCKED_BOOT_COMPLETED = Intent.ACTION_LOCKED_BOOT_COMPLETED
    }
}
