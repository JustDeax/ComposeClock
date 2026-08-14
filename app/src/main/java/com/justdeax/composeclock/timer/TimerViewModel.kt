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
import com.justdeax.composeclock.data.AppJson
import com.justdeax.composeclock.data.defaultStateIn
import com.justdeax.composeclock.data.flowOnIO
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.fromCharsToMilliseconds
import com.justdeax.composeclock.util.toLocalizedTimerWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModel(application: Application) : AndroidViewModel(application) {
    private val _serviceInstance = MutableStateFlow<TimerService?>(null)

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
    }.defaultStateIn(viewModelScope, false)

    val isRunning = _serviceInstance.flatMapLatest { service ->
        service?.isRunning ?: flowOf(false)
    }.defaultStateIn(viewModelScope, false)

    val elapsedTime = _serviceInstance.flatMapLatest { service ->
        service?.elapsedTime ?: flowOf(0L)
    }.defaultStateIn(viewModelScope, 0L)

    val isEnded = _serviceInstance.flatMapLatest { service ->
        service?.isEnded ?: flowOf(false)
    }.defaultStateIn(viewModelScope, false)

    val totalTime = _serviceInstance.flatMapLatest { service ->
        service?.totalTime ?: flowOf(0L)
    }.defaultStateIn(viewModelScope, 0L)

    private val dataStoreManager = (application as App).dataStoreManager

    val savedTimers = dataStoreManager.tmSavedJson
        .flowOnIO<List<SavedTimer>>(default = emptyList())
        .defaultStateIn(viewModelScope, emptyList())

    init {
        val intent = Intent(application, TimerService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private suspend fun updateSavedTimers(newList: List<SavedTimer>) {
        val newJson = withContext(Dispatchers.IO) {
            AppJson.encodeToString(newList)
        }
        dataStoreManager.tmSavedJson.set(newJson)
    }

    fun moveSavedTimer(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val currentList = savedTimers.value.toMutableList()
            if (currentList.isEmpty() || fromIndex !in currentList.indices || toIndex !in currentList.indices) return@launch

            val movedItem = currentList.removeAt(fromIndex)
            currentList.add(toIndex, movedItem)
            updateSavedTimers(currentList)
        }
    }

    fun addSavedTimer(): SavedTimerState {
        val chars = _timerChars.value
        val charsString = chars.concatToString()
        if (charsString == DEFAULT_TIMER_CHARS) return SavedTimerState.ZERO_TIME

        val currentList = savedTimers.value.toMutableList()

        if (currentList.last().chars == charsString) return SavedTimerState.DUPLICATE

        viewModelScope.launch {
            val words = TimeF(
                TimeF.fromCharsToMilliseconds(charsString)
            ).toLocalizedTimerWords(application)

            currentList.add(SavedTimer(words, charsString))
            updateSavedTimers(currentList)
        }
        return SavedTimerState.OK
    }

    fun removeSavedTimer(index: Int) {
        viewModelScope.launch {
            val currentList = savedTimers.value.toMutableList()
            if (index !in currentList.indices) return@launch

            currentList.removeAt(index)
            updateSavedTimers(currentList)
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
            index == text.lastIndex -> index = 0
            text[index + 1] == ':' -> index += 2
            else -> index++
        }

        _timerChars.value = text
        _charIndex.value = index
    }

    fun textChange(chars: String) {
        _timerChars.value = chars.toCharArray()
    }

    fun startResume() {
        if (!isStarted.value) {
            val totalTime = TimeF.fromCharsToMilliseconds(_timerChars.value.concatToString())
            if (totalTime == 0L) return

            _timerChars.value = DEFAULT_TIMER_CHARS.toCharArray()
            _charIndex.value = INITIAL_CHAR_INDEX

            val intent = Intent(application, TimerService::class.java).apply {
                action = TimerAction.START_RESUME.name
                putExtra(TimerAction.SET_TOTAL_TIME.name, totalTime)
            }
            ContextCompat.startForegroundService(application, intent)
            _serviceInstance.value?.startResume(totalTime)
        } else {
            _serviceInstance.value?.startResume()
        }
    }

    fun pause() {
        _serviceInstance.value?.pause()
    }

    fun reset(isStop: Boolean) {
        _serviceInstance.value?.reset(isStop)
        val intent = Intent(application, TimerService::class.java)
        application.stopService(intent)
    }

    fun addMinute() {
        _serviceInstance.value?.addMinute()
    }

    override fun onCleared() {
        application.unbindService(serviceConnection)
    }

    companion object {
        const val DEFAULT_TIMER_CHARS = "00:00:00"
        const val INITIAL_CHAR_INDEX = 3
    }
}