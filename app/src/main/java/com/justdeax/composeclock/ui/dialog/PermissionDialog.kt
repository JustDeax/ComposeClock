@file:Suppress("SpellCheckingInspection")

package com.justdeax.composeclock.ui.dialog

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.MainActivity
import com.justdeax.composeclock.ui.DialogSettingsRow
import com.justdeax.composeclock.ui.Typography

@Composable
fun PermissionDialog(
    notificationPermissionGranted: Boolean,
    notificationShouldShowRationale: Boolean,
    notificationOnRequestPermission: () -> Unit,
    alarmPermissionGranted: Boolean,
    fullScreenIntentPermissionGranted: Boolean,
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    AlertDialog(
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = {
            Text(
                text = stringResource(R.string.permissions_required),
                style = Typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!notificationPermissionGranted) {
                    DialogSettingsRow(
                        title = stringResource(R.string.permissions_notification),
                        text = stringResource(R.string.permissions_notification_required)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    if (notificationShouldShowRationale) {
                                        val intent =
                                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data =
                                                    Uri.fromParts("package", context.packageName, null)
                                            }
                                        context.startActivity(intent)
                                    } else {
                                        notificationOnRequestPermission()
                                    }
                                } catch (_: Exception) {
                                }
                            }
                        ) {
                            Text(stringResource(R.string.grant))
                        }
                    }
                }

                if (!alarmPermissionGranted) {
                    DialogSettingsRow(
                        title = stringResource(R.string.permissions_alarm),
                        text = stringResource(R.string.permissions_alarm_required)
                    ) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    try {
                                        val intent =
                                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = "package:${context.packageName}".toUri()
                                            }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        try {
                                            val intent =
                                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data =
                                                        Uri.fromParts("package", context.packageName, null)
                                                }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                        }
                                    }
                                }
                            }
                        ) {
                            Text(stringResource(R.string.grant))
                        }
                    }
                }

                if (!fullScreenIntentPermissionGranted) {
                    DialogSettingsRow(
                        title = stringResource(R.string.permissions_full_screen_intent),
                        text = stringResource(R.string.permissions_full_screen_intent_required)
                    ) {
                        Button(
                            onClick = {
                                openFullScreenIntentSettings(context)
                            }
                        ) {
                            Text(stringResource(R.string.grant))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        onDismissRequest = {}
    )
}

@Composable
fun PermissionHandler() {
    val context = LocalContext.current

    if (canPostNotifications(context) &&
        canScheduleExactAlarms(context) &&
        canUseFullScreenIntent(context)
    ) return

    var notificationPermissionGranted by remember {
        mutableStateOf(canPostNotifications(context))
    }

    var notificationShouldShowRationale by remember {
        mutableStateOf(notificationShouldShowRationale(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationPermissionGranted = isGranted
        notificationShouldShowRationale = notificationShouldShowRationale(context)
    }

    var alarmPermissionGranted by remember {
        mutableStateOf(canScheduleExactAlarms(context))
    }

    var fullScreenIntentPermissionGranted by remember {
        mutableStateOf(canUseFullScreenIntent(context))
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationPermissionGranted = canPostNotifications(context)
                alarmPermissionGranted = canScheduleExactAlarms(context)
                fullScreenIntentPermissionGranted = canUseFullScreenIntent(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (!notificationPermissionGranted || !alarmPermissionGranted || !fullScreenIntentPermissionGranted) {
        PermissionDialog(
            notificationPermissionGranted = notificationPermissionGranted,
            notificationShouldShowRationale = notificationShouldShowRationale,
            notificationOnRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            alarmPermissionGranted = alarmPermissionGranted,
            fullScreenIntentPermissionGranted = fullScreenIntentPermissionGranted
        )
    }
}

fun openFullScreenIntentSettings(context: Context) {
    val packageName = context.packageName

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                "package:$packageName".toUri()
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return
        } catch (_: Exception) {}
    }

    try {
        val miuiIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
            setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
            putExtra("extra_pkgname", packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(miuiIntent)
        return
    } catch (_: Exception) {}

    try {
        val oppoIntent = Intent().apply {
            setClassName("com.coloros.safecenter", "com.coloros.safecenter.permission.PermissionManagerActivity")
            putExtra("pkg_name", packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(oppoIntent)
        return
    } catch (_: Exception) {}

    try {
        val vivoIntent = Intent().apply {
            setClassName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.SoftPermissionDetailActivity")
            putExtra("packagename", packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(vivoIntent)
        return
    } catch (_: Exception) {}

    try {
        val huaweiIntent = Intent().apply {
            setClassName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui.MainActivity")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(huaweiIntent)
        return
    } catch (_: Exception) {}

    try {
        val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallbackIntent)
    } catch (_: Exception) {}
}

fun canPostNotifications(context: Context): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}

fun notificationShouldShowRationale(context: Context): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shouldShowRequestPermissionRationale(
        context as MainActivity, Manifest.permission.POST_NOTIFICATIONS
    )
}

fun canScheduleExactAlarms(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }
}

fun canUseFullScreenIntent(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.canUseFullScreenIntent()
    } else {
        true
    }
}