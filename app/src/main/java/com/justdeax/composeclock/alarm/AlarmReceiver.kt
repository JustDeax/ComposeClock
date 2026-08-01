package com.justdeax.composeclock.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.justdeax.composeclock.App
import com.justdeax.composeclock.data.EMPTY_LIST
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name)

        if (
            intent.action == ACTION_BOOT_COMPLETED ||
            intent.action == ACTION_LOCKED_BOOT_COMPLETED
        ) {
            rescheduleAllAlarms(context)
        } else if (
            intent.action == AlarmAction.RINGING.name &&
            alarmId != null
        ) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = AlarmAction.RINGING.name
                putExtra(AlarmAction.SET_ID.name, alarmId)
            }
            ContextCompat.startForegroundService(context, intent)
            reschedulingAlarm(context, alarmId)
        }
    }

    private fun rescheduleAllAlarms(context: Context) {
        val dataStoreManager = (context.applicationContext as App).dataStoreManager
        val alarmScheduler = AlarmScheduler(context)

        CoroutineScope(Dispatchers.IO).launch {
            val json = dataStoreManager.arAlarmsJson.flow.first()
            if (json != EMPTY_LIST) {
                try {
                    val alarms = Json.decodeFromString<List<Alarm>>(json)
                    alarms.filter { it.enable }.forEach { alarmScheduler.schedule(it) }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun reschedulingAlarm(context: Context, alarmId: String) {
        val dataStoreManager = (context.applicationContext as App).dataStoreManager
        val alarmScheduler = AlarmScheduler(context)

        CoroutineScope(Dispatchers.IO).launch {
            val json = dataStoreManager.arAlarmsJson.flow.first()
            if (json != EMPTY_LIST) {
                try {
                    val alarms = Json.decodeFromString<List<Alarm>>(json).toMutableList()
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
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    companion object {
        private const val ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED"
        private const val ACTION_LOCKED_BOOT_COMPLETED =
            "android.intent.action.LOCKED_BOOT_COMPLETED"
    }
}
