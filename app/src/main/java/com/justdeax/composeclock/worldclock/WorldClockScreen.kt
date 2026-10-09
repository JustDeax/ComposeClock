package com.justdeax.composeclock.worldclock

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AppScreenPreview
import com.justdeax.composeclock.ui.BoldTimeTextStyle
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.standardAutoSizeText
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.time.Duration.Companion.milliseconds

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
        Column(Modifier.fillMaxSize()) {
            MainTimeSurface()

            if (clocks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_world_clocks),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(350.dp),
                    contentPadding = PaddingValues(
                        bottom = (100 + 8 + 8).dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                }
            }
        }

        AnimatedButton(
            onClick = { ToastManager.show(R.string.world_clocks_unavailable) },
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

@Composable
fun MainTimeSurface() {
    val background = MaterialTheme.colorScheme.primaryContainer
    val color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)

    val context = LocalContext.current
    //val is24Hour = remember { DateFormat.is24HourFormat(context) }

    var timeText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalTime.now()
            timeText = TimeF.toLocalizedWorldClockTime(
                hour = now.hour,
                minute = now.minute,
                second = now.second
            )
            delay(100L.milliseconds)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = timeText,
                style = BoldTimeTextStyle,
                autoSize = standardAutoSizeText,
                color = color,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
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
