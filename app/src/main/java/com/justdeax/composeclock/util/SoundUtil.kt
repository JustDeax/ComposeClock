package com.justdeax.composeclock.util

import android.content.Context
import android.media.RingtoneManager
import androidx.core.net.toUri
import com.justdeax.composeclock.R

object SoundUtil {
    const val NONE = ""
    const val STANDARD = "Standard"
    const val SYSTEM_DEFAULT = "System default"

    val PRESETS = setOf(NONE, STANDARD, SYSTEM_DEFAULT)

    fun isPreset(uri: String?): Boolean {
        return uri in PRESETS
    }

    fun getSoundName(context: Context, uriString: String): String {
        return when (uriString) {
            NONE -> context.getString(R.string.none)
            STANDARD -> context.getString(R.string.standard)
            SYSTEM_DEFAULT -> context.getString(R.string.system_default)
            else -> try {
                val ringtone = RingtoneManager.getRingtone(context, uriString.toUri())
                ringtone?.getTitle(context) ?: context.getString(R.string.unknown)
            } catch (_: Exception) {
                context.getString(R.string.unknown)
            }
        }
    }
}