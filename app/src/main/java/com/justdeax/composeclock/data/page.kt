package com.justdeax.composeclock.data

data class PageData(
    val page: Page,
    val title: String,
    val idResource: Int
)

enum class Page {
    Alarm, Timer, Stopwatch, WorldClock
}