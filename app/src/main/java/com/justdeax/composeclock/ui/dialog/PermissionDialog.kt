package com.justdeax.composeclock.ui.dialog

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import com.justdeax.composeclock.ui.Typography

@Composable
fun PermissionDialog(
    shouldShowRationale: Boolean,
    onRequestPermission: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        title = {
            Text(
                text = "Permissions required",
                style = Typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Notifications are essential for alarms and timers to work correctly. Please grant this permission to continue using the app.",
                style = Typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (shouldShowRationale) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    } else {
                        onRequestPermission()
                    }
                }
            ) {
                Text(if (shouldShowRationale) "Open Settings" else "Grant Permission")
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        onDismissRequest = {}
    )
}