package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.TextActionButton
import com.justdeax.composeclock.data.AUTHOR_BOOST_Y_URI
import com.justdeax.composeclock.data.AUTHOR_KOFI_URI
import com.justdeax.composeclock.ui.Typography

@Composable
fun DonationDialog(
    disableAutoShowDonationDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    val uriHandler = LocalUriHandler.current
    val titleTextStyle = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )
    val lifecycleOwner = LocalLifecycleOwner.current

    var leaveTimestamp by remember { mutableLongStateOf(0L) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && leaveTimestamp > 0L) {
                val elapsedSeconds = (System.currentTimeMillis() - leaveTimestamp) / 1000
                if (elapsedSeconds >= 10) {
                    disableAutoShowDonationDialog()
                }
                leaveTimestamp = 0L
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AlertDialog(
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = {
            Row {
                Icon(
                    painter = painterResource(R.drawable.round_favorite_24),
                    contentDescription = null
                )
                Text(
                    text = stringResource(R.string.support_development),
                    style = Typography.headlineMedium
                )
            }
        },
        text = {
            Column(Modifier.verticalScroll(scrollState)) {
                Text(
                    text = stringResource(R.string.support_development_desc),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.recommend),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                TextActionButton(
                    onClick = {
                        leaveTimestamp = System.currentTimeMillis()
                        uriHandler.openUri(AUTHOR_KOFI_URI)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFFFF5A16),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.kofi_symbol),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.kofi),
                        style = titleTextStyle,
                        color = Color(0xFF202020),
                        softWrap = true
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.other_method),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                TextActionButton(
                    onClick = { uriHandler.openUri(AUTHOR_BOOST_Y_URI) },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFFF6F6F6),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.boosty_symbol),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.boost_y),
                        style = titleTextStyle,
                        color = Color(0xFF242B2C),
                        softWrap = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.no_maybe_later))
            }
        },
        onDismissRequest = {}
    )
}
