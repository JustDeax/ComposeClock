package com.justdeax.composeclock.ui.dialog

import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import com.justdeax.composeclock.util.SoundUtil

@Composable
fun SoundPickerDialog(
    isPortrait: Boolean,
    currentUri: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.let { intent ->
            IntentCompat.getParcelableExtra(
                intent,
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                android.net.Uri::class.java
            )
        }
        if (uri != null) onConfirm(uri.toString())
    }

    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text("Select Timer Sound") },
        text = {
            Column {
                SoundOption(
                    label = "None",
                    isSelected = currentUri == SoundUtil.NONE,
                    onClick = { onConfirm(SoundUtil.NONE) }
                )
                SoundOption(
                    label = "Default",
                    isSelected = currentUri == SoundUtil.DEFAULT,
                    onClick = { onConfirm(SoundUtil.DEFAULT) }
                )

                val customLabel =
                    if (currentUri != SoundUtil.NONE && currentUri != SoundUtil.DEFAULT) {
                        SoundUtil.getSoundName(context, currentUri)
                    } else {
                        "Custom..."
                    }

                SoundOption(
                    label = customLabel,
                    isSelected = currentUri != SoundUtil.NONE && currentUri != SoundUtil.DEFAULT,
                    onClick = {
                        val intent =
                            android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_TYPE,
                                    RingtoneManager.TYPE_ALARM
                                )
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Timer Sound")
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                    if (currentUri != SoundUtil.NONE && currentUri != SoundUtil.DEFAULT) currentUri.toUri() else null as android.net.Uri?
                                )
                            }
                        launcher.launch(intent)
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        onDismissRequest = onDismiss
    )
}

@Composable
private fun SoundOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
