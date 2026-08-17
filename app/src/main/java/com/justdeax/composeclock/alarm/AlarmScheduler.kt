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

    fun getLocalizedElapsedTime(
        scheduledDay: LocalDate,
        timeInMinutes: Int
    ): String? {
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(timeInMinutes / 60, timeInMinutes % 60)
        val targetDateTime = LocalDateTime.of(scheduledDay, targetTime)
        val elapsedTime = targetDateTime.timeInMillis - now.timeInMillis

        val elapsedTimeHours = (elapsedTime / (1000 * 60 * 60)).toInt()
        return if (elapsedTime <= 0 || elapsedTimeHours > 48) null
        else TimeF(elapsedTime).toLocalizedAlarmElapsedTime(context)
    }

    companion object {
        val LocalDateTime.timeInMillis
            get() = atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        private fun calculateTargetDateTime(
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?
        ): LocalDateTime {
            val now = LocalDateTime.now()
            val targetTime = LocalTime.of(timeInMinutes / 60, timeInMinutes % 60)

            if (selectedDay != null) {
                return LocalDateTime.of(selectedDay, targetTime)
            }

            var targetDateTime = LocalDateTime.of(now.toLocalDate(), targetTime)

            if (!targetDateTime.isAfter(now)) {
                targetDateTime = targetDateTime.plusDays(1)
            }

            if (weekdays.isNotEmpty()) {
                var daysChecked = 0
                while (!weekdays.contains(targetDateTime.dayOfWeek.toWeekday()) && daysChecked < 7) {
                    targetDateTime = targetDateTime.plusDays(1)
                    daysChecked++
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
