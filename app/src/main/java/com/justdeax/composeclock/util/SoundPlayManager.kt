package com.justdeax.composeclock.util

import android.animation.ValueAnimator
import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RawRes
import androidx.core.net.toUri

class SoundPlayManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var volumeAnimator: ValueAnimator? = null
    private var vibrator: Vibrator? = null

    fun start(
        stringSoundUri: String,
        gradually: Boolean,
        vibrate: Boolean,
        @RawRes standardSoundRawRes: Int
    ) {
        if (vibrate) {
            startVibration()
        }

        if (stringSoundUri == SoundUtil.SILENT) return

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val standardSoundUri = Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath(standardSoundRawRes.toString())
            .build()
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: standardSoundUri
        val uri = when (stringSoundUri) {
            SoundUtil.ALARM_IS_RINGING, SoundUtil.TIMER_EXPIRED -> standardSoundUri
            SoundUtil.ALARM_SYSTEM_DEFAULT, SoundUtil.TIMER_SYSTEM_DEFAULT -> defaultSoundUri
            else -> stringSoundUri.toUri()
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
                setDataSource(context, uri)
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
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager)
                .defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 500, 250, 500)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, Int.MAX_VALUE))
    }

    fun stop() {
        volumeAnimator?.cancel()
        volumeAnimator = null
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
            } catch (_: Exception) {
            } finally {
                player.release()
            }
        }
        mediaPlayer = null
        vibrator?.cancel()
        vibrator = null
    }
}
