package com.justdeax.composeclock.ui.dialog

import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat.getString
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
                    text = stringResource(R.string.default_1),
                    isSelected = currentUri == SoundUtil.DEFAULT,
                    onClick = { onConfirm(SoundUtil.DEFAULT) }
                )

                if (currentUri != SoundUtil.NONE && currentUri != SoundUtil.DEFAULT) {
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
                        val intent =
                            android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_TYPE,
                                    RingtoneManager.TYPE_ALARM
                                )
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_TITLE,
                                    getString(context, R.string.choose_timer_sound)
                                )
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
                Text(stringResource(R.string.close))
            }
        },
        onDismissRequest = onDismiss
    )
}