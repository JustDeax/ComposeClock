package com.justdeax.composeclock.util

import android.content.Context
import android.media.RingtoneManager
import androidx.core.content.ContextCompat.getString
import androidx.core.net.toUri
import com.justdeax.composeclock.R

object SoundUtil {
    fun getSoundName(context: Context, uriString: String): String {
        return when (uriString) {
            NONE -> getString(context, R.string.none)
            DEFAULT -> getString(context, R.string.default_1)
            else -> try {
                val ringtone = RingtoneManager.getRingtone(context, uriString.toUri())
                ringtone?.getTitle(context) ?: UNKNOWN
            } catch (_: Exception) {
                UNKNOWN
            }
        }
    }

    const val NONE = ""
    const val DEFAULT = "Default"
    const val UNKNOWN = "Unknown"
}
