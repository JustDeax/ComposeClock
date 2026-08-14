package com.justdeax.composeclock.worldclock

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.ScreenSaverActivity
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AppScreenPreview
import com.justdeax.composeclock.ui.FloatingStandardDoubleActionButton
import com.justdeax.composeclock.ui.ToastManager

@Composable
fun WorldClockScreen() {
    WorldClockScreenContent()
}

@Suppress("KotlinConstantConditions")
@Composable
fun WorldClockScreenContent() {
    val context = LocalContext.current
    val clocks = emptyList<Int>()

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (clocks.isEmpty()) MaterialTheme.colorScheme.surfaceContainer
                else MaterialTheme.colorScheme.background
            )
    ) {
        if (clocks.isEmpty()) {
            Text(
                text = stringResource(R.string.no_world_clocks),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                softWrap = true,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        val noWorldClocks = stringResource(R.string.no_world_clocks)
        FloatingStandardDoubleActionButton(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.BottomCenter),
            firstSize = 100.dp,
            secondsSize = 100.dp,
            firstAction = { ToastManager.show(noWorldClocks) },
            secondAction = {
                val intent = Intent(context, ScreenSaverActivity::class.java)
                context.startActivity(intent)
            }
        )
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun WorldClockAppScreenPreview() {
    AppScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.world_clock),
        page = Page.WorldClock
    ) {
        WorldClockScreenContent(

        )
    }
}
