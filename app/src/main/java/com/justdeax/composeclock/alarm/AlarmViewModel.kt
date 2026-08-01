package com.justdeax.composeclock.alarm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.App
import com.justdeax.composeclock.data.defaultStateIn
import com.justdeax.composeclock.data.flowOnIO
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStoreManager = (application as App).dataStoreManager
    private val alarmScheduler = AlarmScheduler(application)

    val alarms = dataStoreManager.arAlarmsJson
        .flowOnIO<List<Alarm>>(default = emptyList())
        .defaultStateIn(viewModelScope, emptyList())

    val isVolumeLow: StateFlow<Boolean> = application.observeAlarmVolumeIsLow()
        .defaultStateIn(viewModelScope, SoundUtil.checkAlarmVolumeIsLow(application))

    private fun updateAlarms(newList: List<Alarm>) {
        val newJson = Json.encodeToString(newList.sortedBy { it.timeInMinutes })
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.arAlarmsJson.set(newJson)
        }
    }

    fun add(timeInMinutes: Int) {
        val currentList = alarms.value.toMutableList()
        val alarm = Alarm(
            enable = true,
            name = "",
            timeInMinutes = timeInMinutes,
            weekdays = emptySet()
        )
        currentList.add(alarm)
        alarmScheduler.schedule(alarm)
        updateAlarms(currentList)
    }

    fun update(alarm: Alarm) {
        val currentList = alarms.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == alarm.id }
        if (index != -1) {
            currentList[index] = alarm
            alarmScheduler.schedule(alarm)
            updateAlarms(currentList)
        }
    }

    fun remove(alarm: Alarm) {
        val currentList = alarms.value.toMutableList()
        if (currentList.removeIf { it.id == alarm.id }) {
            alarmScheduler.cancel(alarm)
            updateAlarms(currentList)
        }
    }
}