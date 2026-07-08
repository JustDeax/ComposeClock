package com.justdeax.composeclock

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.SettingsRowExtended
import com.justdeax.composeclock.ui.dialog.RadioDialog
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.StringGenerator
import com.justdeax.composeclock.util.requestNotificationPermission

class SettingsActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            SettingsScreen(
                settingsViewModel,
            )
        }
    }

    @Composable
    fun SettingsScreen(settings: SettingsViewModel) {
        var showTopAppBarMenu by remember { mutableStateOf(false) }
        var showAppThemeModeDialog by remember { mutableStateOf(false) }
        var showAppStartPage by remember { mutableStateOf(false) }
        var showSwTimeClickActionDialog by remember { mutableStateOf(false) }

        val appThemeMode by settings.appThemeMode.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )
        val appStartPage by settings.appStartPage.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )
        val swVibrationMode by settings.swVibrationMode.flow.collectAsStateWithLifecycle(
            initialValue = false
        )
        val appScreenAlwaysOn by settings.appScreenAlwaysOn.flow.collectAsStateWithLifecycle(
            initialValue = false
        )

        val swNotificationMode by settings.swNotificationMode.flow.collectAsStateWithLifecycle(
            initialValue = false
        )
        val swTimeClickAction by settings.swTimeClickAction.flow.collectAsStateWithLifecycle(
            initialValue = 0
        )

        val configuration = LocalConfiguration.current
        val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

        AppTheme(appThemeMode) {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            AnimatedTitle("Settings")
                        },
                        actions = {
                            ExpandDropdownMenu {
                                showTopAppBarMenu = true
                            }

                            FloatingDropdownMenu(
                                expanded = showTopAppBarMenu,
                                shrink = { showTopAppBarMenu = false }
                            ) {
                                FloatingDropdownMenuItem(
                                    text = { Text("Reset") },
                                    idResource = R.drawable.round_refresh_24
                                ) {
                                    showTopAppBarMenu = false
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { finish() }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.round_arrow_back_24),
                                    contentDescription = null
                                )
                            }
                        }
                    )
                },
            ) { innerPadding ->
                FloatingPage(innerPadding) {
                    Column(Modifier.fillMaxSize()) {
                        Text(
                            text = "General",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )

                        SettingsRowExtended {
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.titleLarge
                            )

                            ElevatedButton(onClick = {
                                showAppThemeModeDialog = true
                            }) {
                                Text(
                                    text = StringGenerator.appThemeModeStringArray[appThemeMode],
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        FloatingSpacer()

                        SettingsRowExtended {
                            Text(
                                text = "Start page",
                                style = MaterialTheme.typography.titleLarge
                            )

                            ElevatedButton(onClick = {
                                showAppStartPage = true
                            }) {
                                Text(
                                    text = Page.entries[appStartPage].name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        FloatingSpacer()

                        SettingsRowExtended {
                            Text(
                                text = "Screen Always On",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Switch(
                                checked = appScreenAlwaysOn,
                                onCheckedChange = { enable ->
                                    settings.set(settings.appScreenAlwaysOn, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        Text(
                            text = "Stopwatch",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )

                        SettingsRowExtended {
                            Text(
                                text = "Notification",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Switch(
                                checked = swNotificationMode,
                                onCheckedChange = { enable ->
                                    settings.set(settings.swNotificationMode, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        SettingsRowExtended {
                            Text(
                                text = "Vibration",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Switch(
                                checked = swVibrationMode,
                                onCheckedChange = { enable ->
                                    settings.set(settings.swVibrationMode, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        SettingsRowExtended {
                            Text(
                                text = "Time Click Action",
                                style = MaterialTheme.typography.titleLarge
                            )
                            ElevatedButton(onClick = {
                                showSwTimeClickActionDialog = true
                            }) {
                                if (swTimeClickAction != 0) {
                                    Icon(
                                        painter = painterResource(R.drawable.round_play_arrow_24),
                                        contentDescription = null
                                    )
                                }
                                Icon(
                                    painter = painterResource(
                                        StringGenerator.swTimeClickActionId(swTimeClickAction)
                                    ),
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }

                if (showAppThemeModeDialog) {
                    RadioDialog(
                        title = "Theme",
                        desc = "",
                        isPortrait = isPortrait,
                        defaultIndex = appThemeMode,
                        options = StringGenerator.appThemeModeStringArray,
                        onDismiss = { showAppThemeModeDialog = false },
                        confirmText = "Apply",
                        onConfirm = { i ->
                            settings.set(settings.appThemeMode, i)
                            showAppThemeModeDialog = false
                        }
                    )
                }

                if (showAppStartPage) {
                    RadioDialog(
                        title = "Choose app start page",
                        desc = "",
                        isPortrait = isPortrait,
                        defaultIndex = appStartPage,
                        options = StringGenerator.appStartPageStringArray,
                        onDismiss = { showAppStartPage = false },
                        confirmText = "Apply",
                        onConfirm = { i ->
                            settings.set(settings.appStartPage, i)
                            showAppStartPage = false
                        }
                    )
                }

                if (showSwTimeClickActionDialog) {
                    RadioDialog(
                        title = "Change Time Click Action",
                        desc = "You can choose whats action will be use if you click on time",
                        isPortrait = isPortrait,
                        defaultIndex = swTimeClickAction,
                        options = StringGenerator.swTimeClickActionStringArray,
                        onDismiss = { showSwTimeClickActionDialog = false },
                        confirmText = "Apply",
                        onConfirm = { i ->
                            settings.set(settings.swTimeClickAction, i)
                            showSwTimeClickActionDialog = false
                        }
                    )
                }
            }
        }
    }
}