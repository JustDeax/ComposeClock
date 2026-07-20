package com.justdeax.composeclock.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.justdeax.composeclock.data.SettingsViewModel

class SettingsActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsViewModel.setupInitialPage(null)
        enableEdgeToEdge()
        setContent {
            if (settingsViewModel.isReady.value) {
                SettingsScreen(
                    activity = this,
                    settings = settingsViewModel
                )
            }
        }
    }
}