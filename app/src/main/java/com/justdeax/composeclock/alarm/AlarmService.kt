package com.justdeax.composeclock.alarm

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.justdeax.composeclock.App
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.AlarmRingingActivity
import com.justdeax.composeclock.util.ServiceId
import com.justdeax.composeclock.util.SoundPlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AlarmService : Service() {
    private lateinit var soundPlayManager: SoundPlayManager

    private val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var ringingJob: Job? = null

    private val dataStoreManager by lazy { (application as App).dataStoreManager }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        soundPlayManager = SoundPlayManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getStringExtra(ALARM_ID) ?: return START_NOT_STICKY

        startRinging()
        showNotification(alarmId)

        return START_STICKY
    }

    private fun startRinging() {
        stopRinging()

        ringingJob = scope.launch {
            dataStoreManager.apply {
                val data = preferences.first()
                val soundUri = data[arPreviousSoundUri.key]
                    ?: arPreviousSoundUri.default
                val gradually = data[arGraduallyIncreaseVolume.key]
                    ?: arGraduallyIncreaseVolume.default
                val vibrate = data[arPreviousVibrate.key]
                    ?: arPreviousVibrate.default

                if (!isActive) return@launch

                soundPlayManager.start(
                    soundUri,
                    gradually,
                    vibrate,
                    R.raw.first_daylight
                )
            }
        }
    }

    private fun stopRinging() {
        ringingJob?.cancel()
        ringingJob = null
        soundPlayManager.stop()
    }

    private fun showNotification(alarmId: String) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            getString(R.string.ar_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(channel)

        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(ALARM_ID, alarmId)
            flags
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            REQUEST_CODE,
            fullScreenIntent,
            flags
        )

        @SuppressLint("FullScreenIntentPolicy")
        val notification = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.ar_notification))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setOngoing(true)
            .build()

        startForeground(NOTIF_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRinging()
        scope.cancel()
    }

    companion object {
        private const val NOTIF_CHANNEL_ID = ServiceId.ALARM_NOTIF_CHANNEL_ID
        private const val NOTIF_ID = ServiceId.ALARM_NOTIF_ID
        private const val REQUEST_CODE = ServiceId.ALARM_REQUEST_CODE
    }
}
