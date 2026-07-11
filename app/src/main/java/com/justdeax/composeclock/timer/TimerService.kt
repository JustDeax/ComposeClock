package com.justdeax.composeclock.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.justdeax.composeclock.MainActivity
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.util.TimeF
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

    private lateinit var notificationManager: NotificationManager
    private lateinit var intentApp: PendingIntent
    private lateinit var intentStartResume: PendingIntent
    private lateinit var intentPause: PendingIntent
    private lateinit var intentStop: PendingIntent

    private val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    else
        PendingIntent.FLAG_UPDATE_CURRENT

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
    var totalTime = 0L

    override fun onCreate() {
        super.onCreate()
        setupNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { actionName ->
            when (actionName) {
                TimerAction.START_RESUME.name -> startResume()
                TimerAction.PAUSE.name -> pause()
                TimerAction.RESET.name -> resetStop()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    private fun createPendingIntentService(code: Int, action: TimerAction) =
        PendingIntent.getService(
            this,
            code,
            Intent(this, TimerService::class.java).also { it.action = action.name },
            flag
        )

    private fun setupNotification() {
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notificationChannel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Timer Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(notificationChannel)

        intentApp = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).also { it.action = Page.Stopwatch.name },
            flag
        )
        intentStartResume = createPendingIntentService(2, TimerAction.START_RESUME)
        intentPause = createPendingIntentService(3, TimerAction.PAUSE)
        intentStop = createPendingIntentService(4, TimerAction.RESET)
    }

    private fun getNotification(timeText: String): Notification {
        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setAutoCancel(false)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(intentApp)
            .setOngoing(true)
            .setSilent(true)

        if (_isRunning.value) {
            builder.setContentTitle(timeText)
                .addAction(R.drawable.round_pause_24, "Pause", intentPause)
                .addAction(R.drawable.round_stop_24, "Stop", intentStop)
        } else {
            builder.setContentTitle("$timeText Paused")
                .addAction(R.drawable.round_play_arrow_24, "Resume", intentStartResume)
                .addAction(R.drawable.round_stop_24, "Stop", intentStop)
        }
        return builder.build()
    }

    private fun updateNotification(timeText: String) {
        notificationManager.notify(NOTIFICATION_ID, getNotification(timeText))
    }

    fun startTimerLoop() {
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
                    val timeText = TimeF(currentTime).toSecondsFull()
                    updateNotification(timeText)
                }
                delay(500.milliseconds)
            }
        }
    }

    fun startResume() {
        if (_isRunning.value) return

        if (!_isStarted.value) onPauseTime = totalTime

        _isStarted.value = true
        _isRunning.value = true
        startTimeStamp = System.currentTimeMillis()

        startTimerLoop()

        if (isNotificationMode) {
            val timeText = TimeF(_elapsedTime.value).toSecondsFull()
            val notification = getNotification(timeText)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    fun pause() {
        if (!_isRunning.value) return

        _isRunning.value = false
        job?.cancel()
        onPauseTime = _elapsedTime.value

        if (isNotificationMode) {
            val timeText = TimeF(_elapsedTime.value).toSecondsFullWithMilliseconds()
            updateNotification(timeText)
        }
    }

    fun baseReset() {

    }

    fun reset() {
        if (!_isStarted.value) return

        _isRunning.value = false
        _isStarted.value = true
        job?.cancel()
        _elapsedTime.value = 0L
        onPauseTime = totalTime
        previousSecond = 0L

        if (isNotificationMode) {
            scope.coroutineContext.cancelChildren()
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    fun resetStop() {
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
        updateNotification("! FINISH, TIMER IS OVER !")
    }

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "timer_service_channel"
        private const val NOTIFICATION_ID = 67
    }
}