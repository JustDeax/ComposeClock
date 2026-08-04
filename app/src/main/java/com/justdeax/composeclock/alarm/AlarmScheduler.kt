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

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    fun schedule(alarm: Alarm) {
        if (!alarm.enable) {
            cancel(alarm)
            return
        }

        val triggerTime = calculateNextTriggerTime(alarm.timeInMinutes, alarm.weekdays)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmAction.RINGING.name
            putExtra(AlarmAction.SET_ID.name, alarm.id)
            putExtra(AlarmAction.SET_NAME.name, alarm.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            flags
        )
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
    }

    fun cancel(alarm: Alarm) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            flags
        )
        alarmManager.cancel(pendingIntent)
    }

    fun snooze(alarmId: String, minutes: Int) {
        val triggerTime = System.currentTimeMillis() + minutes * 60 * 1000
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmAction.RINGING.name
            putExtra(AlarmAction.SET_ID.name, alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            flags
        )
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
            weekdays: Set<Weekday>
        ): String {
            val calendar = calculateCalendar(timeInMinutes, weekdays)
            val now = Calendar.getInstance().timeInMillis
            val next = calendar.timeInMillis
            return TimeF(next - now).toLocalizedAlarmElapsedTime(context)
        }

        fun calculateNextDayRes(timeInMinutes: Int, weekdays: Set<Weekday>): Int {
            val calendar = calculateCalendar(timeInMinutes, weekdays)
            val next = calendar.get(Calendar.DAY_OF_YEAR)
            val now = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

            return if (now < next) R.string.tomorrow else R.string.today
        }

        fun calculateNextTriggerTime(timeInMinutes: Int, weekdays: Set<Weekday>): Long {
            val calendar = calculateCalendar(timeInMinutes, weekdays)
            return calendar.timeInMillis
        }

        private fun calculateCalendar(timeInMinutes: Int, weekdays: Set<Weekday>): Calendar {
            val calendar = Calendar.getInstance()
            val now = calendar.timeInMillis

            val hour = timeInMinutes / 60
            val minute = timeInMinutes % 60

            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            if (weekdays.isEmpty()) {
                if (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            } else {
                var daysAdded = 0
                while (!weekdays.contains(getWeekdayFromCalendar(calendar)) || calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                    daysAdded++
                    if (daysAdded > Weekday.entries.size) break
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
