package com.justdeax.composeclock.timer

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModel(application: Application) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<TimerService?>(null)

    private val serviceState get() = _serviceInstance.value ?: TimerService()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            _serviceInstance.value = (service as TimerService.LocalBinder).getService()

            //restoreStopwatchState()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            _serviceInstance.value = null
        }
    }

    val elapsedTime = _serviceInstance.flatMapLatest { service ->
        service?.elapsedTime ?: flowOf(0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val isRunning = _serviceInstance.flatMapLatest { service ->
        service?.isRunning ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isStarted = _serviceInstance.flatMapLatest { service ->
        service?.isStarted ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        val intent = Intent(application, TimerService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

//    private val dataStoreManager = (application as App).dataStoreManager

//    private fun saveStopwatchState() {
//        viewModelScope.launch(Dispatchers.IO) {
//            if (!serviceState.isNotificationMode) {
//                val stopwatchState = serviceState.saveStopwatchState()
//                dataStoreManager.swElapsedTimeBeforePause.set(stopwatchState.elapsedTimeBeforePause)
//                dataStoreManager.swStartTimeStamp.set(stopwatchState.startTimeStamp)
//                dataStoreManager.swIsRunning.set(stopwatchState.isRunning)
//            }
//        }
//    }

//    private fun restoreStopwatchState() {
//        viewModelScope.launch {
//            if (!dataStoreManager.swNotificationMode.flow.first()) {
//                val stopwatchState = StopwatchState(
//                    dataStoreManager.swElapsedTimeBeforePause.flow.first(),
//                    dataStoreManager.swStartTimeStamp.flow.first(),
//                    dataStoreManager.swIsRunning.flow.first()
//                )
//                val lapsJson = dataStoreManager.swLapsJson.flow.first()
//                val laps =
//                    if (lapsJson == "") emptyList() else Json.decodeFromString<List<Lap>>(lapsJson)
//
//                serviceState.restoreStopwatchState(stopwatchState, laps)
//            }
//        }
//    }

//    private fun resetStopwatchState() {
//        viewModelScope.launch {
//            if (!serviceState.isNotificationMode) {
//                dataStoreManager.swElapsedTimeBeforePause.reset()
//                dataStoreManager.swStartTimeStamp.reset()
//                dataStoreManager.swIsRunning.reset()
//                dataStoreManager.swLapsJson.reset()
//            }
//        }
//    }

    fun start(notificationMode: Boolean, totalTime: Long) {
        if (notificationMode) {
            val intent = Intent(application, TimerService::class.java).also {
                it.action = TimerAction.START.name
            }
            ContextCompat.startForegroundService(application, intent)
        }
        serviceState.isNotificationMode = notificationMode
        serviceState.start(totalTime)
//        saveStopwatchState()
    }

    fun pause() {
        serviceState.pause()
//        saveStopwatchState()
    }

    fun reset() {
        serviceState.reset()
//        resetStopwatchState()
        val intent = Intent(application, TimerService::class.java)
        application.stopService(intent)
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }

    private val _timerChars = MutableStateFlow("00:00:00".toCharArray())
    val timerChars = _timerChars.asStateFlow()

    private var _timerIndex = MutableStateFlow(0)
    val timerIndex = _timerIndex.asStateFlow()

    private val timerText get() = _timerChars.value

    private var index
        get() = _timerIndex.value
        set(value) {
            _timerIndex.value = value
        }

    fun textAppend(char: Char) {
        timerText[index] = char

        if (index == timerText.lastIndex) {
            index = 0
        } else if (timerText[index + 1] == ':') {
            index += 2
        } else {
            index++
        }
    }

    fun textBackspace() {
        if (index == 0) {
            index = timerText.lastIndex
        } else if (timerText[index - 1] == ':') {
            index -= 2
        } else {
            index--
        }

        timerText[index] = '0'
    }

    fun textNextField() {
        if (index == timerText.lastIndex || index == timerText.lastIndex - 1) {
            index = 0
        } else if (timerText[index + 1] == ':') {
            index += 2
        } else {
            index += 3
        }
    }

    fun textToMilliseconds(): Long {
        val t = timerText
            .filter { it != ':' }
            .map { it.digitToInt() }

        val hours = t[1] * 10 + t[2]
        val minutes = t[4] * 10 + t[5] + hours * 60
        val seconds = t[7] * 10 + t[8] + minutes * 60

        return seconds.toLong() * 1000
    }
}