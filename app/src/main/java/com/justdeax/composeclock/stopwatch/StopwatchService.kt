package com.justdeax.composeclock.stopwatch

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
import com.justdeax.composeclock.data.DataStoreManager
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.util.Time
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class StopwatchService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): StopwatchService = this@StopwatchService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var job: Job? = null

    private val _isStarted = MutableStateFlow(false)
    val isStarted = _isStarted.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime = _elapsedTime.asStateFlow()

    private val _laps = MutableStateFlow<List<Lap>>(emptyList())
    val laps = _laps.asStateFlow()

    private var elapsedTimeBeforePause = 0L
    private var startTimeStamp = 0L
    private var previousSecond = 0L
    private lateinit var notificationManager: NotificationManager

    private lateinit var intentApp: PendingIntent
    private lateinit var intentStartResume: PendingIntent
    private lateinit var intentPause: PendingIntent
    private lateinit var intentStop: PendingIntent
    private lateinit var intentAddLap: PendingIntent
    private lateinit var dataStoreManager: DataStoreManager

    var isNotificationMode = true

    private val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    else
        PendingIntent.FLAG_UPDATE_CURRENT

    private fun createPendingIntentService(code: Int, action: StopwatchAction) =
        PendingIntent.getService(
            this,
            code,
            Intent(this, StopwatchService::class.java).also {
                it.action = action.name
            },
            flag
        )

    private fun setupNotification() {
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notificationChannel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Stopwatch Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(notificationChannel)

        intentApp = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).also {
                it.action = Page.Stopwatch.name
            },
            flag
        )
        intentStartResume = createPendingIntentService(2, StopwatchAction.START_RESUME)
        intentPause = createPendingIntentService(3, StopwatchAction.PAUSE)
        intentStop = createPendingIntentService(4, StopwatchAction.RESET)
        intentAddLap = createPendingIntentService(5, StopwatchAction.ADD_LAP)
    }

    private fun getNotification(time: String): Notification {
        val currentLaps = _laps.value
        val lapItem = if (currentLaps.isEmpty()) "" else {
            val lap = currentLaps.first()
            val elapsedTimeText = Time(lap.elapsedTime).toSecondsFullWithMilliseconds()
            val lapText = "Last lap"
            "$lapText: ${lap.index} $elapsedTimeText | ${lap.deltaString}"
        }

        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setAutoCancel(false)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(intentApp)
            .setOngoing(true)
            .setSilent(true)

        if (_isRunning.value) {
            builder.setContentTitle(time)
                .setContentText(lapItem)
                .addAction(R.drawable.round_pause_24, "Pause", intentPause)
                .addAction(
                    R.drawable.round_flag_24,
                    "Add lap",
                    intentAddLap
                )
        } else {
            builder.setContentTitle("$time Paused")
                .setContentText(lapItem)
                .addAction(
                    R.drawable.round_play_arrow_24,
                    "Resume",
                    intentStartResume
                )
                .addAction(R.drawable.round_stop_24, "Stop", intentStop)
        }
        return builder.build()
    }

    private fun updateNotification(timeText: String) {
        notificationManager.notify(
            NOTIFICATION_ID, getNotification(timeText)
        )
    }

    override fun onCreate() {
        super.onCreate()
        setupNotification()

        dataStoreManager = DataStoreManager(applicationContext)

        dataStoreManager.appSettings
            .onEach { settings ->
                isNotificationMode = settings.isNotificationMode
                if (!isNotificationMode) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                }
            }
            .launchIn(serviceScope)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { action ->
            when (action) {
                StopwatchAction.START_RESUME.name -> startResume()
                StopwatchAction.PAUSE.name -> pause()
                StopwatchAction.RESET.name -> reset()
                StopwatchAction.ADD_LAP.name -> addLap()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    fun startResume() {
        if (_isRunning.value) return

        _isStarted.value = true
        _isRunning.value = true

        startTimeStamp = System.currentTimeMillis()

        job?.cancel()
        job = serviceScope.launch {
            while (_isRunning.value) {
                val currentTime =
                    System.currentTimeMillis() - startTimeStamp + elapsedTimeBeforePause
                _elapsedTime.value = currentTime

                val currentSecond = currentTime / 1000
                if (isNotificationMode && currentSecond != previousSecond) {
                    previousSecond = currentSecond
                    val timeText = Time(currentTime).toSecondsFull()
                    updateNotification(timeText)
                }
                delay(10.milliseconds)
            }
        }

        if (isNotificationMode) {
            val timeText = Time(_elapsedTime.value).toSecondsFull()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    getNotification(timeText),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, getNotification(timeText))
            }
        }
    }

    fun pause() {
        if (!_isRunning.value) return

        _isRunning.value = false
        job?.cancel()
        elapsedTimeBeforePause = _elapsedTime.value

        if (isNotificationMode) {
            val timeText = Time(_elapsedTime.value).toSecondsFullWithMilliseconds()
            updateNotification(timeText)
        }
    }

    fun reset() {
        _isRunning.value = false
        _isStarted.value = false
        job?.cancel()
        _elapsedTime.value = 0L
        elapsedTimeBeforePause = 0L
        previousSecond = 0L
        _laps.value = emptyList()

        serviceScope.coroutineContext.cancelChildren()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun addLap() {
        serviceScope.launch {
            val currentTime = _elapsedTime.value
            val currentLaps = _laps.value
            val delta = if (currentLaps.isEmpty())
                currentTime
            else
                currentTime - currentLaps.first().elapsedTime
            val deltaString = "+ " + Time(delta).toSecondsFullWithMilliseconds()
            val newLap = Lap(currentLaps.size + 1, currentTime, deltaString)
            _laps.value = listOf(newLap) + currentLaps

            if (isNotificationMode) {
                val timeText = Time(currentTime).toSecondsFullWithMilliseconds()
                updateNotification(timeText)
            }
        }
    }

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "stopwatch_service_channel"
        private const val NOTIFICATION_ID = 42
    }
}