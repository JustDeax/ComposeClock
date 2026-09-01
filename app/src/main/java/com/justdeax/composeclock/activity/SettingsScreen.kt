package com.justdeax.composeclock.activity

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.justdeax.composeclock.data.APP_GITHUB_RELEASE_URI
import com.justdeax.composeclock.data.APP_GITHUB_URI
import com.justdeax.composeclock.data.AUTHOR_GITHUB_URI
import com.justdeax.composeclock.data.AppThemeColor
import com.justdeax.composeclock.data.AppThemeMode
import com.justdeax.composeclock.data.AppThemePaletteStyle
import com.justdeax.composeclock.data.SettingsViewModel
import com.justdeax.composeclock.ui.AppTheme
import com.justdeax.composeclock.ui.AppToast
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenu
import com.justdeax.composeclock.ui.FloatingDropdownMenuItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.FloatingSpacer
import com.justdeax.composeclock.ui.ScreenSettingsRow
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.dialog.AlarmFirstWeekdayDialog
import com.justdeax.composeclock.ui.dialog.AlarmSnoozeLengthDialog
import com.justdeax.composeclock.ui.dialog.AlarmVolumeButtonActionDialog
import com.justdeax.composeclock.ui.dialog.AppStartPageDialog
import com.justdeax.composeclock.ui.dialog.ColorSurface
import com.justdeax.composeclock.ui.dialog.DonationDialog
import com.justdeax.composeclock.ui.dialog.StopwatchTapActionIcon
import com.justdeax.composeclock.ui.dialog.StopwatchTapTimeActionDialog
import com.justdeax.composeclock.ui.dialog.ThemeColorPickerDialog
import com.justdeax.composeclock.ui.dialog.ThemeModeDialog
import com.justdeax.composeclock.ui.dialog.ThemePaletteStyleDialog
import com.justdeax.composeclock.ui.dialog.TimerSoundPickerDialog
import com.justdeax.composeclock.ui.dialog.appThemeColorColor
import com.justdeax.composeclock.ui.dialog.getAppStartPage
import com.justdeax.composeclock.ui.dialog.getAppThemeMode
import com.justdeax.composeclock.ui.dialog.getAppThemePaletteStyle
import com.justdeax.composeclock.ui.dialog.getArFirstWeekday
import com.justdeax.composeclock.ui.dialog.getTmSound

@Composable
fun SettingsScreen(
    settings: SettingsViewModel,
    onExit: () -> Unit
) {
    val scrollState = rememberScrollState()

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
                SettingsTopAppBar(onExit = onExit) {
                    SettingsDropdownMenu(
                        clearSettings = { settings.clearSettings() }
                    )
                }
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
                        SettingsScreenContent(settings = settings)
                    }
                }
            }
        }
        AppToast()
    }
}

@Composable
fun SettingsScreenContent(settings: SettingsViewModel) {
    var showAppThemeModeDialog by rememberSaveable { mutableStateOf(false) }
    var showAppThemeColorDialog by rememberSaveable { mutableStateOf(false) }
    var showAppThemePaletteStyleDialog by rememberSaveable { mutableStateOf(false) }
    var showAppStartPageDialog by rememberSaveable { mutableStateOf(false) }
    var showArSnoozeLengthDialog by rememberSaveable { mutableStateOf(false) }
    var showArVolumeButtonActionDialog by rememberSaveable { mutableStateOf(false) }
    var showArStartWeekdayDialog by rememberSaveable { mutableStateOf(false) }
    var showTmSoundPickerDialog by rememberSaveable { mutableStateOf(false) }
    var showSwTapTimeActionDialog by rememberSaveable { mutableStateOf(false) }
    var showDonationDialog by rememberSaveable { mutableStateOf(false) }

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
    val appSettingsLaunchCount by settings.appSettingsLaunchCount
        .flow.collectAsStateWithLifecycle(0)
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

    LaunchedEffect(appSettingsLaunchCount) {
        showDonationDialog = when (appSettingsLaunchCount) {
            3, 10, 30 -> true
            else -> false
        }
    }

    AboutApplication(showDonationDialog = { showDonationDialog = true })
    FloatingSpacer()
    SettingsTitle(stringResource(R.string.general))

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current
        val appLanguageOnClick = {
            context.startActivity(
                Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            )
        }
        ScreenSettingsRow(
            text = stringResource(R.string.language),
            onClick = appLanguageOnClick
        ) {
            ElevatedButton(onClick = appLanguageOnClick) {
                Text(
                    text = stringResource(R.string.choose),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    val appThemeOnClick = {
        showAppThemeModeDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.theme),
        onClick = appThemeOnClick
    ) {
        ElevatedButton(onClick = appThemeOnClick) {
            Text(
                text = stringResource(getAppThemeMode(appThemeMode)),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appColorOnClick = {
        showAppThemeColorDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.app_color),
        onClick = appColorOnClick
    ) {
        ColorSurface(
            onClick = appColorOnClick,
            modifier = Modifier.size(40.dp),
            color = appThemeColorColor(appThemeColor),
            isBorder = true
        )
    }

    val appPaletteStyleIsUnavailableMessage =
        stringResource(R.string.app_palette_style_is_unavailable)
    val appThemeColorIsDynamic = appThemeColor == AppThemeColor.DYNAMIC.hex
    val appPaletteStyleOnClick = {
        if (appThemeColorIsDynamic) {
            ToastManager.show(appPaletteStyleIsUnavailableMessage, duration = 3000)
        } else {
            showAppThemePaletteStyleDialog = true
        }
    }
    ScreenSettingsRow(
        text = stringResource(R.string.app_palette_style),
        onClick = appPaletteStyleOnClick
    ) {
        ElevatedButton(
            onClick = appPaletteStyleOnClick,
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor =
                    if (appThemeColorIsDynamic) ButtonDefaults.elevatedButtonColors().disabledContainerColor
                    else ButtonDefaults.elevatedButtonColors().containerColor,
                contentColor =
                    if (appThemeColorIsDynamic) ButtonDefaults.elevatedButtonColors().disabledContentColor
                    else ButtonDefaults.elevatedButtonColors().contentColor
            )
        ) {
            Text(
                text = stringResource(getAppThemePaletteStyle(appThemePaletteStyle)),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appStartPageOnClick = {
        showAppStartPageDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.start_page),
        onClick = appStartPageOnClick
    ) {
        ElevatedButton(onClick = appStartPageOnClick) {
            Text(
                text = stringResource(getAppStartPage(appStartPage)),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val appScreenAlwaysOnOnClick = {
        settings.set(settings.appScreenAlwaysOn, !appScreenAlwaysOn)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.screen_always_on),
        onClick = appScreenAlwaysOnOnClick
    ) {
        Switch(
            checked = appScreenAlwaysOn,
            onCheckedChange = { _ -> appScreenAlwaysOnOnClick() }
        )
    }

    SettingsTitle(stringResource(R.string.alarm))

    val arGraduallyIncreaseVolumeOnClick = {
        settings.set(settings.arGraduallyIncreaseVolume, !arGraduallyIncreaseVolume)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.gradually_increase_volume),
        onClick = arGraduallyIncreaseVolumeOnClick
    ) {
        Switch(
            checked = arGraduallyIncreaseVolume,
            onCheckedChange = { _ -> arGraduallyIncreaseVolumeOnClick() }
        )
    }

    val arSnoozeLengthOnClick = {
        showArSnoozeLengthDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.snooze_length),
        onClick = arSnoozeLengthOnClick
    ) {
        ElevatedButton(onClick = arSnoozeLengthOnClick) {
            Text(
                text = arSnoozeLength.toString(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

//    val arVolumeButtonActionOnClick = {
//        showArVolumeButtonActionDialog = true
//    }
//    ScreenSettingsRow(
//        text = stringResource(R.string.volume_button_action),
//        onClick = arVolumeButtonActionOnClick
//    ) {
//        ElevatedButton(onClick = arVolumeButtonActionOnClick) {
//            Text(
//                text = stringResource(AlarmVolumeButtonAction.entries[arVolumeButtonAction].titleRes),
//                style = MaterialTheme.typography.titleMedium
//            )
//        }
//    }

    val arStartWeekdayOnClick = {
        showArStartWeekdayDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.first_weekday),
        onClick = arStartWeekdayOnClick
    ) {
        ElevatedButton(onClick = arStartWeekdayOnClick) {
            Text(
                text = stringResource(getArFirstWeekday(arFirstWeekday)),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    SettingsTitle(stringResource(R.string.timer))

    val tmSoundOnClick = {
        showTmSoundPickerDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.sound),
        onClick = tmSoundOnClick
    ) {
        val context = LocalContext.current
        ElevatedButton(onClick = tmSoundOnClick) {
            Text(
                text = getTmSound(context, tmSoundUri),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    val tmGraduallyIncreaseVolumeOnClick = {
        settings.set(settings.tmGraduallyIncreaseVolume, !tmGraduallyIncreaseVolume)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.gradually_increase_volume),
        onClick = tmGraduallyIncreaseVolumeOnClick
    ) {
        Switch(
            checked = tmGraduallyIncreaseVolume,
            onCheckedChange = { _ -> tmGraduallyIncreaseVolumeOnClick() }
        )
    }

    val tmVibrateOnClick = {
        settings.set(settings.tmVibrate, !tmVibrate)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.vibrate),
        onClick = tmVibrateOnClick
    ) {
        Switch(
            checked = tmVibrate,
            onCheckedChange = { _ -> tmVibrateOnClick() }
        )
    }

    SettingsTitle(stringResource(R.string.stopwatch))

    val swNotificationModeOnClick = {
        settings.set(settings.swNotificationMode, !swNotificationMode)
    }
    ScreenSettingsRow(
        text = stringResource(R.string.notification),
        onClick = swNotificationModeOnClick
    ) {
        Switch(
            checked = swNotificationMode,
            onCheckedChange = { _ -> swNotificationModeOnClick() }
        )
    }

    val swTapTimeActionOnClick = {
        showSwTapTimeActionDialog = true
    }
    ScreenSettingsRow(
        text = stringResource(R.string.tap_time_action),
        onClick = swTapTimeActionOnClick
    ) {
        ElevatedButton(onClick = swTapTimeActionOnClick) {
            StopwatchTapActionIcon(swTapTimeAction)
        }
    }

    Text(
        text = stringResource(
            R.string.app_name_value,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        softWrap = true,
        textAlign = TextAlign.Center
    )

    if (showDonationDialog) {
        val bigThanksForTheDonate = stringResource(R.string.big_thanks_for_the_donate)
        DonationDialog(
            disableAutoShowDonationDialog = {
                showDonationDialog = false
                ToastManager.show(
                    message = bigThanksForTheDonate,
                    duration = 5000
                )
                settings.set(settings.appSettingsLaunchCount, Int.MIN_VALUE)
            },
            onDismiss = {
                showDonationDialog = false
            }
        )
    }

    if (showAppThemeModeDialog) {
        ThemeModeDialog(
            currentIndex = appThemeMode,
            onDismiss = { showAppThemeModeDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemeMode, i)
                showAppThemeModeDialog = false
            }
        )
    }

    if (showAppThemeColorDialog) {
        ThemeColorPickerDialog(
            currentColor = appThemeColor,
            onDismiss = { showAppThemeColorDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemeColor, i)
                showAppThemeColorDialog = false
            }
        )
    }

    if (showAppThemePaletteStyleDialog) {
        ThemePaletteStyleDialog(
            currentIndex = appThemePaletteStyle,
            onDismiss = { showAppThemePaletteStyleDialog = false },
            onConfirm = { i ->
                settings.set(settings.appThemePaletteStyle, i)
                showAppThemePaletteStyleDialog = false
            }
        )
    }

    if (showAppStartPageDialog) {
        AppStartPageDialog(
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
fun AboutApplication(showDonationDialog: () -> Unit) {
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
            .padding(top = 8.dp)
    ) {
        TextActionButton(
            onClick = { uriHandler.openUri(APP_GITHUB_RELEASE_URI) },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.app_version_value, BuildConfig.VERSION_NAME),
                softWrap = true,
                textAlign = TextAlign.Center
            )
        }
        TextActionButton(
            onClick = showDonationDialog,
            modifier = Modifier.weight(1f),
            containerColor = MaterialTheme.colorScheme.surfaceTint
        ) {
            Icon(
                painter = painterResource(R.drawable.round_favorite_24),
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.support_development_donate),
                softWrap = true,
                textAlign = TextAlign.Center
            )
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
    ) {
        TextActionButton(
            onClick = { uriHandler.openUri(APP_GITHUB_URI) },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.application_github),
                softWrap = true,
                textAlign = TextAlign.Center
            )
        }
        TextActionButton(
            onClick = { uriHandler.openUri(AUTHOR_GITHUB_URI) },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.author_github),
                softWrap = true,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TextActionButton(
    onClick: () -> Unit,
    modifier: Modifier,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    content: @Composable (RowScope.() -> Unit)
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.padding(4.dp),
        containerColor = containerColor,
        contentColor = contentColorFor(containerColor),
        elevation = elevation
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
fun SettingsTopAppBar(
    onExit: () -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    @OptIn(ExperimentalMaterial3Api::class)
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.settings),
                style = Typography.headlineMedium
            )
        },
        actions = actions,
        navigationIcon = {
            FilledIconButton(
                onClick = onExit,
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

@Composable
fun SettingsDropdownMenu(clearSettings: () -> Unit) {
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
            drawRes = R.drawable.round_refresh_24,
            onClick = {
                showResetSettingsDialog = true
                showTopAppBarMenu = false
            }
        )
    }

    if (showResetSettingsDialog) {
        AlertDialog(
            title = {
                Text(stringResource(R.string.reset_all_settings))
            },
            text = null,
            confirmButton = {
                Button(onClick = {
                    clearSettings()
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

@Composable
fun SettingsTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(
            start = 8.dp,
            top = 16.dp,
            end = 8.dp,
            bottom = 8.dp
        ),
        style = MaterialTheme.typography.headlineMedium
    )
}

@Preview(
    showSystemUi = true
)
@Composable
fun SettingsScreenPreview() {
    AppTheme(
        appThemeMode = AppThemeMode.Dark.ordinal,
        appThemeColor = AppThemeColor.STANDARD.hex,
        appThemePaletteStyle = AppThemePaletteStyle.TonalSpot.ordinal
    ) {
        Scaffold(
            topBar = {
                SettingsTopAppBar(onExit = {}) {
                    ExpandDropdownMenu {}
                }
            },
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                FloatingPage {
                    Column(Modifier.fillMaxSize()) {
                        AboutApplication(
                            showDonationDialog = {}
                        )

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
