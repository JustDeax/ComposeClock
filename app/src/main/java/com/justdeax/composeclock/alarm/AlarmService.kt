package com.justdeax.composeclock.alarm

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentResolver
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.justdeax.composeclock.App
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.AlarmRingingActivity
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AlarmService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var volumeAnimator: ValueAnimator? = null
    private var vibrator: Vibrator? = null
    private var ringingJob: Job? = null

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val dataStoreManager by lazy { (application as App).dataStoreManager }

    override fun onBind(intent: Intent?): IBinder? = null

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
            .appendPath(R.raw.first_daylight.toString())
            .build()
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: standardSoundUri
        val uri = when (soundUri) {
            SoundUtil.ALARM_RINGING -> standardSoundUri
            SoundUtil.ALARM_SYSTEM_DEFAULT -> defaultSoundUri
            else -> soundUri.toUri()
        }

        if (!playUri(uri, attributes, gradually)) {
            playUri(standardSoundUri, attributes, gradually)
        }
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
                setDataSource(this@AlarmService, uri)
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
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 500, 250, 500)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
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

    private fun showNotification(alarmId: String) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.ar_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(channel)

        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(ALARM_ID, alarmId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_REQUEST_CODE,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        @SuppressLint("FullScreenIntentPolicy")
        val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Alarm")
            .setContentText("Wake up!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRinging()
        scope.cancel()
    }

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "alarm_service_channel"
        private const val NOTIFICATION_ID = 4267
        private const val NOTIFICATION_REQUEST_CODE = 879
    }
}
