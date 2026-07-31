package com.justdeax.composeclock.timer

import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentResolver
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.justdeax.composeclock.App
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.MainActivity
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.util.SoundUtil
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
    private var mediaPlayer: MediaPlayer? = null
    private var volumeAnimator: ValueAnimator? = null
    private var vibrator: Vibrator? = null
    private var ringingJob: Job? = null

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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { actionName ->
            when (actionName) {
                TimerAction.START_RESUME.name -> {
                    startResume(intent.getLongExtra(TimerAction.SET_TOTAL_TIME.name, 0L))
                }

                TimerAction.PAUSE.name -> pause()
                TimerAction.RESET.name -> reset(true)
                TimerAction.ADD_MINUTE.name -> addMinute()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    private fun createPendingIntentActivity() = PendingIntent.getActivity(
        this,
        NOTIFICATION_REQUEST_CODE + 1,
        Intent(this, MainActivity::class.java).also { it.action = Page.Timer.name },
        flag
    )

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
            getString(R.string.tm_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(notificationChannel)

        val notificationEndedChannel = NotificationChannel(
            NOTIFICATION_FINISH_CHANNEL_ID,
            getString(R.string.tm_finish_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(notificationEndedChannel)

        intentApp = createPendingIntentActivity()
        intentStartResume =
            createPendingIntentService(NOTIFICATION_REQUEST_CODE + 2, TimerAction.START_RESUME)
        intentPause =
            createPendingIntentService(NOTIFICATION_REQUEST_CODE + 3, TimerAction.PAUSE)
        intentReset =
            createPendingIntentService(NOTIFICATION_REQUEST_CODE + 4, TimerAction.RESET)
        intentAddMinute =
            createPendingIntentService(NOTIFICATION_REQUEST_CODE + 5, TimerAction.ADD_MINUTE)
    }

    private fun getNotification(timeText: String): Notification {
        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setAutoCancel(false)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(intentApp)
            .setOngoing(true)
            .setSilent(true)

        if (_isRunning.value) {
            builder
                .setContentTitle(getString(R.string.tm_notification, timeText))
                .addAction(R.drawable.round_pause_24, getString(R.string.pause), intentPause)
                .addAction(
                    R.drawable.round_exposure_plus_1_24,
                    getString(R.string.add_minute),
                    intentAddMinute
                )
        } else {
            builder
                .setContentTitle(getString(R.string.tm_notification_paused, timeText))
                .addAction(
                    R.drawable.round_play_arrow_24,
                    getString(R.string.resume),
                    intentStartResume
                )
                .addAction(R.drawable.round_stop_24, getString(R.string.stop), intentReset)
        }
        return builder.build()
    }

    private fun getEndedNotification(timeText: String): Notification {
        val builder = NotificationCompat.Builder(this, NOTIFICATION_FINISH_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(
                getString(
                    R.string.tm_notification_expired,
                    TimeF(_totalTime.value).toLocalizedTimerWords(this)
                )
            )
            .setContentText(timeText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(intentApp)
            .setColorized(true)
            .setAutoCancel(true)
            .setOngoing(true)
            .addAction(R.drawable.round_stop_24, getString(R.string.stop), intentReset)
        return builder.build()
    }

    private fun updateNotification(timeText: String) {
        notificationManager.notify(
            NOTIFICATION_ID,
            if (_isEnded.value) getEndedNotification(timeText)
            else getNotification(timeText)
        )
    }

    private fun stopRinging() {
        ringingJob?.cancel()
        ringingJob = null
        volumeAnimator?.cancel()
        volumeAnimator = null
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
    }

    private fun startRinging() {
        stopRinging()

        ringingJob = scope.launch {
            dataStoreManager.apply {
                val data = preferences.first()
                val soundUri = data[tmSoundUri.key]
                    ?: tmSoundUri.default
                val gradually = data[tmGraduallyIncreaseVolume.key]
                    ?: tmGraduallyIncreaseVolume.default
                val vibrate = data[tmVibrate.key]
                    ?: tmVibrate.default

                if (!isActive) return@launch

                if (soundUri != SoundUtil.SILENT) startMediaPlayer(soundUri, gradually)
                if (vibrate) startVibration()
            }
        }
    }

    private fun startMediaPlayer(soundUri: String, gradually: Boolean) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val standardSoundUri = Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(packageName)
            .appendPath(R.raw.root_and_rise.toString())
            .build()
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: standardSoundUri
        val uri = when (soundUri) {
            SoundUtil.TIMER_EXPIRED -> standardSoundUri
            SoundUtil.TIMER_SYSTEM_DEFAULT -> defaultSoundUri
            else -> soundUri.toUri()
        }

        if (!playUri(uri, attributes, gradually)) playUri(standardSoundUri, attributes, gradually)
    }

    private fun playUri(
        uri: Uri,
        attributes: AudioAttributes,
        gradually: Boolean
    ): Boolean {
        var player: MediaPlayer? = null
        return try {
            val initialVolume = if (gradually) 0.15f else 1f

            player = MediaPlayer().apply {
                setAudioAttributes(attributes)
                setDataSource(this@TimerService, uri)
                isLooping = true
                prepare()
                setVolume(initialVolume, initialVolume)
                start()
            }
            mediaPlayer = player
            if (gradually) startVolumeAnimation(player, initialVolume)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            player?.release()
            if (mediaPlayer == player) mediaPlayer = null
            false
        }
    }

    private fun startVolumeAnimation(player: MediaPlayer, initialVolume: Float) {
        volumeAnimator?.cancel()
        volumeAnimator = ValueAnimator.ofFloat(initialVolume, 1f).apply {
            duration = 20000L
            addUpdateListener { animator ->
                val value = animator.animatedValue as Float
                try {
                    if (mediaPlayer == player && player.isPlaying) {
                        player.setVolume(value, value)
                    } else {
                        animator.cancel()
                    }
                } catch (_: Exception) {
                    animator.cancel()
                }
            }
            start()
        }
    }

    private fun startVibration() {
        val pattern = longArrayOf(0, 500, 250, 500)
        val effect = VibrationEffect.createWaveform(pattern, 0)
        vibrator?.vibrate(effect)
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

    fun startResume(setTotalTime: Long = 0L) {
        if (_isRunning.value) return

        if (setTotalTime != 0L) _totalTime.value = setTotalTime

        if (!_isStarted.value) onPauseTime = _totalTime.value

        _isStarted.value = true
        _isRunning.value = true
        startTimeStamp = System.currentTimeMillis()

        startTimerLoop()

        val timeText = TimeF(_elapsedTime.value).toTimerSeconds()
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

        _elapsedTime.value = if (isStop) 0L else _totalTime.value
        onPauseTime = if (isStop) 0L else _totalTime.value

        scope.coroutineContext.cancelChildren()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    fun addMinute() {
        if (!_isStarted.value) return

        val minute = 60000L
        _totalTime.value += minute
        onPauseTime += minute
        _elapsedTime.value += minute

        val timeText = TimeF(_elapsedTime.value).toTimerSeconds()
        updateNotification(timeText)
    }

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "timer_service_channel"
        private const val NOTIFICATION_FINISH_CHANNEL_ID = "timer_finish_channel"
        private const val NOTIFICATION_ID = 67
        private const val NOTIFICATION_REQUEST_CODE = 764
    }
}