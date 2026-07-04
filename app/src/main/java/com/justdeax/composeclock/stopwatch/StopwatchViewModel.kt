package com.justdeax.composeclock.stopwatch

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.justdeax.composeclock.data.AppSettings
import com.justdeax.composeclock.data.DataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModel(
    application: Application,
    private val dataStoreManager: DataStoreManager
) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<StopwatchService?>(null)
    val settings = dataStoreManager.appSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setNotificationMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setNotificationMode(enabled)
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

    val laps = _serviceInstance.flatMapLatest { service ->
        service?.laps ?: flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            _serviceInstance.value = (service as StopwatchService.LocalBinder).getService()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            _serviceInstance.value = null
        }
    }

    init {
        val intent = Intent(application, StopwatchService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun startResume() {
        val service = _serviceInstance.value ?: return
        service.isNotificationMode = settings.value.isNotificationMode
        service.startResume()
        if (settings.value.isNotificationMode) {
            val intent = Intent(application, StopwatchService::class.java)
            application.startForegroundService(intent)
        }
    }

    fun pause() {
        _serviceInstance.value?.pause()
        if (!settings.value.isNotificationMode) {
            val intent = Intent(application, StopwatchService::class.java)
            application.stopService(intent)
        }
    }

    fun reset() {
        _serviceInstance.value?.reset()
        val intent = Intent(application, StopwatchService::class.java)
        application.stopService(intent)
    }

    fun addLap() {
        _serviceInstance.value?.addLap()
    }

    override fun onCleared() {
        if (!settings.value.isNotificationMode)
            print("Cleared without Notification Mode")
        application.unbindService(serviceConnection)
    }
}