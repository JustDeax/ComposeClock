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
import com.justdeax.composeclock.data.AppJson
import com.justdeax.composeclock.data.EMPTY_LIST
import com.justdeax.composeclock.data.defaultStateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModel(application: Application) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<StopwatchService?>(null)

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
    }.defaultStateIn(viewModelScope, false)

    val isRunning = _serviceInstance.flatMapLatest { service ->
        service?.isRunning ?: flowOf(false)
    }.defaultStateIn(viewModelScope, false)

    val elapsedTime = _serviceInstance.flatMapLatest { service ->
        service?.elapsedTime ?: flowOf(0L)
    }.defaultStateIn(viewModelScope, 0L)

    val laps = _serviceInstance.flatMapLatest { service ->
        service?.laps ?: flowOf(emptyList())
    }.defaultStateIn(viewModelScope, emptyList())

    private val dataStoreManager = (application as App).dataStoreManager

    val tapTimeAction = dataStoreManager.swTapTimeAction.flow

    init {
        val intent = Intent(application, StopwatchService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun saveStopwatchState() {
        viewModelScope.launch {
            _serviceInstance.value?.let { service ->
                if (!service.isNotificationMode) {
                    val stopwatchState = service.saveStopwatchState()
                    dataStoreManager.swElapsedTimeBeforePause.set(stopwatchState.elapsedTimeBeforePause)
                    dataStoreManager.swStartTimeStamp.set(stopwatchState.startTimeStamp)
                    dataStoreManager.swIsRunning.set(stopwatchState.isRunning)
                }
            }
        }
    }

    private fun saveLaps() {
        viewModelScope.launch {
            _serviceInstance.value?.let { service ->
                if (!service.isNotificationMode) {
                    val lapsJson = withContext(Dispatchers.IO) {
                        AppJson.encodeToString(laps.value)
                    }
                    dataStoreManager.swLapsJson.set(lapsJson)
                }
            }
        }
    }

    private fun resetStopwatchState() {
        viewModelScope.launch {
            if (_serviceInstance.value?.isNotificationMode != true) {
                dataStoreManager.swElapsedTimeBeforePause.reset()
                dataStoreManager.swStartTimeStamp.reset()
                dataStoreManager.swIsRunning.reset()
                dataStoreManager.swLapsJson.reset()
            }
        }
    }

    private fun restoreStopwatchState() {
        viewModelScope.launch {
            dataStoreManager.apply {
                val data = userPreferences.first()
                if (!(data[swNotificationMode.key] ?: swNotificationMode.default)) {
                    val stopwatchState = StopwatchState(
                        elapsedTimeBeforePause = data[swElapsedTimeBeforePause.key]
                            ?: swElapsedTimeBeforePause.default,
                        startTimeStamp = data[swStartTimeStamp.key]
                            ?: swStartTimeStamp.default,
                        isRunning = data[swIsRunning.key]
                            ?: swIsRunning.default
                    )
                    val lapsJson = data[swLapsJson.key] ?: swLapsJson.default
                    val restoredLaps =
                        if (lapsJson == EMPTY_LIST) {
                            emptyList()
                        } else withContext(Dispatchers.IO) {
                            try {
                                AppJson.decodeFromString<List<Lap>>(lapsJson)
                            } catch (_: Exception) {
                                null
                            }
                        }

                    if (restoredLaps == null) {
                        dataStoreManager.swLapsJson.reset()
                    }

                    _serviceInstance.value?.restoreStopwatchState(stopwatchState, restoredLaps ?: emptyList())
                }
            }
        }
    }

    fun startResume() {
        if (isRunning.value) return

        viewModelScope.launch {
            val notificationMode = dataStoreManager.swNotificationMode.flow.first()
            if (!isStarted.value && notificationMode) {
                val intent = Intent(application, StopwatchService::class.java).apply {
                    action = StopwatchAction.START_RESUME.name
                }
                ContextCompat.startForegroundService(application, intent)
            }
            _serviceInstance.value?.updateNotificationMode(notificationMode)
            _serviceInstance.value?.startResume()
            saveStopwatchState()
        }
    }

    fun pause() {
        _serviceInstance.value?.pause()
        saveStopwatchState()
    }

    fun reset() {
        _serviceInstance.value?.reset()
        resetStopwatchState()
        val intent = Intent(application, StopwatchService::class.java)
        application.stopService(intent)
    }

    fun addLap() {
        _serviceInstance.value?.addLap()
        saveLaps()
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }
}