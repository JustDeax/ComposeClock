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
import com.justdeax.composeclock.App
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModel(application: Application) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<TimerService?>(null)

    private val serviceState get() = _serviceInstance.value ?: TimerService()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            _serviceInstance.value = (service as TimerService.LocalBinder).getService()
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

    val isEnded = _serviceInstance.flatMapLatest { service ->
        service?.isEnded ?: flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val totalTime = _serviceInstance.flatMapLatest { service ->
        service?.totalTime ?: flowOf(0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    init {
        val intent = Intent(application, TimerService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private val dataStoreManager = (application as App).dataStoreManager

    val savedTimers: StateFlow<List<SavedTimer>> = dataStoreManager.tmSavedJson.flow.map { json ->
        if (json == "") emptyList()
        else Json.decodeFromString<List<SavedTimer>>(json)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSavedTimer(newList: List<SavedTimer>) {
        val newJson = Json.encodeToString(newList)
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.tmSavedJson.set(newJson)
        }
    }

    fun moveSavedTimer(fromIndex: Int, toIndex: Int) {
        val currentList = savedTimers.value.toMutableList()
        if (fromIndex !in currentList.indices || toIndex !in currentList.indices) return

        val movedItem = currentList.removeAt(fromIndex)
        currentList.add(toIndex, movedItem)
        updateSavedTimer(currentList)
    }

    fun addSavedTimer() {
        val currentList = savedTimers.value.toMutableList()
        currentList.add(SavedTimer(timerChars = _timerChars.value))
        updateSavedTimer(currentList)
    }

    fun removeSavedTimer(index: Int) {
        val currentList = savedTimers.value.toMutableList()
        currentList.removeAt(index)
        updateSavedTimer(currentList)
    }

    fun updateSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.apply {
                serviceState.updateSettings(
                    tmSound.flow.first(),
                    tmGraduallyIncreaseVolume.flow.first(),
                    tmVibrate.flow.first()
                )
            }
        }
    }

    private val _timerChars = MutableStateFlow(DEFAULT_TIMER_CHARS.toCharArray())
    val timerChars = _timerChars.asStateFlow()

    private val _charIndex = MutableStateFlow(INITIAL_CHAR_INDEX)
    val charIndex = _charIndex.asStateFlow()

    fun textAppend(char: Char) {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        text[index] = char

        when {
            index == text.lastIndex -> index = 0
            text[index + 1] == ':' -> index += 2
            else -> index++
        }

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textBackspace() {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        when {
            index == 0 -> index = text.lastIndex
            text[index - 1] == ':' -> index -= 2
            else -> index--
        }

        text[index] = '0'

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textNextField() {
        val text = _timerChars.value.copyOf()
        var index = _charIndex.value

        when {
            index == text.lastIndex || index == text.lastIndex - 1 -> index = 0
            text[index + 1] == ':' -> index += 2
            else -> index += 3
        }

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textChange(timerChars: CharArray) {
        _timerChars.value = timerChars
    }

    fun startResume(notificationMode: Boolean = true) {
        if (!isStarted.value) {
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
            serviceState.startResume(totalSeconds * 1000L)
        }
        serviceState.startResume()
        updateSettings()
    }

    fun pause() {
        serviceState.pause()
    }

    fun reset(isStop: Boolean) {
        serviceState.reset(isStop)
        val intent = Intent(application, TimerService::class.java)
        application.stopService(intent)
    }

    fun addMinute() {
        serviceState.addMinute()
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }

    companion object {
        const val DEFAULT_TIMER_CHARS = "00:00:00"
        const val INITIAL_CHAR_INDEX = 3
    }
}