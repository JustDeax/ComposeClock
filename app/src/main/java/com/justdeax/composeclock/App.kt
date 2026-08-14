package com.justdeax.composeclock

import android.app.Application
import com.justdeax.composeclock.data.DataStoreManager

class App : Application() {
    val dataStoreManager by lazy { DataStoreManager(this) }
}
