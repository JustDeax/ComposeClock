package com.justdeax.composeclock.timer

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.data.PageData
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.ExpandDropdownMenu
import com.justdeax.composeclock.ui.FloatingBottomBar
import com.justdeax.composeclock.ui.FloatingBottomSheet
import com.justdeax.composeclock.ui.FloatingNavigationBarItem
import com.justdeax.composeclock.ui.FloatingPage
import com.justdeax.composeclock.ui.theme.AppTheme
import com.justdeax.composeclock.util.TimeF
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable
import java.math.RoundingMode
import kotlin.math.max
import kotlin.math.min

@Composable
fun TimerScreen(timer: TimerViewModel) {
    val elapsedTime by timer.elapsedTime.collectAsStateWithLifecycle(0)
    val isStarted by timer.isStarted.collectAsStateWithLifecycle(false)
    val isRunning by timer.isRunning.collectAsStateWithLifecycle(false)
    val isEnded by timer.isEnded.collectAsStateWithLifecycle(false)
    val totalTime by timer.totalTime.collectAsStateWithLifecycle(0)

    val savedTimers by timer.savedTimers.collectAsStateWithLifecycle()
    val timerChars by timer.timerChars.collectAsStateWithLifecycle()
    val charIndex by timer.charIndex.collectAsStateWithLifecycle(0)

    val context = LocalContext.current

    TimerScreenContent(
        elapsedTime = elapsedTime,
        isStarted = isStarted,
        isRunning = isRunning,
        isEnded = isEnded,
        totalTime = totalTime,
        startResume = { timer.startResume() },
        pause = { timer.pause() },
        reset = { isStop -> timer.reset(isStop) },
        addMinute = { timer.addMinute() },
        savedTimers = savedTimers,
        moveSaved = { from, to -> timer.moveSavedTimer(from, to) },
        addSaved = {
            if (timerChars.concatToString() != TimerViewModel.DEFAULT_TIMER_CHARS) {
                timer.addSavedTimer()
            } else {
                Toast.makeText(
                    context,
                    "Enter time to save",
                    Toast.LENGTH_LONG
                ).show()
            }
        },
        removeSaved = { index -> timer.removeSavedTimer(index) },
        timerChars = timerChars,
        charIndex = charIndex,
        textAppend = { char -> timer.textAppend(char) },
        textBackspace = { timer.textBackspace() },
        textNextField = { timer.textNextField() },
        textChange = { savedTimer -> timer.textChange(savedTimer) },
        changePomodoroMode = {
            Toast.makeText(
                context,
                "Pomodoro mode not available now",
                Toast.LENGTH_LONG
            ).show()
        }
    )
}

@Composable
fun TimerScreenContent(
    elapsedTime: Long,
    isStarted: Boolean,
    isRunning: Boolean,
    isEnded: Boolean,
    totalTime: Long,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: (Boolean) -> Unit,
    addMinute: () -> Unit,
    savedTimers: List<SavedTimer>,
    moveSaved: (Int, Int) -> Unit,
    addSaved: () -> Unit,
    removeSaved: (Int) -> Unit,
    timerChars: CharArray,
    charIndex: Int,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit,
    textChange: (SavedTimer) -> Unit,
    changePomodoroMode: () -> Unit
) {
    val timerText = remember(timerChars, elapsedTime) {
        if (isStarted) TimeF(elapsedTime).toTimerSeconds()
        else timerChars.concatToString()
    }
    val timerTextTotalTime = remember(isStarted) {
        TimeF(totalTime).toTimerWords()
    }
    val isTimerDefined = remember(timerChars, isStarted, isEnded) {
        timerText != TimerViewModel.DEFAULT_TIMER_CHARS || (isStarted && !isEnded)
    }

    val spacerPositionAnimation by animateFloatAsState(
        targetValue = charIndex.toFloat(),
        animationSpec = tween(200)
    )
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 18,
        animationSpec = tween(200)
    )
    val playButtonAlphaAnimation by animateFloatAsState(
        targetValue = if (isEnded) 0f else 1f,
        animationSpec = tween(200)
    )
    val circularProgressAnimation by animateFloatAsState(
        targetValue =
            if (isStarted) elapsedTime.toBigDecimal()
                .divide(totalTime.toBigDecimal(), 2, RoundingMode.HALF_UP)
                .toFloat()
            else 0f,
        animationSpec = tween(
            durationMillis = 250,
            easing = LinearEasing
        )
    )
    val circularAlphaAnimation by animateFloatAsState(
        targetValue = if (isStarted && !isEnded) 1f else 0f,
        animationSpec = tween(500)
    )
    val textBlinkAnimation = if (isStarted && !isRunning) {
        val infiniteTransition = rememberInfiniteTransition()
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse
            )
        ).value
    } else {
        1f
    }

    val monospaceStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }

    val localWindowInfo = LocalWindowInfo.current
    val windowHeight = remember(localWindowInfo) { localWindowInfo.containerDpSize.height }

    var showSavedTimerSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .padding(18.dp)
                .background(
                    color =
                        if (isEnded) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable(
                    onClick = {
                        if (isEnded) reset(false)
                        else if (isRunning) pause()
                        else startResume()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val calculatedFontSize = remember(density, maxWidth, timerText.length) {
                val containerWidthInSp = with(density) { maxWidth.toSp() }
                (containerWidthInSp.value / (timerText.length * 0.6f)).sp
            }
            val calculatedPanelSize = remember(density, maxWidth, timerText.length) {
                maxWidth / timerText.length
            }

            if (isStarted) {
                Text(
                    text = timerTextTotalTime,
                    fontSize = 36.sp,
                    style = monospaceStyle,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .align(Alignment.TopCenter)
                )
            }

            CircularProgressIndicator(
                progress = { circularProgressAnimation },
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .graphicsLayer { alpha = circularAlphaAnimation },
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 14.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                gapSize = 12.dp
            )

            Column(Modifier.graphicsLayer { alpha = textBlinkAnimation }) {
                Text(
                    text = timerText,
                    fontSize = calculatedFontSize,
                    style = monospaceStyle,
                    maxLines = 1,
                    softWrap = false
                )

                if (!isStarted) {
                    Spacer(
                        modifier = Modifier
                            .padding(start = calculatedPanelSize * spacerPositionAnimation)
                            .width(calculatedPanelSize)
                            .height(6.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onBackground,
                                shape = RoundedCornerShape(99.dp)
                            )
                    )
                }
            }
        }

        NumberPad(
            windowHeight = windowHeight,
            isStarted = isStarted,
            textAppend = { char -> textAppend(char) },
            textBackspace = { textBackspace() },
            textNextField = { textNextField() }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            if (isStarted) {
                AnimatedButton(
                    onClick = {
                        if (isRunning) reset(false) else reset(true)
                    },
                    modifier = Modifier
                        .background(color = Color.Transparent)
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                ) {
                    Icon(
                        painter =
                            if (isRunning) painterResource(R.drawable.round_refresh_24)
                            else painterResource(R.drawable.round_stop_24),
                        contentDescription = null
                    )
                }
            } else {
                TextButton(
                    onClick = { changePomodoroMode() },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.tomato_svgrepo_com_3_36),
                        contentDescription = null
                    )
                }
            }

            Button(
                onClick = { if (isRunning && isStarted) pause() else startResume() },
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .padding(8.dp)
                    .alpha(playButtonAlphaAnimation),
                enabled = isTimerDefined,
                shape = RoundedCornerShape(playButtonCornerAnimation.dp)
            ) {
                Icon(
                    painter = painterResource(
                        if (isRunning) R.drawable.round_pause_24
                        else R.drawable.round_play_arrow_24
                    ),
                    contentDescription = null
                )
            }
            if (isStarted) {
                AnimatedButton(
                    onClick = { if (isEnded) reset(true) else addMinute() },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isEnded) R.drawable.round_stop_24
                            else R.drawable.round_exposure_plus_1_24
                        ),
                        contentDescription = null
                    )
                }
            } else {
                TextButton(
                    onClick = { showSavedTimerSheet = true },
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .padding(8.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_bookmark_36),
                        contentDescription = null
                    )
                }
            }
        }
    }


    if (showSavedTimerSheet) {
        @OptIn(ExperimentalMaterial3Api::class)
        FloatingBottomSheet({ showSavedTimerSheet = false }) {
            val timers = remember { mutableStateListOf<SavedTimer>() }
            LaunchedEffect(savedTimers) {
                if (timers.toList() != savedTimers) {
                    timers.clear()
                    timers.addAll(savedTimers)
                }
            }
            var trashCanBounds by remember { mutableStateOf<Rect?>(null) }
            var isOverTrash by remember { mutableStateOf(false) }

            val state = rememberReorderableLazyGridState(
                onMove = { from, to ->
                    timers.apply {
                        if (from.index !in indices || to.index !in indices) return@apply
                        add(to.index, removeAt(from.index))
                    }
                },
                onDragEnd = { from, to ->
                    if (isOverTrash) removeSaved(from)
                    else if (from != to) moveSaved(from, to)
                    isOverTrash = false
                }
            )

            val nestedScrollConnection = remember {
                object : NestedScrollConnection {
                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset {
                        return if (state.draggingItemKey != null) {
                            Offset(0f, available.y)
                        } else {
                            Offset.Zero
                        }
                    }
                }
            }

            Box(Modifier.fillMaxWidth()) {
                if (timers.isEmpty()) {
                    Text(
                        text = "No saved timers\n\nPress the button to save the current timer (except 00:00:00)",
                        modifier = Modifier.padding(bottom = (80 + 12 + 12).dp),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = state.gridState,
                    modifier = Modifier
                        .nestedScroll(nestedScrollConnection)
                        .reorderable(state),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        start = 12.dp,
                        end = 12.dp,
                        bottom = (80 + 12 + 12).dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(timers, key = { it.id }) { item ->
                        val isDragging = state.draggingItemKey == item.id
                        TimerItem(
                            timer = item,
                            isDragging = isDragging,
                            modifier = Modifier
                                .clickable {
                                    textChange(item)
                                    startResume()
                                    showSavedTimerSheet = false
                                }
                                .zIndex(if (isDragging) 10f else 1f)
                                .graphicsLayer {
                                    translationX =
                                        if (isDragging) state.draggingItemLeft else 0f
                                    translationY = if (isDragging) state.draggingItemTop else 0f
                                    alpha = if (isDragging) 0.9f else 1f
                                    scaleX = if (isDragging && isOverTrash) 0.8f else 1f
                                    scaleY = if (isDragging && isOverTrash) 0.8f else 1f
                                }
                                .onGloballyPositioned { positions ->
                                    if (isDragging) {
                                        val itemBounds = positions.boundsInWindow()
                                        isOverTrash =
                                            trashCanBounds?.contains(itemBounds.center) == true
                                    }
                                }
                                .then(if (isDragging) Modifier else Modifier.animateItem())
                                .detectReorderAfterLongPress(state)
                        )
                    }
                }

                if (state.draggingItemKey != null) {
                    Surface(
                        modifier = Modifier
                            .padding(if (isOverTrash) 8.dp else 12.dp)
                            .size(if (isOverTrash) 90.dp else 80.dp)
                            .align(Alignment.BottomCenter)
                            .onGloballyPositioned { positions ->
                                trashCanBounds = positions.boundsInWindow()
                            },
                        shape = CircleShape,
                        color = if (isOverTrash) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer,
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.round_do_not_disturb_24),
                                contentDescription = null,
                                tint = if (isOverTrash) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                } else {
                    AnimatedButton(
                        onClick = { addSaved() },
                        modifier = Modifier
                            .padding(12.dp)
                            .size(80.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.round_add_24),
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NumberPad(
    windowHeight: Dp,
    isStarted: Boolean,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit
) {
    val maxHeight = remember(windowHeight) { min(windowHeight.value.toInt() - 460, 380) }
    val standardButtonHeight = remember(windowHeight) { maxHeight / 19 * 5 }
    val smallButtonHeight = remember(windowHeight) { maxHeight / 19 * 4 }
    val buttonWidth = remember(windowHeight) { max(standardButtonHeight, 70) }
    val numberStyle = remember(windowHeight) {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize =
                when {
                    windowHeight < 720.dp -> 16.sp
                    windowHeight < 750.dp -> 26.sp
                    else -> 36.sp
                }
        )
    }

    val heightAnimation by animateIntAsState(
        targetValue = if (isStarted) 0 else maxHeight,
        animationSpec = keyframes { durationMillis = 300 },
    )

    Column(Modifier.height(heightAnimation.dp)) {
        if (heightAnimation > 0) {
            val numberButton = Modifier
                .width(buttonWidth.dp)
                .height(standardButtonHeight.dp)
                .padding(4.dp)
            val smallNumberButtonModifier = Modifier
                .width(buttonWidth.dp)
                .height(smallButtonHeight.dp)
                .padding(4.dp)

            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('1')
                    }
                ) {
                    Text(
                        text = "1",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('2')
                    }
                ) {
                    Text(
                        text = "2",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('3')
                    }
                ) {
                    Text(
                        text = "3",
                        style = numberStyle
                    )
                }

            }
            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('4')
                    }
                ) {
                    Text(
                        text = "4",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('5')
                    }
                ) {
                    Text(
                        text = "5",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('6')
                    }
                ) {
                    Text(
                        text = "6",
                        style = numberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('7')
                    }
                ) {
                    Text(
                        text = "7",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('8')
                    }
                ) {
                    Text(
                        text = "8",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = numberButton,
                    onClick = {
                        textAppend('9')
                    }
                ) {
                    Text(
                        text = "9",
                        style = numberStyle
                    )
                }
            }
            Row {
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textBackspace()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_backspace_24),
                        contentDescription = null
                    )
                }
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textAppend('0')
                    }
                ) {
                    Text(
                        text = "0",
                        style = numberStyle
                    )
                }
                AnimatedButton(
                    modifier = smallNumberButtonModifier,
                    onClick = {
                        textNextField()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_skip_next_24),
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
fun TimerItem(
    timer: SavedTimer,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    val elevation by animateIntAsState(if (isDragging) 8 else 2)
//TODO Make adaptive timer item
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = elevation.dp
    ) {
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier
                .padding(12.dp)
                .fillMaxHeight()
                .aspectRatio(1f),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 6.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 12.dp
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = timer.words,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = timer.chars.concatToString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview
@Composable
fun TimerScreenPreview() {
    AppTheme(2) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Text("Settings")
                    },
                    actions = {
                        ExpandDropdownMenu {}
                    }
                )
            },
            bottomBar = {
                val bottomAppBarItems = remember {
                    listOf(
                        PageData(
                            Page.Alarm,
                            "Alarm",
                            R.drawable.alarm_24dp_e3e3e3_fill0_wght400_grad0_opsz24
                        ),
                        PageData(
                            Page.Timer,
                            "Timer",
                            R.drawable.hourglass_empty_24dp_e3e3e3_fill0_wght500_grad0_opsz24
                        ),
                        PageData(
                            Page.Stopwatch,
                            "Stopwatch",
                            R.drawable.timer_24dp_e3e3e3_fill0_wght500_grad0_opsz24
                        ),
                        PageData(
                            Page.WorldClock,
                            "World Clock",
                            R.drawable.globe_24dp_e3e3e3_fill0_wght500_grad0_opsz24
                        )
                    )
                }

                FloatingBottomBar {
                    bottomAppBarItems.forEach { i ->
                        FloatingNavigationBarItem(
                            currentPage = 0,
                            pageOrdinal = i.page.ordinal,
                            title = i.title,
                            idResource = i.idResource,
                        ) {}
                    }
                }
            },
        ) { innerPadding ->
            FloatingPage(innerPadding) {
                TimerScreenContent(
                    elapsedTime = 0L,
                    isStarted = false,
                    isRunning = false,
                    isEnded = false,
                    totalTime = 0L,
                    startResume = {},
                    pause = {},
                    reset = {},
                    addMinute = {},
                    savedTimers = emptyList(),
                    moveSaved = { _, _ -> },
                    addSaved = {},
                    removeSaved = { _ -> },
                    timerChars = "00:00:00".toCharArray(),
                    charIndex = 3,
                    textAppend = {},
                    textBackspace = {},
                    textNextField = {},
                    textChange = {},
                    changePomodoroMode = {},
                )
            }
        }
    }
}