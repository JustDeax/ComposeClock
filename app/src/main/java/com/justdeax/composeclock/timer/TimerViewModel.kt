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

    val isStarted = _serviceInstance.flatMapLatest { service ->
        service?.isStarted ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isRunning = _serviceInstance.flatMapLatest { service ->
        service?.isRunning ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isEnded = _serviceInstance.flatMapLatest { service ->
        service?.isEnded ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val elapsedTime = _serviceInstance.flatMapLatest { service ->
        service?.elapsedTime ?: flowOf(0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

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

    fun start(notificationMode: Boolean) {
        val chars = _timerChars.value
            .filter { it != ':' }
            .map { it.digitToInt() }

        val hours = chars[0] * 10 + chars[1]
        val minutes = chars[2] * 10 + chars[3]
        val seconds = chars[4] * 10 + chars[5]

        val totalSeconds = (hours * 3600) + (minutes * 60) + seconds

        if (totalSeconds == 0) return

        _timerChars.value = DEFAULT_TIMER_CHARS.toCharArray()
        _charIndex.value = INITIAL_CHAR_INDEX

        if (notificationMode) {
            val intent = Intent(application, TimerService::class.java).also {
                it.action = TimerAction.START_RESUME.name
            }
            ContextCompat.startForegroundService(application, intent)
        }
        serviceState.isNotificationMode = notificationMode
        serviceState.totalTime = totalSeconds * 1000L + 100L
        serviceState.startResume()
//        saveStopwatchState()
    }

    fun resume() {
        serviceState.startResume()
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

    fun resetStop() {
        serviceState.resetStop()
//        resetStopwatchState()
        val intent = Intent(application, TimerService::class.java)
        application.stopService(intent)
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }

    private val _timerChars = MutableStateFlow(DEFAULT_TIMER_CHARS.toCharArray())
    val timerChars = _timerChars.asStateFlow()

    private val _charIndex = MutableStateFlow(INITIAL_CHAR_INDEX)
    val charIndex = _charIndex.asStateFlow()

    fun textAppend(char: Char) {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        text[index] = char

        if (index == text.lastIndex) {
            index = 0
        } else if (text[index + 1] == ':') {
            index += 2
        } else {
            index++
        }

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textBackspace() {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        if (index == 0) {
            index = text.lastIndex
        } else if (text[index - 1] == ':') {
            index -= 2
        } else {
            index--
        }

        text[index] = '0'

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textNextField() {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        if (index == text.lastIndex || index == text.lastIndex - 1) {
            index = 0
        } else if (text[index + 1] == ':') {
            index += 2
        } else {
            index += 3
        }

        _timerChars.value = text
        _charIndex.value = index
    }

    companion object {
        const val DEFAULT_TIMER_CHARS = "00:00:00"
        const val INITIAL_CHAR_INDEX = 3
    }
}