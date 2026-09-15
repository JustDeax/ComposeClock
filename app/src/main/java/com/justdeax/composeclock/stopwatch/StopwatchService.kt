package com.justdeax.composeclock.stopwatch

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
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.MainActivity
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.util.ServiceId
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

class StopwatchService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): StopwatchService = this@StopwatchService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    private lateinit var notificationManager: NotificationManager
    private lateinit var appIntent: PendingIntent
    private lateinit var startResumeIntent: PendingIntent
    private lateinit var pauseIntent: PendingIntent
    private lateinit var resetIntent: PendingIntent
    private lateinit var addLapIntent: PendingIntent

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var job: Job? = null
    private var elapsedTimeBeforePause = 0L
    private var startTimeStamp = 0L
    private var previousSecond = 0L

    private val _isStarted = MutableStateFlow(false)
    val isStarted = _isStarted.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime = _elapsedTime.asStateFlow()

    private val _laps = MutableStateFlow<List<Lap>>(emptyList())
    val laps = _laps.asStateFlow()

    var isNotificationMode = true
        private set

    fun updateNotificationMode(isNotificationMode: Boolean) {
        if (!isStarted.value) this.isNotificationMode = isNotificationMode
    }

    override fun onCreate() {
        super.onCreate()
        setupNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY
        when (action) {
            StopwatchAction.START_RESUME.name -> startResume()
            StopwatchAction.PAUSE.name -> pause()
            StopwatchAction.RESET.name -> reset()
            StopwatchAction.ADD_LAP.name -> addLap()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    private fun createPendingIntentActivity() =
        PendingIntent.getActivity(
            this,
            REQUEST_CODE,
            Intent(this, MainActivity::class.java).also { it.action = Page.Stopwatch.name },
            FLAGS
        )

    private fun createPendingIntentService(code: Int, action: StopwatchAction) =
        PendingIntent.getService(
            this,
            code,
            Intent(this, StopwatchService::class.java).also { it.action = action.name },
            FLAGS
        )

    private fun setupNotification() {
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val notificationChannel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            getString(R.string.sw_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(notificationChannel)

        appIntent = createPendingIntentActivity()
        startResumeIntent =
            createPendingIntentService(REQUEST_CODE + 1, StopwatchAction.START_RESUME)
        pauseIntent =
            createPendingIntentService(REQUEST_CODE + 2, StopwatchAction.PAUSE)
        resetIntent =
            createPendingIntentService(REQUEST_CODE + 3, StopwatchAction.RESET)
        addLapIntent =
            createPendingIntentService(REQUEST_CODE + 4, StopwatchAction.ADD_LAP)
    }

    private fun getNotification(timeText: String): Notification {
        @SuppressLint("FullScreenIntentPolicy")
        val builder = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setFullScreenIntent(appIntent, false)
            .setContentIntent(appIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .setSilent(true)
            .setRequestPromotedOngoing(true)

        val currentLaps = _laps.value
        val lapItem = if (currentLaps.isEmpty()) "" else {
            val lap = currentLaps.first()
            "${lap.index}. ${lap.timeText} | ${lap.deltaText}"
        }

        if (_isRunning.value) {
            builder
                .setContentTitle(getString(R.string.sw_notification, timeText))
                .setContentText(lapItem)
                .addAction(R.drawable.round_pause_24, getString(R.string.pause), pauseIntent)
                .addAction(R.drawable.round_flag_24, getString(R.string.add_lap), addLapIntent)
        } else {
            builder
                .setContentTitle(getString(R.string.sw_notification_paused, timeText))
                .setContentText(lapItem)
                .addAction(
                    R.drawable.round_play_arrow_24,
                    getString(R.string.resume),
                    startResumeIntent
                )
                .addAction(R.drawable.round_refresh_24, getString(R.string.reset), resetIntent)
        }
        return builder.build()
    }

    private fun updateNotification(timeText: String) {
        notificationManager.notify(NOTIF_ID, getNotification(timeText))
    }

    fun saveStopwatchState(): StopwatchState {
        return StopwatchState(
            elapsedTimeBeforePause,
            startTimeStamp,
            _isRunning.value
        )
    }

    fun restoreStopwatchState(stopwatchState: StopwatchState, laps: List<Lap>) {
        isNotificationMode = false

        if (stopwatchState.startTimeStamp == 0L) return

        _isStarted.value = true
        _isRunning.value = stopwatchState.isRunning

        elapsedTimeBeforePause = stopwatchState.elapsedTimeBeforePause
        startTimeStamp =
            if (_isRunning.value) stopwatchState.startTimeStamp
            else System.currentTimeMillis()
        _elapsedTime.value = System.currentTimeMillis() - startTimeStamp + elapsedTimeBeforePause
        _laps.value = laps

        if (_isRunning.value) {
            startStopwatchLoop()
        }
    }

    private fun startStopwatchLoop() {
        job?.cancel()
        job = scope.launch {
            while (_isRunning.value) {
                val currentTime =
                    System.currentTimeMillis() - startTimeStamp + elapsedTimeBeforePause
                _elapsedTime.value = currentTime

                val currentSecond = currentTime / 1000
                if (isNotificationMode && currentSecond != previousSecond) {
                    previousSecond = currentSecond
                    val timeText = TimeF(currentTime).toSeconds()
                    updateNotification(timeText)
                }
                delay(10.milliseconds)
            }
        }
    }

    fun startResume() {
        if (_isRunning.value) return

        _isStarted.value = true
        _isRunning.value = true
        startTimeStamp = System.currentTimeMillis()

        startStopwatchLoop()

        if (isNotificationMode) {
            val timeText = TimeF(_elapsedTime.value).toSeconds()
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
    }

    fun pause() {
        if (!_isRunning.value) return

        _isRunning.value = false
        job?.cancel()
        elapsedTimeBeforePause = _elapsedTime.value

        if (isNotificationMode) {
            val timeText = TimeF(_elapsedTime.value).toStopwatchFullTime()
            updateNotification(timeText)
        }
    }

    fun reset() {
        if (!_isStarted.value) return

        _isStarted.value = false
        _isRunning.value = false
        job?.cancel()
        _elapsedTime.value = 0L
        elapsedTimeBeforePause = 0L
        _laps.value = emptyList()

        if (isNotificationMode) {
            scope.coroutineContext.cancelChildren()
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    fun addLap() {
        if (!_isStarted.value) return

        val currentLaps = _laps.value

        val elapsedTime = _elapsedTime.value
        val timeText = TimeF(elapsedTime).toStopwatchFullTime()
        val delta = elapsedTime - if (currentLaps.isEmpty()) 0 else currentLaps.first().elapsedTime
        val deltaText = "+ ${TimeF(delta).toStopwatchFullTime()}"
        val newLap = Lap(
            index = currentLaps.size + 1,
            elapsedTime = elapsedTime,
            deltaText = deltaText
        )
        _laps.value = listOf(newLap) + currentLaps

        if (isNotificationMode) {
            updateNotification(timeText)
        }
    }

    companion object {
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        private const val NOTIF_CHANNEL_ID = ServiceId.STOPWATCH_NOTIF_CHANNEL_ID
        private const val NOTIF_ID = ServiceId.STOPWATCH_NOTIF_ID
        private const val REQUEST_CODE = ServiceId.STOPWATCH_REQUEST_CODE
    }
}
