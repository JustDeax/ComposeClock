package com.justdeax.composeclock.util

import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import androidx.core.net.toUri
import com.justdeax.composeclock.R

object SoundUtil {
    const val SILENT = "Silent"
    const val TIMER_EXPIRED = "Timer expired"
    const val TIMER_SYSTEM_DEFAULT = "System default"

    val TIMER_PRESETS = setOf(SILENT, TIMER_EXPIRED, TIMER_SYSTEM_DEFAULT)

    fun isTimerPreset(uri: String?): Boolean {
        return uri in TIMER_PRESETS
    }

    fun getSoundName(context: Context, uriString: String): String {
        return when (uriString) {
            SILENT -> context.getString(R.string.silent)
            TIMER_EXPIRED -> context.getString(R.string.timer_expired)
            TIMER_SYSTEM_DEFAULT -> context.getString(R.string.system_default)
            else -> try {
                val ringtone = RingtoneManager.getRingtone(context, uriString.toUri())
                ringtone?.getTitle(context) ?: context.getString(R.string.unknown)
            } catch (_: Exception) {
                context.getString(R.string.unknown)
            }
        }
    }

    fun checkAlarmVolumeIsLow(context: Context): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return false
        val current = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        val currentRatio = current.toFloat() / max.toFloat()

        return currentRatio < 0.25f
    }
}