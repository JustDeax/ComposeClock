package com.justdeax.composeclock.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.util.Log
import com.justdeax.composeclock.R
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedAlarmElapsedTime
import java.time.LocalDate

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

    fun schedule(alarm: Alarm): Calendar? {
        if (!alarm.enable) {
            cancel(alarm)
            return null
        }

        val calendar = calculateCalendar(alarm.timeInMinutes, alarm.weekdays, alarm.selectedDay)
        val triggerTime = calendar.timeInMillis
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
        return calendar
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
        fun calculateElapsedTime(
            context: Context,
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?
        ): String {
            val calendar = calculateCalendar(timeInMinutes, weekdays, selectedDay)
            val now = Calendar.getInstance().timeInMillis
            val next = calendar.timeInMillis

            return TimeF(next - now).toLocalizedAlarmElapsedTime(context)
        }

        fun calculateNextDayRes(
            context: Context,
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?,
        ): String {
            val calendar = calculateCalendar(timeInMinutes, weekdays, selectedDay)
            val next = calendar.get(Calendar.DAY_OF_YEAR)
            val now = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

            return context.getString(
                if (now < next) R.string.tomorrow
                else R.string.today
            )
        }

        private fun calculateCalendar(
            timeInMinutes: Int,
            weekdays: Set<Weekday>,
            selectedDay: LocalDate?
        ): Calendar {
            val calendar = Calendar.getInstance()
            val nowInMillis = System.currentTimeMillis()

            val hour = timeInMinutes / 60
            val minute = timeInMinutes % 60

            when {
                selectedDay != null -> {
                    calendar.set(
                        selectedDay.year,
                        selectedDay.monthValue - 1,
                        selectedDay.dayOfMonth
                    )
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    if (calendar.timeInMillis <= nowInMillis) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }

                weekdays.isNotEmpty() -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    if (calendar.timeInMillis <= nowInMillis) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }

                    var daysChecked = 0
                    while (!weekdays.contains(getWeekdayFromCalendar(calendar))) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                        daysChecked++
                        if (daysChecked > 7) break
                    }
                }

                else -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    if (calendar.timeInMillis <= nowInMillis) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
            }
            return calendar
        }

        private fun getWeekdayFromCalendar(calendar: Calendar): Weekday {
            return when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> Weekday.MONDAY
                Calendar.TUESDAY -> Weekday.TUESDAY
                Calendar.WEDNESDAY -> Weekday.WEDNESDAY
                Calendar.THURSDAY -> Weekday.THURSDAY
                Calendar.FRIDAY -> Weekday.FRIDAY
                Calendar.SATURDAY -> Weekday.SATURDAY
                Calendar.SUNDAY -> Weekday.SUNDAY
                else -> Weekday.MONDAY
            }
        }
    }
}
