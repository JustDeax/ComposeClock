package com.justdeax.composeclock.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.util.Log
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedAlarmElapsedTime
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    private fun createPendingIntent(alarmId: String, alarmName: String? = null) =
        PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            Intent(context, AlarmReceiver::class.java).apply {
                action = AlarmAction.RINGING.name
                putExtra(AlarmAction.SET_ID.name, alarmId)
                alarmName?.let { putExtra(AlarmAction.SET_NAME.name, it) }
            },
            flags
        )

    fun schedule(alarm: Alarm): LocalDate? {
        if (!alarm.enable) {
            cancel(alarm)
            return null
        }

        val targetDateTime =
            calculateTargetDateTime(alarm.timeInMinutes, alarm.weekdays, alarm.selectedDay)
        val triggerTime = targetDateTime.timeInMillis
        val pendingIntent = createPendingIntent(alarm.id, alarm.name)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
        Log.d(
            "AlarmScheduler",
            "Scheduled alarm ${alarm.id} for ${
                Calendar.getInstance().apply { timeInMillis = triggerTime }.time
            }"
        )
        return targetDateTime.toLocalDate()
    }

    fun cancel(alarm: Alarm) {
        val pendingIntent = createPendingIntent(alarm.id)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun snooze(alarmId: String, alarmName: String, minutes: Int) {
        val triggerTime = System.currentTimeMillis() + minutes * 60 * 1000
        val pendingIntent = createPendingIntent(alarmId, alarmName)

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    companion object {
        val LocalDateTime.timeInMillis
            get() = atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        fun calculateElapsedTime(
            context: Context,
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?
        ): String {
            val targetDateTime = calculateTargetDateTime(timeInMinutes, weekdays, selectedDay)
            val now = LocalDateTime.now().timeInMillis
            val next = targetDateTime.timeInMillis

            return TimeF(next - now).toLocalizedAlarmElapsedTime(context)
        }

//        fun calculateNextDayRes(
//            context: Context,
//            timeInMinutes: Int,
//            weekdays: Set<Weekday>,
//            selectedDay: LocalDate?,
//        ): String {
//            val calendar = calculateTargetDateTime(timeInMinutes, weekdays, selectedDay)
//            val next = calendar.get(Calendar.DAY_OF_YEAR)
//            val now = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
//
//            return context.getString(
//                if (now < next) R.string.tomorrow
//                else R.string.today
//            )
//        }

        private fun calculateTargetDateTime(
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?
        ): LocalDateTime {
            val now = LocalDateTime.now()
            val targetTime = LocalTime.of(timeInMinutes / 60, timeInMinutes % 60)
            val targetDate = selectedDay ?: now.toLocalDate()
            var targetDateTime = LocalDateTime.of(targetDate, targetTime)

            when {
                selectedDay != null -> {
                    if (targetDateTime.isBefore(now) || targetDateTime == now) {
                        targetDateTime = targetDateTime.plusDays(1)
                    }
                }

                weekdays.isNotEmpty() -> {
                    if (targetDateTime.isBefore(now) || targetDateTime == now) {
                        targetDateTime = targetDateTime.plusDays(1)
                    }

                    var daysChecked = 0
                    while (!weekdays.contains(targetDateTime.dayOfWeek.toWeekday())) {
                        targetDateTime = targetDateTime.plusDays(1)
                        daysChecked++
                        if (daysChecked > 7) break
                    }
                }

                else -> {
                    if (targetDateTime.isBefore(now) || targetDateTime == now) {
                        targetDateTime = targetDateTime.plusDays(1)
                    }
                }
            }

            return targetDateTime
        }

        private fun DayOfWeek.toWeekday(): Weekday = when (this) {
            DayOfWeek.MONDAY -> Weekday.MONDAY
            DayOfWeek.TUESDAY -> Weekday.TUESDAY
            DayOfWeek.WEDNESDAY -> Weekday.WEDNESDAY
            DayOfWeek.THURSDAY -> Weekday.THURSDAY
            DayOfWeek.FRIDAY -> Weekday.FRIDAY
            DayOfWeek.SATURDAY -> Weekday.SATURDAY
            DayOfWeek.SUNDAY -> Weekday.SUNDAY
        }
    }
}
