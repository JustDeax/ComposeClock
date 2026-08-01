package com.justdeax.composeclock.util

object ServiceId {
    //    NOTE: The difference between the numbers must be at least 10 units

    const val ALARM_NOTIF_CHANNEL_ID = "alarm_service_channel"
    const val ALARM_NOTIF_ID = 1448 //OLD: 4267
    const val ALARM_REQUEST_CODE = 14480 //OLD: 879

    const val TIMER_NOTIF_CHANNEL_ID = "timer_service_channel"
    const val TIMER_FINISH_CHANNEL_ID = "timer_finish_channel"
    const val TIMER_NOTIF_ID = 67 //OLD: 67
    const val TIMER_REQUEST_CODE = 670 //OLD: 764

    const val STOPWATCH_NOTIF_CHANNEL_ID = "stopwatch_service_channel"
    const val STOPWATCH_NOTIF_ID = 42 //OLD: 42
    const val STOPWATCH_REQUEST_CODE = 420 //OLD: 312
}