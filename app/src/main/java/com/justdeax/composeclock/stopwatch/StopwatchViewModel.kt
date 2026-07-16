package com.justdeax.composeclock.stopwatch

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
import com.justdeax.composeclock.App
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModel(application: Application) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<StopwatchService?>(null)

    private val serviceState get() = _serviceInstance.value ?: StopwatchService()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            _serviceInstance.value = (service as StopwatchService.LocalBinder).getService()
            restoreStopwatchState()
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

    val elapsedTime = _serviceInstance.flatMapLatest { service ->
        service?.elapsedTime ?: flowOf(0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val laps = _serviceInstance.flatMapLatest { service ->
        service?.laps ?: flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val intent = Intent(application, StopwatchService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private val dataStoreManager = (application as App).dataStoreManager

    private fun saveStopwatchState() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!serviceState.isNotificationMode) {
                val stopwatchState = serviceState.saveStopwatchState()
                dataStoreManager.swElapsedTimeBeforePause.set(stopwatchState.elapsedTimeBeforePause)
                dataStoreManager.swStartTimeStamp.set(stopwatchState.startTimeStamp)
                dataStoreManager.swIsRunning.set(stopwatchState.isRunning)
            }
        }
    }

    private fun saveLaps() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!serviceState.isNotificationMode) {
                dataStoreManager.swLapsJson.set(Json.encodeToString(laps.value))
            }
        }
    }

    private fun restoreStopwatchState() {
        viewModelScope.launch {
            if (!dataStoreManager.swNotificationMode.flow.first()) {
                val stopwatchState = StopwatchState(
                    dataStoreManager.swElapsedTimeBeforePause.flow.first(),
                    dataStoreManager.swStartTimeStamp.flow.first(),
                    dataStoreManager.swIsRunning.flow.first()
                )
                val lapsJson = dataStoreManager.swLapsJson.flow.first()
                val laps =
                    if (lapsJson == "") {
                        emptyList()
                    } else try {
                        Json.decodeFromString<List<Lap>>(lapsJson)
                    } catch (_: Exception) {
                        emptyList()
                    }

                serviceState.restoreStopwatchState(stopwatchState, laps)
            }
        }
    }

    private fun resetStopwatchState() {
        viewModelScope.launch {
            if (!serviceState.isNotificationMode) {
                dataStoreManager.swElapsedTimeBeforePause.reset()
                dataStoreManager.swStartTimeStamp.reset()
                dataStoreManager.swIsRunning.reset()
                dataStoreManager.swLapsJson.reset()
            }
        }
    }

    fun startResume(notificationMode: Boolean) {
        if (notificationMode) {
            val intent = Intent(application, StopwatchService::class.java).also {
                it.action = StopwatchAction.START_RESUME.name
            }
            ContextCompat.startForegroundService(application, intent)
        }
        serviceState.isNotificationMode = notificationMode
        serviceState.startResume()
        saveStopwatchState()
    }

    fun pause() {
        serviceState.pause()
        saveStopwatchState()
    }

    fun reset() {
        serviceState.reset()
        resetStopwatchState()
        val intent = Intent(application, StopwatchService::class.java)
        application.stopService(intent)
    }

    fun addLap() {
        serviceState.addLap()
        saveLaps()
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }
}