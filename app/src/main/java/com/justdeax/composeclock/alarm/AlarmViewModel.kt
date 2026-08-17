package com.justdeax.composeclock.alarm

import android.app.Application
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import com.justdeax.composeclock.data.AppJson
import com.justdeax.composeclock.data.flowOnIO
import com.justdeax.composeclock.data.standardStateIn
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager
    private val alarmScheduler = AlarmScheduler(application)

    val alarms = dataStoreManager.arAlarmsJson
        .flowOnIO<List<Alarm>>(default = emptyList())
        .standardStateIn(viewModelScope, emptyList())

    val weekdaysOrderState = dataStoreManager.arFirstWeekday.flow
        .map { WeekdaysOrder(it) }
        .standardStateIn(viewModelScope, WeekdaysOrder(NULL_WEEKDAY))

    val isVolumeLow = callbackFlow {
        application.apply {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    trySend(SoundUtil.checkAlarmVolumeIsLow(this@apply))
                }
            }
            contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                observer
            )
            trySend(SoundUtil.checkAlarmVolumeIsLow(this@apply))
            awaitClose {
                contentResolver.unregisterContentObserver(observer)
            }
        }
    }.standardStateIn(viewModelScope, SoundUtil.checkAlarmVolumeIsLow(application))

    private suspend fun updateAlarms(newList: List<Alarm>) {
        val newJson = withContext(Dispatchers.IO) {
            AppJson.encodeToString(newList.sortedBy { it.timeInMinutes })
        }
        dataStoreManager.arAlarmsJson.set(newJson)
    }

    fun add(timeInMinutes: Int, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val soundUri = dataStoreManager.arPreviousSoundUri.flow.first()
            val vibrate = dataStoreManager.arPreviousVibrate.flow.first()

            val alarm = Alarm(
                timeInMinutes = timeInMinutes,
                soundUri = soundUri,
                vibrate = vibrate
            )

            val scheduledDay = alarmScheduler.schedule(alarm)
            if (scheduledDay != null) {
                onResult(alarmScheduler.getLocalizedElapsedTime(scheduledDay, timeInMinutes))
            }

            val currentList = alarms.value.toMutableList()
            currentList.add(alarm.copy(scheduledDay = scheduledDay))
            updateAlarms(currentList)
        }
    }

    fun update(alarm: Alarm, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val currentList = alarms.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == alarm.id }
            if (index == -1) return@launch

            if (alarm.soundUri != SoundUtil.SILENT) {
                dataStoreManager.arPreviousSoundUri.set(alarm.soundUri)
                dataStoreManager.arPreviousVibrate.set(alarm.vibrate)
            }

            val scheduledDay = alarmScheduler.schedule(alarm)
            if (scheduledDay != null) {
                onResult(alarmScheduler.getLocalizedElapsedTime(scheduledDay, alarm.timeInMinutes))
            }

            currentList[index] = alarm.copy(scheduledDay = scheduledDay)
            updateAlarms(currentList)
        }
    }

    fun remove(alarm: Alarm) {
        viewModelScope.launch {
            val currentList = alarms.value.toMutableList()
            if (!currentList.removeIf { it.id == alarm.id }) return@launch

            alarmScheduler.cancel(alarm)
            updateAlarms(currentList)
        }
    }
}
