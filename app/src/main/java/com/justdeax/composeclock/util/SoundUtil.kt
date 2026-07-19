package com.justdeax.composeclock.util

import android.content.Context
import android.media.RingtoneManager
import androidx.core.net.toUri

object SoundUtil {
    fun getSoundName(context: Context, uriString: String): String {
        return when (uriString) {
            NONE -> "None"
            DEFAULT -> "Default"
            else -> try {
                val uri = uriString.toUri()
                val ringtone = RingtoneManager.getRingtone(context, uri)
                ringtone?.getTitle(context) ?: UNKNOWN
            } catch (_: Exception) {
                UNKNOWN
            }
        }
    }

    const val NONE = ""
    const val DEFAULT = "\uD808\uDC31\uD80C\uD80C\uD835\uDD6D"
    const val UNKNOWN = "Unknown"
}
