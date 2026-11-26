package com.Guzvowi6.Didlin.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavySurface
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.HintStrip
import com.Guzvowi6.Didlin.core.ui.PrimaryButton
import com.Guzvowi6.Didlin.core.ui.RouteCanvas
import com.Guzvowi6.Didlin.core.ui.RouteTile
import com.Guzvowi6.Didlin.core.ui.SecondaryButton
import com.Guzvowi6.Didlin.core.ui.formatCount
import com.Guzvowi6.Didlin.domain.model.RelayResult
import com.Guzvowi6.Didlin.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    stage: Int,
    attempt: Int,
    onMenu: () -> Unit,
    onFinished: (RelayResult) -> Unit
) {
    val factory = remember(stage, attempt) { ServiceLocator.factoryFor(stage, attempt) }
    val model: GameViewModel = viewModel(key = "relay-" + stage + "-" + attempt, factory = factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.events.collect { result -> onFinished(result) }
    }

    DisposableEffect(Unit) {
        onDispose { model.pause() }
    }

    BackHandler(enabled = !state.paused && state.phase != GamePhase.FINISHED) {
        model.pause()
    }

    GameContent(
        state = state,
        onTile = model::onTileTap,
        onCommit = model::commit,
        onUndo = model::undoStep,
        onReset = model::resetRoute,
        onPause = model::pause,
        onResume = model::resume,
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTile: (Int) -> Unit,
    onCommit: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.misrouteTick) {
        if (state.misrouteTick > 0) {
            shake.animateTo(8f, tween(70, easing = LinearEasing))
            shake.animateTo(-8f, tween(70, easing = LinearEasing))
            shake.animateTo(4f, tween(70, easing = LinearEasing))
            shake.animateTo(0f, tween(70, easing = LinearEasing))
        }
    }
    val collapseAlpha by animateFloatAsState(
        targetValue = if (state.collapsing) 0.25f else 1f,
        animationSpec = tween(durationMillis = 600),
        label = "collapseAlpha"
    )
    val collapseScale by animateFloatAsState(
        targetValue = if (state.collapsing) 0.94f else 1f,
        animationSpec = tween(durationMillis = 600),
        label = "collapseScale"
    )

    AppBackdrop(
        overlay = listOf(
            Color(0xD60B1222),
            Color(0xB30B1222),
            Color(0xEA070F1C)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            GameHeader(state = state, onPause = onPause)
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        translationX = shake.value * density
                        alpha = collapseAlpha
                        scaleX = collapseScale
                        scaleY = collapseScale
                    },
                contentAlignment = Alignment.Center
            ) {
                BoardArea(state = state, onTile = onTile)
                HintStrip(
                    text = stringResource(R.string.game_hint),
                    dimmed = state.hintDimmed,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            StatStrip(state = state)
            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_go),
                iconRes = R.drawable.ic_play,
                enabled = state.canCommit,
                onClick = onCommit,
                height = 60.dp,
                stateLabel = if (state.canCommit) {
                    stringResource(R.string.state_go_ready)
                } else {
                    stringResource(R.string.state_go_disabled)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_undo),
                    iconRes = R.drawable.ic_undo,
                    enabled = state.canUndo,
                    onClick = onUndo,
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_reset_route),
                    iconRes = R.drawable.ic_refresh,
                    enabled = state.canUndo,
                    onClick = onReset,
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (state.paused) {
        PauseDialog(
            secondsLeft = state.secondsLeft,
            onResume = onResume,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    val district = if (state.districtRes != 0) stringResource(state.districtRes) else ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(
                NavySurface.copy(alpha = 0.78f),
                RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cta_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = district,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.game_stage_seed, state.stage, state.seed),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
        TimerArc(secondsLeft = state.secondsLeft, totalSeconds = state.totalSeconds)
    }
}

@Composable
private fun TimerArc(secondsLeft: Int, totalSeconds: Int) {
    val fraction = if (totalSeconds <= 0) 0f else secondsLeft.toFloat() / totalSeconds.toFloat()
    val arcColor = if (secondsLeft <= 15) CoralPrimary else MintSecondary
    Box(
        modifier = Modifier.size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            drawArc(
                color = NavyBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = secondsLeft.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = arcColor,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun BoardArea(state: GameUiState, onTile: (Int) -> Unit) {
    val board = state.board
    if (board == null) {
        Text(
            text = stringResource(R.string.game_dealing),
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary
        )
        return
    }
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val frame = 8.dp
        val widthBudget = min(maxWidth, 380.dp)
        val heightBudget = maxHeight - 26.dp
        val tileByWidth = ((widthBudget - frame * 2).value / board.cols).toInt().dp
        val tileByHeight = ((heightBudget - frame * 2).value / board.rows).toInt().dp
        val tile = min(tileByWidth, tileByHeight)
        val boardWidth = tile * board.cols + frame * 2
        val boardHeight = tile * board.rows + frame * 2

        Box(
            modifier = Modifier
                .size(width = boardWidth, height = boardHeight)
                .background(NavySurface.copy(alpha = 0.86f), RoundedCornerShape(18.dp))
                .border(2.dp, NavyBorder, RoundedCornerShape(18.dp))
                .padding(frame)
        ) {
            Column {
                for (row in 0 until board.rows) {
                    Row {
                        for (col in 0 until board.cols) {
                            val index = row * board.cols + col
                            RouteTile(
                                tile = board.tile(index),
                                size = tile,
                                routeIndex = state.route.indexOf(index),
                                showValues = state.showValues,
                                highContrast = state.highContrast,
                                enabled = state.interactive,
                                onTap = onTile
                            )
                        }
                    }
                }
            }
            RouteCanvas(
                route = state.route,
                cols = board.cols,
                tile = tile,
                color = CoralPrimary,
                thickness = if (state.highContrast) 7.dp else 5.dp,
                modifier = Modifier.matchParentSize()
            )
            CourierSprite(state = state, cols = board.cols, tile = tile)
        }
    }
}

@Composable
private fun CourierSprite(state: GameUiState, cols: Int, tile: Dp) {
    val headIndex = if (state.phase == GamePhase.RUNNING) {
        state.route.getOrNull(state.courierStep) ?: state.route.lastOrNull()
    } else {
        state.route.lastOrNull()
    }
    if (headIndex == null) return
    val spriteSize = tile * 0.7f
    val inset = (tile - spriteSize) / 2
    val targetX = tile * (headIndex % cols) + inset
    val targetY = tile * (headIndex / cols) + inset
    val animatedX by animateDpAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 140, easing = LinearEasing),
        label = "courierX"
    )
    val animatedY by animateDpAsState(
        targetValue = targetY,
        animationSpec = tween(durationMillis = 140, easing = LinearEasing),
        label = "courierY"
    )
    Image(
        painter = painterResource(R.drawable.sprite_1),
        contentDescription = stringResource(R.string.courier_description),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(spriteSize)
            .offset(x = animatedX, y = animatedY)
    )
}

@Composable
private fun StatStrip(state: GameUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(NavySurface.copy(alpha = 0.82f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatCell(
            label = stringResource(R.string.game_carried),
            value = formatCount(state.carried),
            accent = CoralPrimary,
            spriteRes = R.drawable.sprite_1
        )
        StatCell(
            label = stringResource(R.string.game_credits),
            value = formatCount(
                if (state.phase == GamePhase.RUNNING) state.credits else state.projectedCredits
            ),
            accent = MintSecondary,
            spriteRes = R.drawable.sprite_2
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.game_relay),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (pip in 0 until 2) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (pip < state.integrity) {
                                    MintSecondary
                                } else {
                                    CoralPrimary.copy(alpha = 0.35f)
                                },
                                RoundedCornerShape(5.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, accent: Color, spriteRes: Int) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(spriteRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}
