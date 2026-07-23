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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat.getString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.ScreenPreview
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.util.TimeF
import kotlinx.coroutines.launch
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable
import java.math.RoundingMode
import kotlin.math.max
import kotlin.math.min

@Composable
fun TimerScreen(isPortrait: Boolean, timer: TimerViewModel) {
    val elapsedTime by timer.elapsedTime.collectAsStateWithLifecycle(0)
    val isStarted by timer.isStarted.collectAsStateWithLifecycle(false)
    val isRunning by timer.isRunning.collectAsStateWithLifecycle(false)
    val isEnded by timer.isEnded.collectAsStateWithLifecycle(false)
    val totalTime by timer.totalTime.collectAsStateWithLifecycle(0)

    val savedTimers by timer.savedTimers.collectAsStateWithLifecycle()
    val timerChars by timer.timerChars.collectAsStateWithLifecycle()
    val charIndex by timer.charIndex.collectAsStateWithLifecycle(0)

    val context = LocalContext.current

    val startResume = remember(timer) {
        { timer.startResume() }
    }
    val pause = remember(timer) {
        { timer.pause() }
    }
    val reset = remember(timer) {
        { isStop: Boolean -> timer.reset(isStop) }
    }
    val addMinute = remember(timer) {
        { timer.addMinute() }
    }
    val moveSaved = remember(timer) {
        { from: Int, to: Int -> timer.moveSavedTimer(from, to) }
    }
    val addSaved = remember(timer, context, timerChars) {
        {
            if (timerChars.concatToString() != TimerViewModel.DEFAULT_TIMER_CHARS) {
                timer.addSavedTimer()
            } else {
                Toast.makeText(context, getString(context, R.string.enter_time), Toast.LENGTH_LONG)
                    .show()
            }
        }
    }
    val removeSaved = remember(timer) {
        { index: Int -> timer.removeSavedTimer(index) }
    }
    val textAppend = remember(timer) {
        { char: Char -> timer.textAppend(char) }
    }
    val textBackspace = remember(timer) {
        { timer.textBackspace() }
    }
    val textNextField = remember(timer) {
        { timer.textNextField() }
    }
    val textChange = remember(timer) {
        { savedTimer: SavedTimer -> timer.textChange(savedTimer.chars) }
    }
    val changePomodoroMode = remember(context) {
        {
            Toast.makeText(
                context,
                getString(
                    context, R.string.pomodoro_timer_not_available
                ), Toast.LENGTH_LONG
            ).show()
        }
    }

    TimerScreenContent(
        isPortrait = isPortrait,
        isStarted = isStarted,
        isRunning = isRunning,
        elapsedTime = elapsedTime,
        isEnded = isEnded,
        totalTime = totalTime,
        startResume = startResume,
        pause = pause,
        reset = reset,
        addMinute = addMinute,
        savedTimers = savedTimers,
        moveSaved = moveSaved,
        addSaved = addSaved,
        removeSaved = removeSaved,
        timerChars = timerChars,
        charIndex = charIndex,
        textAppend = textAppend,
        textBackspace = textBackspace,
        textNextField = textNextField,
        textChange = textChange,
        changePomodoroMode = changePomodoroMode
    )
}

@Composable
fun TimerScreenContent(
    isPortrait: Boolean,
    isStarted: Boolean,
    isRunning: Boolean,
    elapsedTime: Long,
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
    val timerText = remember(timerChars, elapsedTime, isStarted) {
        if (isStarted) TimeF(elapsedTime).toTimerSeconds()
        else timerChars.concatToString()
    }
    val isTimerDefined = remember(timerChars, isStarted, isEnded) {
        timerText != TimerViewModel.DEFAULT_TIMER_CHARS || (isStarted && !isEnded)
    }

    val timerMainContentModifier = Modifier
        .padding(18.dp)
        .clickable {
            if (isEnded) reset(false)
            else if (isRunning) pause()
            else startResume()
        }
        .background(
            color =
                if (isEnded) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp)
        )

    var showSavedTimersSheet by remember { mutableStateOf(false) }

    if (isPortrait) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TimerMainContent(
                isPortrait = true,
                modifier = timerMainContentModifier
                    .fillMaxWidth()
                    .weight(1f),
                isStarted = isStarted,
                isRunning = isRunning,
                elapsedTime = elapsedTime,
                isEnded = isEnded,
                totalTime = totalTime,
                timerText = timerText,
                charIndex = charIndex
            )
            NumberPad(
                isPortrait = true,
                isStarted = isStarted,
                textAppend = { char -> textAppend(char) },
                textBackspace = textBackspace,
                textNextField = textNextField
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                TimerControlPad(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp),
                    isStarted = isStarted,
                    isRunning = isRunning,
                    isEnded = isEnded,
                    startResume = startResume,
                    pause = pause,
                    reset = reset,
                    addMinute = addMinute,
                    isTimerDefined = isTimerDefined,
                    showSavedTimerSheet = { showSavedTimersSheet = true },
                    changePomodoroMode = changePomodoroMode
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                TimerControlPad(
                    modifier = Modifier
                        .weight(1f)
                        .width(100.dp),
                    isStarted = isStarted,
                    isRunning = isRunning,
                    isEnded = isEnded,
                    startResume = startResume,
                    pause = pause,
                    reset = reset,
                    addMinute = addMinute,
                    isTimerDefined = isTimerDefined,
                    showSavedTimerSheet = { showSavedTimersSheet = true },
                    changePomodoroMode = changePomodoroMode
                )
            }
            NumberPad(
                isPortrait = false,
                isStarted = isStarted,
                textAppend = { char -> textAppend(char) },
                textBackspace = textBackspace,
                textNextField = textNextField
            )
            TimerMainContent(
                isPortrait = false,
                modifier = timerMainContentModifier
                    .fillMaxHeight()
                    .weight(1f),
                isStarted = isStarted,
                isRunning = isRunning,
                elapsedTime = elapsedTime,
                isEnded = isEnded,
                totalTime = totalTime,
                timerText = timerText,
                charIndex = charIndex
            )
        }
    }

    if (showSavedTimersSheet) {
        SavedTimersBottomSheet(
            isPortrait = isPortrait,
            savedTimers = savedTimers,
            moveSaved = moveSaved,
            addSaved = addSaved,
            removeSaved = removeSaved,
            selectSaved = { timer ->
                textChange(timer)
                startResume()
            },
            onDismissRequest = { showSavedTimersSheet = false }
        )
    }
}

@Composable
fun TimerMainContent(
    isPortrait: Boolean,
    modifier: Modifier,
    isStarted: Boolean,
    isRunning: Boolean,
    elapsedTime: Long,
    isEnded: Boolean,
    totalTime: Long,
    timerText: String,
    charIndex: Int
) {
    val timerTextTotalTime = remember(totalTime) {
        TimeF(totalTime).toTimerWords()
    }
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
    val spacerPositionAnimation by animateFloatAsState(
        targetValue = charIndex.toFloat(),
        animationSpec = tween(200)
    )
    val circularProgressAnimation by animateFloatAsState(
        targetValue =
            if (isStarted && isPortrait) elapsedTime.toBigDecimal()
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

    val monospaceStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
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

        val density = LocalDensity.current
        val calculatedFontSize = remember(density, maxWidth, timerText.length) {
            val containerWidthInSp = with(density) { maxWidth.toSp() }
            (containerWidthInSp.value / (timerText.length * 0.6f)).sp
        }
        val calculatedPanelSize = remember(density, maxWidth, timerText.length) {
            maxWidth / timerText.length
        }

        if (isPortrait) {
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
        }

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
                    Modifier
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
}

@Composable
fun TimerControlPad(
    modifier: Modifier,
    isStarted: Boolean,
    isRunning: Boolean,
    isEnded: Boolean,
    startResume: () -> Unit,
    pause: () -> Unit,
    reset: (Boolean) -> Unit,
    addMinute: () -> Unit,
    isTimerDefined: Boolean,
    showSavedTimerSheet: () -> Unit,
    changePomodoroMode: () -> Unit
) {
    val playButtonCornerAnimation by animateIntAsState(
        targetValue = if (isStarted && isRunning) 99 else 18,
        animationSpec = tween(200)
    )
    val playButtonAlphaAnimation by animateFloatAsState(
        targetValue = if (isEnded) 0f else 1f,
        animationSpec = tween(200)
    )

    if (isStarted) {
        AnimatedButton(
            onClick = {
                if (isRunning) reset(false) else reset(true)
            },
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .padding(8.dp),
        ) {
            Icon(
                painter = painterResource(
                    if (isRunning) R.drawable.round_refresh_24
                    else R.drawable.round_stop_24
                ),
                contentDescription = stringResource(
                    if (isRunning) R.string.reset
                    else R.drawable.round_stop_24
                )
            )
        }
    } else {
        TextButton(
            onClick = changePomodoroMode,
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .padding(8.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.tomato_svgrepo_com_3_36),
                contentDescription = stringResource(R.string.pomodoro_mode)
            )
        }
    }

    Button(
        onClick = if (isRunning && isStarted) pause else startResume,
        modifier = modifier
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
            contentDescription = stringResource(
                if (isRunning) R.string.pause
                else R.string.start
            )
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
                contentDescription = stringResource(
                    if (isEnded) R.string.stop
                    else R.string.add_minute
                )
            )
        }
    } else {
        TextButton(
            onClick = showSavedTimerSheet,
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .padding(8.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.round_bookmark_36),
                contentDescription = stringResource(R.string.open_saved_timers)
            )
        }
    }
}

@Composable
fun NumberPad(
    isPortrait: Boolean,
    isStarted: Boolean,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit
) {
    val localWindowInfo = LocalWindowInfo.current
    val windowHeight = remember(localWindowInfo) { localWindowInfo.containerDpSize.height }

    val maxHeight = remember(windowHeight) {
        if (isPortrait) min(windowHeight.value.toInt() - 460, 380)
        else windowHeight.value.toInt()
    }
    val standardButtonHeight = remember(windowHeight) {
        if (isPortrait) maxHeight / 19 * 5
        else maxHeight / 5
    }
    val smallButtonHeight = remember(windowHeight) {
        if (isPortrait) maxHeight / 19 * 4
        else maxHeight / 5
    }
    val buttonWidth = remember(windowHeight) {
        max(standardButtonHeight, 70)
    }
    val numberStyle = remember(windowHeight) {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize =
                if (isPortrait) {
                    when {
                        windowHeight < 720.dp -> 16.sp
                        windowHeight < 750.dp -> 26.sp
                        else -> 36.sp
                    }
                } else {
                    36.sp
                }
        )
    }

    val sizeAnimation by animateIntAsState(
        targetValue = if (isStarted) 0 else if (isPortrait) maxHeight else buttonWidth * 3,
        animationSpec = keyframes { durationMillis = 300 },
    )

    val columnModifier =
        if (isPortrait) Modifier.height(sizeAnimation.dp)
        else Modifier.width(sizeAnimation.dp)

    Column(columnModifier) {
        if (sizeAnimation > 0) {
            val numberButton = Modifier
                .width(buttonWidth.dp)
                .height(standardButtonHeight.dp)
                .padding(4.dp)
            val smallNumberButtonModifier = Modifier
                .width(buttonWidth.dp)
                .height(smallButtonHeight.dp)
                .padding(4.dp)

            Row {
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "1"
                ) { textAppend('1') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "2"
                ) { textAppend('2') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "3"
                ) { textAppend('3') }
            }
            Row {
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "4"
                ) { textAppend('4') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "5"
                ) { textAppend('5') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "6"
                ) { textAppend('6') }
            }
            Row {
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "7"
                ) { textAppend('7') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "8"
                ) { textAppend('8') }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "9"
                ) { textAppend('9') }
            }
            Row {
                NumberIconItem(
                    modifier = smallNumberButtonModifier,
                    idResource = R.drawable.round_backspace_24,
                    descriptionResource = R.string.backspace
                ) { textBackspace() }
                NumberTextItem(
                    modifier = numberButton,
                    style = numberStyle,
                    text = "0"
                ) { textAppend('0') }
                NumberIconItem(
                    modifier = smallNumberButtonModifier,
                    idResource = R.drawable.round_skip_next_24,
                    descriptionResource = R.string.next_field
                ) { textNextField() }
            }
        }
    }
}

@Composable
fun NumberTextItem(
    modifier: Modifier,
    style: TextStyle,
    text: String,
    onClick: () -> Unit
) {
    AnimatedButton(
        modifier = modifier,
        onClick = onClick
    ) {
        Text(
            text = text,
            style = style
        )
    }
}

@Composable
fun NumberIconItem(
    modifier: Modifier,
    idResource: Int,
    descriptionResource: Int,
    onClick: () -> Unit
) {
    AnimatedButton(
        modifier = modifier,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(idResource),
            contentDescription = stringResource(descriptionResource)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SavedTimersBottomSheet(
    isPortrait: Boolean,
    savedTimers: List<SavedTimer>,
    moveSaved: (Int, Int) -> Unit,
    addSaved: () -> Unit,
    removeSaved: (Int) -> Unit,
    selectSaved: (SavedTimer) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val savedTimersBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = savedTimersBottomSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.98f),
        tonalElevation = 8.dp
    ) {
        val timers = remember { mutableStateListOf<SavedTimer>() }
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
                    return if (state.draggingItemKey != null) Offset(0f, available.y)
                    else Offset.Zero
                }
            }
        }
        val launchDismiss = {
            scope.launch { savedTimersBottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!savedTimersBottomSheetState.isVisible) {
                        onDismissRequest()
                    }
                }
        }

        Column(Modifier.fillMaxWidth()) {
            Text(
                text = "Saved Timers",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp),
                style = Typography.headlineMedium
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (timers.isEmpty()) {
                    Text(
                        text = "No saved timers\n\nPress the button to save the current timer (except 00:00:00)",
                        modifier = Modifier.padding(
                            start = 24.dp,
                            top = 24.dp,
                            bottom = (80 + 12 + 12).dp,
                            end = 24.dp
                        ),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isPortrait) 2 else 4),
                    state = state.gridState,
                    modifier = Modifier
                        .nestedScroll(nestedScrollConnection)
                        .reorderable(state),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        top = 12.dp,
                        end = 12.dp,
                        bottom = (80 + 12 + 12).dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(timers, key = { it.id }) { timer ->
                        val isDragging = state.draggingItemKey == timer.id
                        TimerItem(
                            timer = timer,
                            isDragging = isDragging,
                            modifier = Modifier
                                .clickable {
                                    launchDismiss()
                                    selectSaved(timer)
                                }
                                .zIndex(if (isDragging) 10f else 1f)
                                .graphicsLayer {
                                    translationX = if (isDragging) state.draggingItemLeft else 0f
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

                val isDragging = state.draggingItemKey != null
                val sizeAnimation by animateIntAsState(if (isOverTrash) 90 else 80)
                AnimatedButton(
                    onClick = {
                        addSaved()
                        launchDismiss()
                    },
                    modifier = Modifier
                        .padding(12.dp)
                        .size(sizeAnimation.dp)
                        .align(Alignment.BottomCenter)
                        .onGloballyPositioned { positions ->
                            trashCanBounds = positions.boundsInWindow()
                        },
                    containerColor = when {
                        isDragging && isOverTrash -> MaterialTheme.colorScheme.error
                        isDragging -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = when {
                        isDragging && isOverTrash -> MaterialTheme.colorScheme.onError
                        isDragging -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                ) {
                    Icon(
                        painter = painterResource(
                            if (isDragging) R.drawable.round_do_not_disturb_24
                            else R.drawable.round_add_24
                        ),
                        contentDescription = stringResource(
                            if (isDragging) R.drawable.round_do_not_disturb_24
                            else R.string.delete_saved_timer
                        ),
                    )
                }
            }
        }

        LaunchedEffect(savedTimers) {
            if (timers.toList() != savedTimers) {
                timers.clear()
                timers.addAll(savedTimers)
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
    val elevationAnimation by animateIntAsState(if (isDragging) 8 else 2)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = elevationAnimation.dp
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
    ScreenPreview(
        title = stringResource(R.string.timer),
        page = Page.Timer
    ) {
        TimerScreenContent(
            isPortrait = true,
            isStarted = false,
            isRunning = false,
            elapsedTime = 0L,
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