package com.justdeax.composeclock

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.ActivitySettingsRow
import com.justdeax.composeclock.ui.AnimatedTitle
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.SettingsTitle
import com.justdeax.composeclock.ui.dialog.FloatingDialog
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
            SettingsScreen(settingsViewModel)
        }
    }

    @Composable
    fun SettingsScreen(settings: SettingsViewModel) {
        var showTopAppBarMenu by remember { mutableStateOf(false) }
        var showClearSettingsDialog by remember { mutableStateOf(false) }
        var showAppThemeModeDialog by remember { mutableStateOf(false) }
        var showAppStartPage by remember { mutableStateOf(false) }
        var showSwTimeClickActionDialog by remember { mutableStateOf(false) }

        val scrollState = rememberScrollState()

        val appThemeMode by settings.appThemeMode.flow.collectAsStateWithLifecycle(0)
        val appStartPage by settings.appStartPage.flow.collectAsStateWithLifecycle(0)
        val appScreenAlwaysOn by settings.appScreenAlwaysOn.flow.collectAsStateWithLifecycle(false)

        val tmSound by settings.tmSound.flow.collectAsStateWithLifecycle(false)
        val tmGraduallyIncreaseVolume by settings.tmGraduallyIncreaseVolume.flow.collectAsStateWithLifecycle(
            false
        )
        val tmVibrate by settings.tmVibrate.flow.collectAsStateWithLifecycle(false)
        val swNotificationMode by settings.swNotificationMode.flow.collectAsStateWithLifecycle(false)
        val swTimeClickAction by settings.swTimeClickAction.flow.collectAsStateWithLifecycle(0)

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
                                    text = "Reset",
                                    idResource = R.drawable.round_refresh_24
                                ) {
                                    showClearSettingsDialog = true
                                    showTopAppBarMenu = false
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { finish() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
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
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                    ) {
                        AboutApplication()

                        FloatingSpacer()

                        SettingsTitle("General")

                        ActivitySettingsRow("Theme") {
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

                        ActivitySettingsRow("Start page") {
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

                        ActivitySettingsRow("Screen Always On") {
                            Switch(
                                checked = appScreenAlwaysOn,
                                onCheckedChange = { enable ->
                                    settings.set(settings.appScreenAlwaysOn, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        SettingsTitle("Timer")

                        ActivitySettingsRow("Sound") {
                            Switch(
                                checked = tmSound,
                                onCheckedChange = { enable ->
                                    settings.set(settings.tmSound, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        ActivitySettingsRow("Gradually increase volume") {
                            Switch(
                                checked = tmGraduallyIncreaseVolume,
                                onCheckedChange = { enable ->
                                    settings.set(settings.tmGraduallyIncreaseVolume, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        ActivitySettingsRow("Vibrate") {
                            Switch(
                                checked = tmVibrate,
                                onCheckedChange = { enable ->
                                    settings.set(settings.tmVibrate, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        SettingsTitle("Stopwatch")

                        ActivitySettingsRow("Notification") {
                            Switch(
                                checked = swNotificationMode,
                                onCheckedChange = { enable ->
                                    settings.set(settings.swNotificationMode, enable)
                                }
                            )
                        }

                        FloatingSpacer()

                        ActivitySettingsRow("Time Click Action") {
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

                        FloatingSpacer()

                        Spacer(Modifier.height(48.dp))
                    }
                }

                if (showClearSettingsDialog) {
                    FloatingDialog(
                        title = { Text("Clear all settings?") },
                        text = null,
                        isPortrait = isPortrait,
                        confirmButton = {
                            Button(onClick = {
                                settings.clearSettings()
                                showClearSettingsDialog = false
                            }) {
                                Text("Clear")
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = {
                                showClearSettingsDialog = false
                            }) {
                                Text("Dismiss")
                            }
                        },
                        onDismissRequest = { showClearSettingsDialog = false }
                    )
                }

                if (showAppThemeModeDialog) {
                    RadioDialog(
                        title = "Theme",
                        text = "",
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
                        text = "",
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
                        text = "You can choose whats action will be use if you click on time",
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

@Composable
fun AboutApplication() {
    val uriHandler = LocalUriHandler.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 26.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .size(160.dp)
                .background(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(24.dp)
                )
        )
    }
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    Text(
        text = "by JustDeax",
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        TextFAB(
            text = "| ${BuildConfig.VERSION_NAME} |\nCheck update",
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            onClick = {
                uriHandler.openUri("https://github.com/JustDeax/ComposeClock/releases/latest")
            }
        )
        TextFAB(
            text = "| Application |\nGithub",
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            onClick = {
                uriHandler.openUri("https://github.com/JustDeax/ComposeClock")
            }
        )
        TextFAB(
            text = "| Author |\nGithub",
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            onClick = {
                uriHandler.openUri("https://github.com/JustDeax")
            }
        )
    }
}

@Composable
fun TextFAB(text: String, modifier: Modifier, onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(8.dp),
            softWrap = true,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun SettingsActivityPreview() {
    AppTheme(2) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        AnimatedTitle("Settings")
                    },
                    actions = {
                        ExpandDropdownMenu {}
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {},
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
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
                    AboutApplication()

                    FloatingSpacer()

                    SettingsTitle("General")

                    ActivitySettingsRow("Theme") {
                        ElevatedButton(onClick = {}) {
                            Text("Default")
                        }
                    }

                    FloatingSpacer()
                }
            }
        }
    }
}