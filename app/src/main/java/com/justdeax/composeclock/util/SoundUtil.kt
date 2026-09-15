package com.justdeax.composeclock.util

import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import androidx.core.net.toUri
import com.justdeax.composeclock.R

enum class AlarmVolume {
    NORMAL, LOW, MUTED
}

object SoundUtil {
    const val SILENT = "Silent"
    const val ALARM_IS_RINGING = "Alarm is ringing"
    const val ALARM_SYSTEM_DEFAULT = "Alarm system default"
    const val TIMER_EXPIRED = "Timer expired"
    const val TIMER_SYSTEM_DEFAULT = "Timer system default"

    val ALARM_PRESETS = setOf(SILENT, ALARM_IS_RINGING, ALARM_SYSTEM_DEFAULT)
    val TIMER_PRESETS = setOf(SILENT, TIMER_EXPIRED, TIMER_SYSTEM_DEFAULT)

    fun isPreset(uri: String?): Boolean {
        return uri in ALARM_PRESETS || uri in TIMER_PRESETS
    }

    fun getSoundName(context: Context, uriString: String): String {
        return when (uriString) {
            SILENT -> context.getString(R.string.silent)
            TIMER_EXPIRED -> context.getString(R.string.timer_expired)
            ALARM_IS_RINGING -> context.getString(R.string.alarm_ringing)
            ALARM_SYSTEM_DEFAULT, TIMER_SYSTEM_DEFAULT -> context.getString(R.string.system_default)
            else -> try {
                val ringtone = RingtoneManager.getRingtone(context, uriString.toUri())
                ringtone?.getTitle(context) ?: context.getString(R.string.unknown)
            } catch (_: Exception) {
                context.getString(R.string.unknown)
            }
        }
    }

    fun getAlarmVolume(context: Context): AlarmVolume {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return AlarmVolume.NORMAL
        val current = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        val currentRatio = current.toFloat() / max.toFloat()

        return when {
            currentRatio < 0.1f -> AlarmVolume.MUTED
            currentRatio < 0.3f -> AlarmVolume.LOW
            else -> AlarmVolume.NORMAL
        }
    }
}
