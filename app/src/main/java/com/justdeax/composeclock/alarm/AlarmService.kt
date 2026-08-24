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
import com.justdeax.composeclock.activity.RingingActivity
import com.justdeax.composeclock.data.DataStoreManager
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.flowOnIO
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

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var ringingJob: Job? = null

    private val dataStoreManager by lazy { (application as App).dataStoreManager }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        soundPlayManager = SoundPlayManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY
        val alarmId = intent.getStringExtra(AlarmAction.SET_ID.name) ?: ""
        val alarmName = intent.getStringExtra(AlarmAction.SET_NAME.name) ?: ""
        val snoozeLength = intent.getIntExtra(
            AlarmAction.SET_SNOOZE_LENGTH.name,
            DataStoreManager(this).arSnoozeLength.default
        )

        when (action) {
            AlarmAction.RINGING.name -> ringing(alarmId, alarmName, snoozeLength)
            AlarmAction.SNOOZE.name -> return snooze(alarmId, alarmName, snoozeLength)
            AlarmAction.DISMISS.name -> return dismiss()
        }

        return START_REDELIVER_INTENT
    }

    private fun createPendingIntentActivity(alarmId: String, alarmName: String, snoozeLength: Int) =
        PendingIntent.getActivity(
            this,
            REQUEST_CODE,
            Intent(this, RingingActivity::class.java).also {
                it.action = Page.Alarm.name
                it.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                it.putExtra(AlarmAction.SET_ID.name, alarmId)
                it.putExtra(AlarmAction.SET_NAME.name, alarmName)
                it.putExtra(AlarmAction.SET_SNOOZE_LENGTH.name, snoozeLength)
            },
            FLAGS
        )

    private fun createPendingIntentService(code: Int, action: AlarmAction, alarmId: String) =
        PendingIntent.getService(
            this,
            code,
            Intent(this, AlarmService::class.java).also {
                it.action = action.name
                it.putExtra(AlarmAction.SET_ID.name, alarmId)
            },
            FLAGS
        )

    private fun showNotification(alarmId: String, alarmName: String, snoozeLength: Int) {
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

        val appIntent = createPendingIntentActivity(alarmId, alarmName, snoozeLength)
        val snoozeIntent =
            createPendingIntentService(REQUEST_CODE + 1, AlarmAction.SNOOZE, alarmId)
        val dismissIntent =
            createPendingIntentService(REQUEST_CODE + 2, AlarmAction.DISMISS, alarmId)

        @SuppressLint("FullScreenIntentPolicy")
        val builder = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.alarm_24dp_e3e3e3_fill1_wght500_grad0_opsz24)
            .setContentTitle(getString(R.string.ar_notification))
            .setContentText(alarmName)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(appIntent, true)
            .setContentIntent(appIntent)
            .setColorized(true)
            .setAutoCancel(false)
            .setOngoing(true)
            .addAction(
                R.drawable.round_snooze_24,
                getString(R.string.snooze_value, snoozeLength),
                snoozeIntent
            )
            .addAction(R.drawable.round_stop_24, getString(R.string.dismiss), dismissIntent)
        val notification = builder.build()
        startForeground(NOTIF_ID, notification)
    }

    private fun startRinging(alarmId: String) {
        stopRinging()

        ringingJob = scope.launch {
            dataStoreManager.apply {
                val alarms = arAlarmsJson.flowOnIO<List<Alarm>>(default = emptyList()).first()
                val alarm = alarms.find { it.id == alarmId } ?: return@launch

                val soundUri = alarm.soundUri
                val gradually = arGraduallyIncreaseVolume.flow.first()
                val vibrate = alarm.vibrate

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

    private fun ringing(alarmId: String, alarmName: String, snoozeLength: Int) {
        startRinging(alarmId)
        showNotification(alarmId, alarmName, snoozeLength)
    }

    private fun snooze(alarmId: String, alarmName: String, snoozeLength: Int): Int {
        stopRinging()
        val alarmScheduler = AlarmScheduler(this)
        alarmScheduler.snooze(alarmId, alarmName, snoozeLength)
        stopSelf()
        return START_NOT_STICKY
    }

    private fun dismiss(): Int {
        stopRinging()
        stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRinging()
        scope.cancel()
    }

    companion object {
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        private const val NOTIF_CHANNEL_ID = ServiceId.ALARM_NOTIF_CHANNEL_ID
        private const val NOTIF_ID = ServiceId.ALARM_NOTIF_ID
        private const val REQUEST_CODE = ServiceId.ALARM_REQUEST_CODE
    }
}
