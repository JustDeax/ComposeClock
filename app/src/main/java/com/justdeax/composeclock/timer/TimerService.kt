package com.justdeax.composeclock.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.RingtoneManager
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
    private lateinit var intentReset: PendingIntent
    private lateinit var intentAddMinute: PendingIntent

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

    private val _isEnded = MutableStateFlow(false)
    val isEnded = _isEnded.asStateFlow()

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
            Intent(this, MainActivity::class.java).also { it.action = Page.Timer.name },
            flag
        )
        intentStartResume = createPendingIntentService(2, TimerAction.START_RESUME)
        intentPause = createPendingIntentService(3, TimerAction.PAUSE)
        intentReset = createPendingIntentService(4, TimerAction.RESET)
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
                .addAction(R.drawable.round_stop_24, "Stop", intentReset)
        } else {
            builder.setContentTitle("$timeText Paused")
                .addAction(R.drawable.round_play_arrow_24, "Resume", intentStartResume)
                .addAction(R.drawable.round_stop_24, "Stop", intentReset)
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
                    _isEnded.value = true
                    triggerTimerFinish()
                }

                val currentSecond = currentTime / 1000
                if (isNotificationMode && currentSecond != previousSecond) {
                    previousSecond = currentSecond
                    val timeText = TimeF(currentTime).toSeconds()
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
            val timeText = TimeF(_elapsedTime.value).toSeconds()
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
            val timeText = TimeF(_elapsedTime.value).toSecondsWithMilliseconds()
            updateNotification(timeText)
        }
    }

    fun reset() {
        if (!_isStarted.value) return

        _isRunning.value = false
        _isStarted.value = true
        job?.cancel()
        _elapsedTime.value = totalTime
        onPauseTime = totalTime

        baseStop()
    }

    fun resetStop() {
        if (!_isStarted.value) return

        _isStarted.value = false
        _isRunning.value = false
        job?.cancel()
        _elapsedTime.value = 0L
        onPauseTime = 0L

        baseStop()
    }

    fun baseStop() {
        _isEnded.value = false

        if (isNotificationMode) {
            notificationManager.cancel(NOTIFICATION_FINISH_ID)
            scope.coroutineContext.cancelChildren()
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    fun triggerTimerFinish() {
        val alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val name = "Timer finished"

        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(NOTIFICATION_FINISH_CHANNEL_ID, name, importance).apply {

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()
            setSound(alarmSoundUri, audioAttributes)

            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 250, 500)
        }
        notificationManager.createNotificationChannel(channel)

        val contentIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, contentIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, NOTIFICATION_FINISH_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Timer finished")
            .setContentText(TimeF(totalTime).toTimerWords())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(alarmSoundUri)
            .setVibrate(longArrayOf(0, 500, 250, 500))

        notificationManager.notify(NOTIFICATION_FINISH_ID, builder.build())

//        triggerHardwareVibration()
    }

//    private fun triggerHardwareVibration() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            val vibratorManager =
//                getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
//            val vibrator = vibratorManager.defaultVibrator
//            // Вибрируем 1 секунду
//            vibrator.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
//        } else {
//            @Suppress("DEPRECATION")
//            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                vibrator.vibrate(
//                    VibrationEffect.createOneShot(
//                        1000,
//                        VibrationEffect.DEFAULT_AMPLITUDE
//                    )
//                )
//            } else {
//                @Suppress("DEPRECATION")
//                vibrator.vibrate(1000)
//            }
//        }
//    }

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "timer_service_channel"
        private const val NOTIFICATION_FINISH_CHANNEL_ID = "timer_finish_channel"
        private const val NOTIFICATION_ID = 67
        private const val NOTIFICATION_FINISH_ID = 144
    }
}