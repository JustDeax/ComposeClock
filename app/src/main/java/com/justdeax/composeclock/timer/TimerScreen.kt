package com.justdeax.composeclock.timer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justdeax.composeclock.R
import com.justdeax.composeclock.data.Page
import com.justdeax.composeclock.ui.AnimatedButton
import com.justdeax.composeclock.ui.AnimatedMainButton
import com.justdeax.composeclock.ui.AppBottomSheet
import com.justdeax.composeclock.ui.AppScreenPreview
import com.justdeax.composeclock.ui.BoldTimeTextStyle
import com.justdeax.composeclock.ui.ToastManager
import com.justdeax.composeclock.ui.Typography
import com.justdeax.composeclock.ui.animateBlink
import com.justdeax.composeclock.util.AlarmVolume
import com.justdeax.composeclock.util.SoundUtil
import com.justdeax.composeclock.util.TimeF
import com.justdeax.composeclock.util.toLocalizedTimerWords
import kotlinx.coroutines.launch
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable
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
    val timerChars by timer.textField.chars.collectAsStateWithLifecycle()
    val charIndex by timer.textField.charIndex.collectAsStateWithLifecycle(TimerViewModel.INITIAL_CHAR_INDEX)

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
    val addSaved = remember(timer) {
        { timer.addSavedTimer() }
    }
    val removeSaved = remember(timer) {
        { index: Int -> timer.removeSavedTimer(index) }
    }
    val textAppend = remember(timer) {
        { char: Char -> timer.textField.append(char) }
    }
    val textBackspace = remember(timer) {
        { timer.textField.backspace() }
    }
    val textNextField = remember(timer) {
        { timer.textField.nextField() }
    }
    val textChange = remember(timer) {
        { chars: String -> timer.textField.change(chars) }
    }
    val changePomodoroMode = remember {
        { ToastManager.show(R.string.pomodoro_timer_not_available) }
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
    addSaved: () -> SavedTimerState,
    removeSaved: (Int) -> Unit,
    timerChars: CharArray,
    charIndex: Int,
    textAppend: (Char) -> Unit,
    textBackspace: () -> Unit,
    textNextField: () -> Unit,
    textChange: (String) -> Unit,
    changePomodoroMode: () -> Unit
) {
    val timerText = remember(timerChars, elapsedTime, isStarted) {
        if (isStarted) TimeF(elapsedTime).toTimerSeconds()
        else timerChars.concatToString()
    }
    val isTimerDefined = remember(timerChars, isStarted, isEnded) {
        { timerChars.concatToString() != TimerViewModel.DEFAULT_CHARS || isStarted && !isEnded }
    }
    val timerMainContentModifier = Modifier
        .padding(18.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(
            color =
                if (isEnded) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainer
        )
        .combinedClickable(
            onClick = {
                if (isEnded) reset(false)
                else if (isRunning) pause()
                else startResume()
            },
            onLongClick = {
                if (isEnded) reset(true)
                else if (isStarted) reset(false)
                else textChange(TimerViewModel.DEFAULT_CHARS)
            }
        )

    var showSavedTimersSheet by remember { mutableStateOf(false) }

    if (isPortrait) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isStarted) {
                TimerTotalTimeText(
                    modifier = Modifier.fillMaxWidth(),
                    totalTime = totalTime
                )
            }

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
                textAppend = textAppend,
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
                textAppend = textAppend,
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
            savedTimers = savedTimers,
            moveSaved = moveSaved,
            addSaved = addSaved,
            removeSaved = removeSaved,
            selectSaved = { timer ->
                textChange(timer.chars)
                startResume()
            },
            onDismissRequest = { showSavedTimersSheet = false }
        )
    }
}

@Composable
fun TimerTotalTimeText(modifier: Modifier = Modifier, totalTime: Long) {
    val context = LocalContext.current
    val timerTextTotalTime = remember(totalTime) {
        TimeF(totalTime).toLocalizedTimerWords(context)
    }
    Text(
        text = timerTextTotalTime,
        modifier = modifier.padding(top = 8.dp),
        color = MaterialTheme.colorScheme.outline,
        fontSize = 30.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
    )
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
    val spacerPositionAnimation by animateFloatAsState(
        targetValue = charIndex.toFloat(),
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val timerTextLength = remember(timerText) { timerText.length }
        val calculatedFontSize = remember(density, maxWidth, timerTextLength) {
            val containerWidthInSp = with(density) { maxWidth.toSp() }
            (containerWidthInSp.value / (timerTextLength * 0.6f)).sp
        }
        val calculatedPanelWidth = remember(density, maxWidth, timerTextLength) {
            (maxWidth / timerTextLength) - 0.5.dp
        }

        if (isPortrait) {
            val circularTargetProgress = remember(isStarted, elapsedTime, totalTime) {
                if (!isStarted || totalTime < 0L) return@remember 0f

                val rawProgress = elapsedTime.toFloat() / totalTime
                val accuracy = max(min(totalTime / 1000L, 100L).toFloat(), 1f)
                val scaled = rawProgress * accuracy + 1
                val steps = scaled.toInt().toFloat()
                steps / accuracy
            }
            val circularProgressAnimation by animateFloatAsState(
                targetValue = circularTargetProgress,
                animationSpec = tween(
                    durationMillis = 250,
                    easing = LinearEasing
                )
            )
            val circularAlphaAnimation by animateFloatAsState(
                targetValue = if (isStarted && !isEnded) 1f else 0f,
                animationSpec = tween(
                    durationMillis = 500,
                    easing = FastOutSlowInEasing
                )
            )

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
        } else if (isStarted) {
            TimerTotalTimeText(
                modifier = Modifier.align(Alignment.TopCenter),
                totalTime = totalTime
            )
        }

        Column {
            val isPaused = isStarted && !isRunning
            Text(
                text = timerText,
                modifier = Modifier.animateBlink(isPaused),
                color =
                    if (isEnded) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                fontSize = calculatedFontSize,
                style = BoldTimeTextStyle,
                maxLines = 1,
                softWrap = false
            )

            if (!isStarted) {
                Spacer(
                    Modifier
                        .padding(start = calculatedPanelWidth * spacerPositionAnimation)
                        .width(calculatedPanelWidth)
                        .height(6.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onBackground,
                            shape = RoundedCornerShape(100)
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
    isTimerDefined: () -> Boolean,
    showSavedTimerSheet: () -> Unit,
    changePomodoroMode: () -> Unit
) {
    val buttonModifier = Modifier
        .width(100.dp)
        .height(100.dp)
        .padding(8.dp)

    val additionalButtonAlphaAnimation by animateFloatAsState(
        targetValue = if (isStarted) 1f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
    )

    val functionButtonAlphaAnimation by animateFloatAsState(
        targetValue = if (isStarted) 0f else 1f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
    )

    val playButtonAlphaAnimation by animateFloatAsState(
        targetValue = if (isEnded) 0f else 1f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
    )

    if (isStarted) {
        AnimatedButton(
            onClick = {
                if (isRunning) reset(false) else reset(true)
            },
            modifier = buttonModifier.graphicsLayer { alpha = additionalButtonAlphaAnimation },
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
            modifier = buttonModifier.graphicsLayer { alpha = functionButtonAlphaAnimation },
            shape = RoundedCornerShape(18)
        ) {
            Icon(
                painter = painterResource(R.drawable.tomato_svgrepo_com_3_36),
                contentDescription = stringResource(R.string.pomodoro_mode)
            )
        }
    }

    val context = LocalContext.current
    AnimatedMainButton(
        onClick = {
            if (isTimerDefined()) {
                if (isRunning && isStarted) pause()
                else startResume()

                if (!isStarted) {
                    val alarmVolume = SoundUtil.getAlarmVolume(context)
                    if (alarmVolume == AlarmVolume.LOW)
                        ToastManager.show(R.string.alarm_volume_is_low)
                    else if (alarmVolume == AlarmVolume.MUTED)
                        ToastManager.show(R.string.alarm_volume_is_muted)
                }
            } else {
                ToastManager.show(R.string.enter_time_to_start)
            }
        },
        modifier = modifier
            .padding(8.dp)
            .graphicsLayer { alpha = playButtonAlphaAnimation },
        iconState = isRunning,
        cornerState = isStarted && isRunning,
    )

    if (isStarted) {
        AnimatedButton(
            onClick = { addMinute() },
            modifier = buttonModifier.graphicsLayer { alpha = additionalButtonAlphaAnimation }
        ) {
            Icon(
                painter = painterResource(R.drawable.round_exposure_plus_1_24),
                contentDescription = stringResource(R.string.add_minute)
            )
        }
    } else {
        TextButton(
            onClick = showSavedTimerSheet,
            modifier = buttonModifier.graphicsLayer { alpha = functionButtonAlphaAnimation },
            shape = RoundedCornerShape(18)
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
    val windowHeight = remember(localWindowInfo.containerDpSize) {
        localWindowInfo.containerDpSize.height
    }

    val maxHeight = remember(windowHeight) {
        if (isPortrait) min(windowHeight.value.toInt() - 400, 380)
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
                        windowHeight < 720.dp -> 20.sp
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
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
    )

    Column(
        if (isPortrait) Modifier.height(sizeAnimation.dp)
        else Modifier.width(sizeAnimation.dp)
    ) {
        if (sizeAnimation > 0) {
            val buttonModifier = Modifier
                .width(buttonWidth.dp)
                .height(standardButtonHeight.dp)
                .padding(4.dp)
            val smallButtonModifier = Modifier
                .width(buttonWidth.dp)
                .height(smallButtonHeight.dp)
                .padding(4.dp)

            Row {
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "1"
                ) { textAppend('1') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "2"
                ) { textAppend('2') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "3"
                ) { textAppend('3') }
            }
            Row {
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "4"
                ) { textAppend('4') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "5"
                ) { textAppend('5') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "6"
                ) { textAppend('6') }
            }
            Row {
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "7"
                ) { textAppend('7') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "8"
                ) { textAppend('8') }
                NumberTextItem(
                    modifier = buttonModifier,
                    style = numberStyle,
                    text = "9"
                ) { textAppend('9') }
            }
            Row {
                NumberIconItem(
                    modifier = smallButtonModifier,
                    idRes = R.drawable.round_backspace_24,
                    descriptionRes = R.string.backspace
                ) { textBackspace() }
                NumberTextItem(
                    modifier = smallButtonModifier,
                    style = numberStyle,
                    text = "0"
                ) { textAppend('0') }
                NumberIconItem(
                    modifier = smallButtonModifier,
                    idRes = R.drawable.round_double_arrow_24,
                    descriptionRes = R.string.next_field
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
    @DrawableRes idRes: Int,
    @StringRes descriptionRes: Int,
    onClick: () -> Unit
) {
    AnimatedButton(
        modifier = modifier,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(idRes),
            contentDescription = stringResource(descriptionRes)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SavedTimersBottomSheet(
    savedTimers: List<SavedTimer>,
    moveSaved: (Int, Int) -> Unit,
    addSaved: () -> SavedTimerState,
    removeSaved: (Int) -> Unit,
    selectSaved: (SavedTimer) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    AppBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = bottomSheetState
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
            scope.launch { bottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!bottomSheetState.isVisible) onDismissRequest()
                }
        }

        LaunchedEffect(savedTimers) {
            if (timers.toList() != savedTimers) {
                timers.clear()
                timers.addAll(savedTimers)
            }
        }

        Column(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.saved_timers),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                style = Typography.headlineMedium
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (timers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_saved_timers),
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
                    columns = GridCells.Adaptive(150.dp),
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
                        SavedTimerItem(
                            timer = timer,
                            isDragging = isDragging,
                            modifier = Modifier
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
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    launchDismiss()
                                    selectSaved(timer)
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
                        val state = addSaved()
                        if (state == SavedTimerState.DUPLICATE) {
                            ToastManager.show(R.string.duplicate)
                            launchDismiss()
                        } else if (state == SavedTimerState.ZERO_TIME) {
                            ToastManager.show(R.string.enter_time_to_save)
                            launchDismiss()
                        }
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
                            if (isDragging) R.drawable.delete_24dp_e3e3e3_fill0_wght400_grad0_opsz24
                            else R.drawable.round_add_24
                        ),
                        contentDescription = stringResource(
                            if (isDragging) R.string.add_saved_timer
                            else R.string.delete_saved_timer
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun SavedTimerItem(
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
            trackColor = MaterialTheme.colorScheme.surfaceVariant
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
                text = timer.chars,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(
    showSystemUi = true
)
@Composable
fun TimerAppScreenPreview() {
    AppScreenPreview(
        isPortrait = true,
        title = stringResource(R.string.timer),
        page = Page.Alarm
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
            addSaved = { SavedTimerState.OK },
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
