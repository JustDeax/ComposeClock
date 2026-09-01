package com.justdeax.composeclock.worldclock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppScreenPreview
import com.justdeax.composeclock.ui.ToastManager

@Composable
fun WorldClockScreen() {
    WorldClockScreenContent()
}

@Suppress("KotlinConstantConditions")
@Composable
fun WorldClockScreenContent() {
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
        AnimatedButton(
            onClick = { ToastManager.show(noWorldClocks) },
            modifier = Modifier
                .size(100.dp)
                .padding(bottom = 16.dp, end = 16.dp)
                .align(Alignment.BottomEnd),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            roundedCornerEnd = 100,
            roundedCornerStart = 25
        ) {
            Icon(
                painter = painterResource(R.drawable.round_add_24),
                contentDescription = stringResource(R.string.add_world_clock)
            )
        }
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
