package com.justdeax.composeclock.activity

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.BuildConfig
import com.justdeax.composeclock.R
import com.justdeax.composeclock.alarm.Weekday
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.ScreenSettingsRow
import com.justdeax.composeclock.ui.SettingsTitle
import com.justdeax.composeclock.ui.StopwatchTapActionIcon
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.dialog.AlarmFirstWeekdayDialog
import com.justdeax.composeclock.ui.dialog.AlarmSnoozeLengthDialog
import com.justdeax.composeclock.ui.dialog.AlarmVolumeButtonActionDialog
import com.justdeax.composeclock.ui.dialog.ColorPickerDialog
import com.justdeax.composeclock.ui.dialog.ColorSurface
import com.justdeax.composeclock.ui.dialog.FloatingDialog
import com.justdeax.composeclock.ui.dialog.PaletteStyleDialog
import com.justdeax.composeclock.ui.dialog.StartPageDialog
import com.justdeax.composeclock.ui.dialog.StopwatchTapTimeActionDialog
import com.justdeax.composeclock.ui.dialog.ThemeDialog
import com.justdeax.composeclock.ui.dialog.TimerSoundPickerDialog
import com.justdeax.composeclock.util.SoundUtil
import com.materialkolor.PaletteStyle

@Composable
fun SettingsScreen(
    activity: SettingsActivity,
    settings: SettingsViewModel
) {
    val scrollState = rememberScrollState()
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(settings.initialThemeMode.value)
    val appThemeColor by settings.appThemeColor
        .flow.collectAsStateWithLifecycle(settings.initialThemeColor.value)
    val appThemePaletteStyle by settings.appThemePaletteStyle
        .flow.collectAsStateWithLifecycle(settings.initialThemePaletteStyle.value)

    AppTheme(appThemeMode, appThemeColor, appThemePaletteStyle) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.settings),
                            style = Typography.headlineMedium
                        )
                    },
                    actions = {
                        SettingsDropdownMenu(isPortrait, settings)
                    },
                    navigationIcon = {
                        FilledIconButton(
                            onClick = activity::finish,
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
            }
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                    ) {
                        SettingsScreenContent(
                            isPortrait = isPortrait,
                            settings = settings
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreenContent(
    isPortrait: Boolean,
    settings: SettingsViewModel
) {
    var showAppThemeModeDialog by remember { mutableStateOf(false) }
    var showAppThemeColorDialog by remember { mutableStateOf(false) }
    var showAppThemePaletteStyleDialog by remember { mutableStateOf(false) }
    var showAppStartPageDialog by remember { mutableStateOf(false) }

    var showArSnoozeLengthDialog by remember { mutableStateOf(false) }
    var showArVolumeButtonActionDialog by remember { mutableStateOf(false) }
    var showArStartWeekdayDialog by remember { mutableStateOf(false) }

    var showTmSoundPickerDialog by remember { mutableStateOf(false) }

    var showSwTapTimeActionDialog by remember { mutableStateOf(false) }

    val appThemeMode by settings.appThemeMode
        .flow.collectAsStateWithLifecycle(settings.initialThemeMode.value)
    val appThemeColor by settings.appThemeColor
        .flow.collectAsStateWithLifecycle(settings.initialThemeColor.value)
    val appThemePaletteStyle by settings.appThemePaletteStyle
        .flow.collectAsStateWithLifecycle(settings.initialThemePaletteStyle.value)
    val appStartPage by settings.appStartPage
        .flow.collectAsStateWithLifecycle(0)
    val appScreenAlwaysOn by settings.appScreenAlwaysOn
        .flow.collectAsStateWithLifecycle(false)

    val arGraduallyIncreaseVolume by settings.arGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val arSnoozeLength by settings.arSnoozeLength
        .flow.collectAsStateWithLifecycle(0)
    val arVolumeButtonAction by settings.arVolumeButtonAction
        .flow.collectAsStateWithLifecycle(0)
    val arFirstWeekday by settings.arFirstWeekday
        .flow.collectAsStateWithLifecycle(0)

    val tmSoundUri by settings.tmSoundUri
        .flow.collectAsStateWithLifecycle("")
    val tmGraduallyIncreaseVolume by settings.tmGraduallyIncreaseVolume
        .flow.collectAsStateWithLifecycle(false)
    val tmVibrate by settings.tmVibrate
        .flow.collectAsStateWithLifecycle(false)

    val swNotificationMode by settings.swNotificationMode
        .flow.collectAsStateWithLifecycle(false)
    val swTapTimeAction by settings.swTapTimeAction
        .flow.collectAsStateWithLifecycle(0)

    AboutApplication()

    FloatingSpacer()

    SettingsTitle(stringResource(R.string.general))

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current

        val appLanguageAction = {
            val intent =
                Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            context.startActivity(intent)
        }
        ScreenSettingsRow(
            text = stringResource(R.string.language),
            onClick = appLanguageAction
        ) {
            ElevatedButton(onClick = appLanguageAction) {
                Text(
                    text = stringResource(R.string.choose),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    val appThemeAction = {
        showAppThemeModeDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.theme),
        onClick = appThemeAction
    ) {
        ElevatedButton(onClick = appThemeAction) {
            Text(
                text = stringResource(AppThemeMode.entries[appThemeMode].titleRes),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appColorAction = {
        showAppThemeColorDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.app_color),
        onClick = appColorAction
    ) {
        ColorSurface(
            onClick = appColorAction,
            modifier = Modifier.size(40.dp),
            color =
                if (appThemeColor == AppThemeColor.DYNAMIC_HEX) MaterialTheme.colorScheme.primary
                else Color(appThemeColor),
            isBorder = true
        )
    }

    val appPaletteStyleAction = {
        if (appThemeColor != AppThemeColor.DYNAMIC_HEX)
            showAppThemePaletteStyleDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.app_palette_style),
        onClick = appPaletteStyleAction
    ) {
        ElevatedButton(
            onClick = appPaletteStyleAction,
            enabled = appThemeColor != AppThemeColor.DYNAMIC_HEX
        ) {
            Text(
                text = stringResource(
                    AppThemePaletteStyle.entries[appThemePaletteStyle].titleRes
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appStartPageAction = {
        showAppStartPageDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.start_page),
        onClick = appStartPageAction
    ) {
        ElevatedButton(onClick = appStartPageAction) {
            Text(
                text = stringResource(Page.entries[appStartPage].titleRes),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appScreenAlwaysOnAction = {
        settings.set(settings.appScreenAlwaysOn, !appScreenAlwaysOn)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.screen_always_on),
        onClick = appScreenAlwaysOnAction
    ) {
        Switch(
            checked = appScreenAlwaysOn,
            onCheckedChange = { _ -> appScreenAlwaysOnAction() }
        )
    }

    SettingsTitle(stringResource(R.string.alarm))

    val arGraduallyIncreaseVolumeAction = {
        settings.set(
            settings.arGraduallyIncreaseVolume,
            !arGraduallyIncreaseVolume
        )
    }
    ScreenSettingsRow(
        text = stringResource(R.string.gradually_increase_volume),
        onClick = arGraduallyIncreaseVolumeAction
    ) {
        Switch(
            checked = arGraduallyIncreaseVolume,
            onCheckedChange = { _ -> arGraduallyIncreaseVolumeAction() }
        )
    }

    val arSnoozeLengthAction = {
        showArSnoozeLengthDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.snooze_length),
        onClick = arSnoozeLengthAction
    ) {
        ElevatedButton(onClick = arSnoozeLengthAction) {
            Text(
                text = arSnoozeLength.toString(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

//    val arVolumeButtonActionAction = {
//        showArVolumeButtonActionDialog = true
//    }
//    ScreenSettingsRow(
//        text = stringResource(R.string.volume_button_action),
//        onClick = arVolumeButtonActionAction
//    ) {
//        ElevatedButton(onClick = arVolumeButtonActionAction) {
//            Text(
//                text = stringResource(AlarmVolumeButtonAction.entries[arVolumeButtonAction].titleRes),
//                style = MaterialTheme.typography.titleMedium
//            )
//        }
//    }

    val arStartWeekdayAction = {
        showArStartWeekdayDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.first_weekday),
        onClick = arStartWeekdayAction
    ) {
        ElevatedButton(onClick = arStartWeekdayAction) {
            Text(
                text = stringResource(Weekday.entries[arFirstWeekday].titleRes),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    SettingsTitle(stringResource(R.string.timer))

    val tmSoundAction = {
        showTmSoundPickerDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.sound),
        onClick = tmSoundAction
    ) {
        ElevatedButton(onClick = tmSoundAction) {
            Text(
                text = SoundUtil.getSoundName(LocalContext.current, tmSoundUri),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val tmGraduallyIncreaseVolumeAction = {
        settings.set(
            settings.tmGraduallyIncreaseVolume,
            !tmGraduallyIncreaseVolume
        )
    }
    ScreenSettingsRow(
        text = stringResource(R.string.gradually_increase_volume),
        onClick = tmGraduallyIncreaseVolumeAction
    ) {
        Switch(
            checked = tmGraduallyIncreaseVolume,
            onCheckedChange = { _ -> tmGraduallyIncreaseVolumeAction() }
        )
    }

    val tmVibrateAction = {
        settings.set(
            settings.tmVibrate,
            !tmVibrate
        )
    }
    ScreenSettingsRow(
        text = stringResource(R.string.vibrate),
        onClick = tmVibrateAction
    ) {
        Switch(
            checked = tmVibrate,
            onCheckedChange = { _ -> tmVibrateAction() }
        )
    }

    SettingsTitle(stringResource(R.string.stopwatch))

    val swNotificationAction = {
        settings.set(
            settings.swNotificationMode,
            !swNotificationMode
        )
    }
    ScreenSettingsRow(
        text = stringResource(R.string.notification),
        onClick = swNotificationAction
    ) {
        Switch(
            checked = swNotificationMode,
            onCheckedChange = { _ -> swNotificationAction() }
        )
    }

    val swTapTimeActionAction = {
        showSwTapTimeActionDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.tap_time_action),
        onClick = swTapTimeActionAction
    ) {
        ElevatedButton(onClick = swTapTimeActionAction) {
            StopwatchTapActionIcon(swTapTimeAction)
        }
    }

    Text(
        text = stringResource(R.string.app_name_value, BuildConfig.VERSION_NAME),
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        softWrap = true,
        textAlign = TextAlign.Center
    )

    if (showAppThemeModeDialog) {
        ThemeDialog(
            isPortrait = isPortrait,
            currentIndex = appThemeMode,
            onDismiss = { showAppThemeModeDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemeMode, i)
                showAppThemeModeDialog = false
            }
        )
    }

    if (showAppThemeColorDialog) {
        ColorPickerDialog(
            isPortrait = isPortrait,
            currentColor = appThemeColor,
            onDismiss = { showAppThemeColorDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemeColor, i)
                showAppThemeColorDialog = false
            }
        )
    }

    if (showAppThemePaletteStyleDialog) {
        PaletteStyleDialog(
            isPortrait = isPortrait,
            currentIndex = appThemePaletteStyle,
            onDismiss = { showAppThemePaletteStyleDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemePaletteStyle, i)
                showAppThemePaletteStyleDialog = false
            }
        )
    }

    if (showAppStartPageDialog) {
        StartPageDialog(
            isPortrait = isPortrait,
            currentIndex = appStartPage,
            onDismiss = { showAppStartPageDialog = false },
            onConfirm = { i ->
                settings.set(settings.appStartPage, i)
                showAppStartPageDialog = false
            }
        )
    }

    if (showArSnoozeLengthDialog) {
        AlarmSnoozeLengthDialog(
            isPortrait = isPortrait,
            current = arSnoozeLength,
            onDismiss = { showArSnoozeLengthDialog = false },
            onConfirm = { i ->
                settings.set(settings.arSnoozeLength, i)
                showArSnoozeLengthDialog = false
            }
        )
    }

    if (showArVolumeButtonActionDialog) {
        AlarmVolumeButtonActionDialog(
            isPortrait = isPortrait,
            currentIndex = arVolumeButtonAction,
            onDismiss = { showArVolumeButtonActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.arVolumeButtonAction, i)
                showArVolumeButtonActionDialog = false
            }
        )
    }

    if (showArStartWeekdayDialog) {
        AlarmFirstWeekdayDialog(
            isPortrait = isPortrait,
            currentIndex = arFirstWeekday,
            onDismiss = { showArStartWeekdayDialog = false },
            onConfirm = { i ->
                settings.set(settings.arFirstWeekday, i)
                showArStartWeekdayDialog = false
            }
        )
    }

    if (showTmSoundPickerDialog) {
        TimerSoundPickerDialog(
            isPortrait = isPortrait,
            currentUri = tmSoundUri,
            onDismiss = { showTmSoundPickerDialog = false },
            onConfirm = { i ->
                settings.set(settings.tmSoundUri, i)
                showTmSoundPickerDialog = false
            }
        )
    }

    if (showSwTapTimeActionDialog) {
        StopwatchTapTimeActionDialog(
            isPortrait = isPortrait,
            currentIndex = swTapTimeAction,
            onDismiss = { showSwTapTimeActionDialog = false },
            onConfirm = { i ->
                settings.set(settings.swTapTimeAction, i)
                showSwTapTimeActionDialog = false
            }
        )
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
        Icon(
            painter = painterResource(R.drawable.ic_launcher_monochrome_no_paddings),
            contentDescription = null,
            modifier = Modifier
                .size(140.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                ),
            tint = MaterialTheme.colorScheme.primary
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
        text = stringResource(R.string.by_justdeax),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        TextActionButton(
            text = stringResource(R.string.check_update_value, BuildConfig.VERSION_NAME),
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            onClick = {
                uriHandler.openUri("https://github.com/JustDeax/ComposeClock/releases/latest")
            }
        )
        TextActionButton(
            text = stringResource(R.string.application_github),
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            onClick = {
                uriHandler.openUri("https://github.com/JustDeax/ComposeClock")
            }
        )
        TextActionButton(
            text = stringResource(R.string.author_github),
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
fun TextActionButton(text: String, modifier: Modifier, onClick: () -> Unit) {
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

@Composable
fun SettingsDropdownMenu(
    isPortrait: Boolean,
    settings: SettingsViewModel
) {
    var showTopAppBarMenu by remember { mutableStateOf(false) }
    var showResetSettingsDialog by remember { mutableStateOf(false) }

    ExpandDropdownMenu {
        showTopAppBarMenu = true
    }

    FloatingDropdownMenu(
        expanded = showTopAppBarMenu,
        shrink = { showTopAppBarMenu = false }
    ) {
        FloatingDropdownMenuItem(
            text = stringResource(R.string.reset),
            drawRes = R.drawable.round_refresh_24
        ) {
            showResetSettingsDialog = true
            showTopAppBarMenu = false
        }
    }

    if (showResetSettingsDialog) {
        FloatingDialog(
            isPortrait = isPortrait,
            title = {
                Text(stringResource(R.string.reset_all_settings))
            },
            text = null,
            confirmButton = {
                Button(onClick = {
                    settings.clearSettings()
                    showResetSettingsDialog = false
                }) {
                    Text(stringResource(R.string.reset))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    showResetSettingsDialog = false
                }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            onDismissRequest = { showResetSettingsDialog = false }
        )
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun SettingsScreenPreview() {
    AppTheme(
        appThemeMode = AppThemeMode.Dark.ordinal,
        appThemeColor = AppThemeColor.STANDARD_HEX,
        appThemePaletteStyle = PaletteStyle.TonalSpot.ordinal
    ) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.settings),
                            style = Typography.headlineMedium
                        )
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
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage {
                    Column(Modifier.fillMaxSize()) {
                        AboutApplication()

                        FloatingSpacer()

                        SettingsTitle(stringResource(R.string.general))

                        ScreenSettingsRow(
                            text = stringResource(R.string.theme),
                            onClick = {}
                        ) {
                            ElevatedButton(onClick = {}) {
                                Text(stringResource(R.string.system))
                            }
                        }
                    }
                }
            }
        }
    }
}