package com.justdeax.composeclock.timer

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class TimerService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    private val binder = LocalBinder()
    override fun onBind(intent: Intent?): IBinder = binder

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var job: Job? = null

    private var onPauseTime = 0L
    private var startTimeStamp = 0L
    private var previousSecond = 0L

    private val _isStarted = MutableStateFlow(false)
    val isStarted = _isStarted.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime = _elapsedTime.asStateFlow()

    var isNotificationMode = true

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { actionName ->
            when (actionName) {
                TimerAction.RESUME.name -> resume()
                TimerAction.PAUSE.name -> pause()
                TimerAction.RESET.name -> reset()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    fun startTimerLoop() {
        _isRunning.value = true
        startTimeStamp = System.currentTimeMillis()

        job?.cancel()
        job = scope.launch {
            while (_isRunning.value) {
                val currentTime = onPauseTime - (System.currentTimeMillis() - startTimeStamp)
                _elapsedTime.value = currentTime

                if (currentTime <= 0L) {
                    _elapsedTime.value = 0L
                    finishTimer()
                    break
                }

                val currentSecond = currentTime / 1000
                if (isNotificationMode && currentSecond != previousSecond) {
                    previousSecond = currentSecond
                }
                delay(500.milliseconds)
            }
        }
    }

    fun start(totalTime: Long) {
        if (_isRunning.value) return

        _isStarted.value = true
        onPauseTime = totalTime
        previousSecond = 0L

        resume()
    }

    fun resume() {
        if (_isRunning.value || !_isStarted.value) return

        startTimerLoop()

//        if (isNotificationMode) {
//            val timeText = TimeF(_elapsedTime.value).toSecondsFull()
//            val notification = getNotification(timeText)
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
//                startForeground(
//                    NOTIFICATION_ID,
//                    notification,
//                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
//                )
//            } else {
//                startForeground(NOTIFICATION_ID, notification)
//            }
//        }
    }

    fun pause() {
        if (!_isRunning.value) return

        _isRunning.value = false
        job?.cancel()
        onPauseTime = _elapsedTime.value

//        if (isNotificationMode) {
//            val timeText = TimeF(_elapsedTime.value).toSecondsFullWithMilliseconds()
//            updateNotification(timeText)
//        }
    }

    fun reset() {
        if (!_isStarted.value) return

        _isRunning.value = false
        _isStarted.value = false
        job?.cancel()
        _elapsedTime.value = 0L
        onPauseTime = 0L
        previousSecond = 0L

        if (isNotificationMode) {
            scope.coroutineContext.cancelChildren()
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    fun finishTimer() {
        //updateNotification("! FINISH, TIMER IS OVER !")
    }

    companion object {
//        private const val NOTIFICATION_CHANNEL_ID = "timer_service_channel"
//        private const val NOTIFICATION_ID = 67
    }
}