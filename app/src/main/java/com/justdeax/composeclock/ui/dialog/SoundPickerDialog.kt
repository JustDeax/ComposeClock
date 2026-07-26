package com.justdeax.composeclock.ui.dialog

import android.content.Intent
import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import com.justdeax.composeclock.R
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.util.SoundUtil

@Composable
fun SoundPickerDialog(
    isPortrait: Boolean,
    currentUri: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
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
    val intentTitle = stringResource(R.string.choose_timer_sound)

    FloatingDialog(
        isPortrait = isPortrait,
        title = {
            Text(
                text = stringResource(R.string.choose_timer_sound),
                style = Typography.headlineMedium
            )
        },
        text = {
            Column(
                Modifier
                    .selectableGroup()
                    .verticalScroll(scrollState)
            ) {
                RadioOption(
                    text = stringResource(R.string.none),
                    isSelected = currentUri == SoundUtil.NONE,
                    onClick = { onConfirm(SoundUtil.NONE) }
                )
                RadioOption(
                    text = stringResource(R.string.standard),
                    isSelected = currentUri == SoundUtil.STANDARD,
                    onClick = { onConfirm(SoundUtil.STANDARD) }
                )
                RadioOption(
                    text = stringResource(R.string.system_default),
                    isSelected = currentUri == SoundUtil.SYSTEM_DEFAULT,
                    onClick = { onConfirm(SoundUtil.SYSTEM_DEFAULT) }
                )

                if (!SoundUtil.isPreset(currentUri)) {
                    RadioOption(
                        text = SoundUtil.getSoundName(context, currentUri),
                        isSelected = true,
                        onClick = { onConfirm(currentUri) }
                    )
                }

                RadioOption(
                    text = stringResource(R.string.custom),
                    isSelected = false,
                    onClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_TYPE,
                                RingtoneManager.TYPE_ALARM
                            )
                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_TITLE,
                                intentTitle
                            )
                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                if (SoundUtil.isPreset(currentUri)) currentUri.toUri() else null
                            )
                        }
                        launcher.launch(intent)
                    }
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
        onDismissRequest = onDismiss
    )
}