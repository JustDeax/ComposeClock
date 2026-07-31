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
import kotlinx.serialization.json.Json

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getStringExtra("ALARM_ID")

        if (intent.action == "android.intent.action.BOOT_COMPLETED" ||
            intent.action == "android.intent.action.LOCKED_BOOT_COMPLETED"
        ) {
            rescheduleAllAlarms(context)
            return
        }

        if (intent.action == "ACTION_ALARM_RING" && alarmId != null) {
            val serviceIntent = Intent(context, AlarmService::class.java).apply {
                putExtra("ALARM_ID", alarmId)
            }
            ContextCompat.startForegroundService(context, serviceIntent)
        }
    }

    private fun rescheduleAllAlarms(context: Context) {
        val dataStoreManager = (context.applicationContext as App).dataStoreManager
        val scheduler = AlarmScheduler(context)

        CoroutineScope(Dispatchers.IO).launch {
            val json = dataStoreManager.arAlarmsJson.flow.first()
            if (json != EMPTY_LIST) {
                try {
                    val alarms = Json.decodeFromString<List<Alarm>>(json)
                    alarms.filter { it.enable }.forEach { scheduler.schedule(it) }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
