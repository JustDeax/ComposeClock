package com.justdeax.composeclock.timer

import android.annotation.SuppressLint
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
import com.justdeax.composeclock.App
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.MainActivity
import com.justdeax.composeclock.activity.RingingActivity
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.util.ServiceId
import com.justdeax.composeclock.util.SoundPlayManager
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedTimerWords
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class TimerService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    private lateinit var notificationManager: NotificationManager
    private lateinit var appIntent: PendingIntent
    private lateinit var startResumeIntent: PendingIntent
    private lateinit var pauseIntent: PendingIntent
    private lateinit var resetIntent: PendingIntent
    private lateinit var addMinuteIntent: PendingIntent
    private lateinit var soundPlayManager: SoundPlayManager

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var job: Job? = null
    private var ringingJob: Job? = null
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

    private val _totalTime = MutableStateFlow(0L)
    val totalTime = _totalTime.asStateFlow()

    private val dataStoreManager by lazy { (application as App).dataStoreManager }

    override fun onCreate() {
        super.onCreate()
        setupNotification()
        soundPlayManager = SoundPlayManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY
        when (action) {
            TimerAction.START_RESUME.name -> startResume(
                intent.getLongExtra(TimerAction.SET_TOTAL_TIME.name, 0L)
            )

            TimerAction.PAUSE.name -> pause()
            TimerAction.RESET.name -> reset(false)
            TimerAction.ADD_MINUTE.name -> addMinute()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    private fun createPendingIntentActivity(cls: Class<out Any>) =
        PendingIntent.getActivity(
            this,
            REQUEST_CODE,
            Intent(this, cls).also {
                it.action = Page.Timer.name
                if (cls == RingingActivity::class.java) {
                    it.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    it.putExtra(TimerAction.SET_TOTAL_TIME.name, _totalTime.value)
                    it.putExtra(TimerAction.SET_EXPIRED_TIME.name, System.currentTimeMillis())
                }
            },
            FLAGS
        )

    private fun createPendingIntentService(code: Int, action: TimerAction) =
        PendingIntent.getService(
            this,
            code,
            Intent(this, TimerService::class.java).also { it.action = action.name },
            FLAGS
        )

    private fun setupNotification() {
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val notificationChannel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            getString(R.string.tm_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(notificationChannel)

        val expiredNotificationChannel = NotificationChannel(
            EXPIRED_NOTIF_CHANNEL_ID,
            getString(R.string.tm_finish_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(expiredNotificationChannel)

        appIntent = createPendingIntentActivity(MainActivity::class.java)
        startResumeIntent =
            createPendingIntentService(REQUEST_CODE + 1, TimerAction.START_RESUME)
        pauseIntent =
            createPendingIntentService(REQUEST_CODE + 2, TimerAction.PAUSE)
        resetIntent =
            createPendingIntentService(REQUEST_CODE + 3, TimerAction.RESET)
        addMinuteIntent =
            createPendingIntentService(REQUEST_CODE + 4, TimerAction.ADD_MINUTE)
    }

    private fun getNotification(timeText: String): Notification {
        @SuppressLint("FullScreenIntentPolicy")
        val builder = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.hourglass_24dp_e3e3e3_fill0_wght500_grad0_opsz24)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setFullScreenIntent(appIntent, false)
            .setContentIntent(appIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .setSilent(true)
            .setRequestPromotedOngoing(true)

        if (_isRunning.value) {
            builder
                .setContentTitle(getString(R.string.tm_notification, timeText))
                .addAction(R.drawable.round_pause_24, getString(R.string.pause), pauseIntent)
                .addAction(
                    R.drawable.round_exposure_plus_1_24,
                    getString(R.string.add_minute),
                    addMinuteIntent
                )
        } else {
            builder
                .setContentTitle(getString(R.string.tm_notification_paused, timeText))
                .addAction(
                    R.drawable.round_play_arrow_24,
                    getString(R.string.resume),
                    startResumeIntent
                )
                .addAction(R.drawable.round_refresh_24, getString(R.string.reset), resetIntent)
        }
        return builder.build()
    }

    private fun getExpiredNotification(timeText: String): Notification {
        val fullScreenIntent = createPendingIntentActivity(RingingActivity::class.java)

        @SuppressLint("FullScreenIntentPolicy")
        val builder = NotificationCompat.Builder(this, EXPIRED_NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.hourglass_24dp_e3e3e3_fill1_wght500_grad0_opsz24)
            .setContentTitle(
                getString(
                    R.string.tm_notification_expired,
                    TimeF(_totalTime.value).toLocalizedTimerWords(this)
                )
            )
            .setContentText(timeText)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenIntent, true)
            .setContentIntent(appIntent)
            .setColorized(true)
            .setAutoCancel(false)
            .setOngoing(true)
            .addAction(R.drawable.round_refresh_24, getString(R.string.reset), resetIntent)
            .addAction(R.drawable.round_add_24, getString(R.string.add_minute), addMinuteIntent)
        return builder.build()
    }

    private fun updateNotification(timeText: String) {
        notificationManager.notify(
            NOTIF_ID,
            if (_isEnded.value) getExpiredNotification(timeText)
            else getNotification(timeText)
        )
    }

    private fun startRinging() {
        stopRinging()

        ringingJob = scope.launch {
            dataStoreManager.apply {
                val data = settingsPreferences.first()
                val soundUri = data[tmSoundUri.key]
                    ?: tmSoundUri.default
                val gradually = data[tmGraduallyIncreaseVolume.key]
                    ?: tmGraduallyIncreaseVolume.default
                val vibrate = data[tmVibrate.key]
                    ?: tmVibrate.default

                if (!isActive) return@launch

                soundPlayManager.start(
                    soundUri,
                    gradually,
                    vibrate,
                    R.raw.root_and_rise
                )
            }
        }
    }

    private fun stopRinging() {
        ringingJob?.cancel()
        ringingJob = null
        soundPlayManager.stop()
    }

    private fun startTimerLoop() {
        job?.cancel()
        job = scope.launch {
            while (_isRunning.value) {
                val currentTime = onPauseTime - (System.currentTimeMillis() - startTimeStamp)
                _elapsedTime.value = currentTime

                if (!_isEnded.value && currentTime <= 0L) {
                    _isEnded.value = true
                    startRinging()
                }

                val currentSecond = currentTime / 1000
                if (currentSecond != previousSecond) {
                    previousSecond = currentSecond
                    val timeText = TimeF(currentTime).toTimerSeconds()
                    updateNotification(timeText)
                }
                delay(250.milliseconds)
            }
        }
    }

    fun startResume(totalTime: Long = 0L) {
        if (_isRunning.value) return

        if (totalTime != 0L) _totalTime.value = totalTime

        if (!_isStarted.value) onPauseTime = _totalTime.value

        _isStarted.value = true
        _isRunning.value = true
        startTimeStamp = System.currentTimeMillis()

        startTimerLoop()

        val timeText = TimeF(_elapsedTime.value).toTimerSeconds()
        val notification = getNotification(timeText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    fun pause() {
        if (!_isRunning.value) return

        _isRunning.value = false
        job?.cancel()
        onPauseTime = _elapsedTime.value

        val timeText = TimeF(_elapsedTime.value).toTimerSeconds()
        updateNotification(timeText)
    }

    fun reset(isStop: Boolean) {
        if (!_isStarted.value) return

        stopRinging()

        _isRunning.value = false
        _isStarted.value = !isStop
        _isEnded.value = false
        job?.cancel()

        val resetTime = if (isStop) 0L else _totalTime.value
        _elapsedTime.value = resetTime
        onPauseTime = resetTime

        scope.coroutineContext.cancelChildren()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    fun addMinute() {
        if (!_isStarted.value) return

        val minute = 60000L
        if (_isEnded.value) {
            _isEnded.value = false
            val addedTime = -_elapsedTime.value + minute
            onPauseTime += addedTime
            _elapsedTime.value += addedTime
            _isEnded.value = false
            stopRinging()
        } else {
            _totalTime.value += minute
            onPauseTime += minute
            _elapsedTime.value += minute
        }

        val timeText = TimeF(_elapsedTime.value).toTimerSeconds()
        updateNotification(timeText)
    }

    companion object {
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        private const val NOTIF_CHANNEL_ID = ServiceId.TIMER_NOTIF_CHANNEL_ID
        private const val EXPIRED_NOTIF_CHANNEL_ID = ServiceId.TIMER_EXPIRED_CHANNEL_ID
        private const val NOTIF_ID = ServiceId.TIMER_NOTIF_ID
        private const val REQUEST_CODE = ServiceId.TIMER_REQUEST_CODE
    }
}
