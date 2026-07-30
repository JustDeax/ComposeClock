package com.justdeax.composeclock.alarm

import android.content.Context
import android.database.ContentObserver
import android.icu.util.Calendar
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.annotation.StringRes
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.SoundUtil
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class Weekday {
    @SerialName("MONDAY")
    MONDAY,

    @SerialName("TUESDAY")
    TUESDAY,

    @SerialName("WEDNESDAY")
    WEDNESDAY,

    @SerialName("THURSDAY")
    THURSDAY,

    @SerialName("FRIDAY")
    FRIDAY,

    @SerialName("SATURDAY")
    SATURDAY,

    @SerialName("SUNDAY")
    SUNDAY
}

@Serializable
data class Alarm(
    @SerialName("enabled")
    val enabled: Boolean,
    @SerialName("name")
    val name: String,
    @SerialName("timeInMinutes")
    val timeInMinutes: Int,
    @SerialName("weekdays")
    val weekdays: Set<Weekday>,
    @SerialName("id")
    val id: String = UUID.randomUUID().toString()
)

fun Alarm.toLocalizedAlarmWords(context: Context): String {
    val days = this.weekdays
    if (days.isEmpty()) return "${context.getString(R.string.not_scheduled)}  ${this.name}"

    val sortedDays = days.sorted()
    val isContinuousSequence = sortedDays.size >= 3 && sortedDays.zipWithNext().all { (a, b) ->
        b.ordinal == a.ordinal + 1
    }
    val words = if (isContinuousSequence) {
        val start = context.getString(sortedDays.first().toStringRes())
        val end = context.getString(sortedDays.last().toStringRes())
        "$start-$end"
    } else {
        sortedDays.joinToString(" ") { context.getString(it.toStringRes()) }
    }
    return "$words  ${this.name}"
}

@StringRes
fun Weekday.toStringRes(): Int = when (this) {
    Weekday.MONDAY -> R.string.mon
    Weekday.TUESDAY -> R.string.tue
    Weekday.WEDNESDAY -> R.string.wed
    Weekday.THURSDAY -> R.string.thu
    Weekday.FRIDAY -> R.string.fri
    Weekday.SATURDAY -> R.string.sat
    Weekday.SUNDAY -> R.string.sun
}

@StringRes
fun Weekday.toShortStringRes(): Int = when (this) {
    Weekday.MONDAY -> R.string.d1
    Weekday.TUESDAY -> R.string.d2
    Weekday.WEDNESDAY -> R.string.d3
    Weekday.THURSDAY -> R.string.d4
    Weekday.FRIDAY -> R.string.d5
    Weekday.SATURDAY -> R.string.d6
    Weekday.SUNDAY -> R.string.d7
}

@StringRes
fun getGreetingResource(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> R.string.good_morning
        in 12..16 -> R.string.good_afternoon
        in 17..22 -> R.string.good_evening
        else -> R.string.good_night
    }
}

fun Context.observeAlarmVolumeIsLow(): Flow<Boolean> = callbackFlow {
    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            trySend(SoundUtil.checkAlarmVolumeIsLow(this@observeAlarmVolumeIsLow))
        }
    }
    contentResolver.registerContentObserver(
        Settings.System.CONTENT_URI,
        true,
        observer
    )
    trySend(SoundUtil.checkAlarmVolumeIsLow(this@observeAlarmVolumeIsLow))
    awaitClose {
        contentResolver.unregisterContentObserver(observer)
    }
}