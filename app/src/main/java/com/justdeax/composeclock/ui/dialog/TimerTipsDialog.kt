package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R

@Composable
fun TimerTipsDialog(
    isPortrait: Boolean,
    onDismiss: () -> Unit
) {
    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text(stringResource(R.string.timer_tips)) },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = stringResource(R.string.timer_tips_desc),
                    fontSize = 18.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.ok))
            }
        },
        onDismissRequest = onDismiss
    )
}
