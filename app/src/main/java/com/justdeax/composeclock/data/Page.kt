package com.justdeax.composeclock.data

data class PageData(
    val page: Page,
    val title: String,
    val idResource: Int
)

enum class Page {
    Alarm, Timer, Stopwatch, WorldClock
}

data class SettingsPageData(
    val page: SettingsPage,
    val title: String,
    val idResource: Int
)

enum class SettingsPage {
    General, Alarm, Timer, Stopwatch, WorldClock
}