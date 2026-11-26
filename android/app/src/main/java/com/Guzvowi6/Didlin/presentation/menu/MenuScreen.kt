package com.Guzvowi6.Didlin.presentation.menu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.GoldSurge
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.BentoTile
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.PrimaryButton
import com.Guzvowi6.Didlin.core.ui.StatCardData
import com.Guzvowi6.Didlin.core.ui.StatCardRow
import com.Guzvowi6.Didlin.core.ui.formatCount

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevelMap: () -> Unit,
    onTutorial: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onSettings: () -> Unit
) {
    val model: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.refresh()
    }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onLevelMap = onLevelMap,
        onTutorial = onTutorial,
        onCollection = onCollection,
        onMissions = onMissions,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onLevelMap: () -> Unit,
    onTutorial: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onSettings: () -> Unit
) {
    val district = if (state.districtRes != 0) stringResource(state.districtRes) else ""
    AppBackdrop(
        overlay = listOf(
            Color(0x9E0B1222),
            Color(0xC70B1222),
            Color(0xE3070F1C)
        ),
        blobs = listOf(
            Blob(CoralPrimary.copy(alpha = 0.16f), 0.82f, 0.18f, 320.dp),
            Blob(MintSecondary.copy(alpha = 0.12f), 0.12f, 0.72f, 260.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            MenuHeader(credits = state.credits)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    label = stringResource(R.string.cta_levels),
                    value = stringResource(R.string.menu_stage_value, state.stage, state.totalStages),
                    iconRes = R.drawable.ic_levels,
                    accent = MintSecondary,
                    progress = state.stageProgress,
                    stateLabel = stringResource(R.string.state_levels, state.stage, state.totalStages),
                    onClick = onLevelMap,
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxSize()
                )
                BentoTile(
                    label = stringResource(R.string.cta_collection),
                    value = stringResource(
                        R.string.menu_fraction,
                        state.stamps,
                        state.totalStamps
                    ),
                    spriteRes = R.drawable.sprite_5,
                    spriteSize = 40.dp,
                    accent = GoldSurge,
                    stateLabel = stringResource(
                        R.string.state_collection,
                        state.stamps,
                        state.totalStamps
                    ),
                    onClick = onCollection,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    label = stringResource(R.string.cta_missions),
                    value = stringResource(
                        R.string.menu_fraction,
                        state.missionsReady,
                        state.missionsActive
                    ),
                    iconRes = R.drawable.ic_star,
                    accent = CoralPrimary,
                    stateLabel = stringResource(
                        R.string.state_missions,
                        state.missionsReady,
                        state.missionsActive
                    ),
                    onClick = onMissions,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                BentoTile(
                    label = stringResource(R.string.cta_tutorial),
                    caption = if (state.tutorialSeen) {
                        stringResource(R.string.menu_tutorial_review)
                    } else {
                        stringResource(R.string.menu_tutorial_steps)
                    },
                    iconRes = R.drawable.ic_info,
                    accent = MintSecondary,
                    onClick = onTutorial,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                BentoTile(
                    label = stringResource(R.string.cta_settings),
                    caption = stringResource(timerLabel(state)),
                    iconRes = R.drawable.ic_settings,
                    accent = GoldSurge,
                    onClick = onSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            HeroRouteBand(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp)
            )

            StatCardRow(
                cards = listOf(
                    StatCardData(
                        label = stringResource(R.string.menu_best_relay),
                        value = formatCount(state.bestRelay),
                        rawValue = state.bestRelay,
                        accent = CoralPrimary,
                        spriteRes = R.drawable.sprite_2,
                        description = stringResource(R.string.state_best, state.bestRelay)
                    ),
                    StatCardData(
                        label = stringResource(R.string.menu_stamps),
                        value = stringResource(
                            R.string.menu_fraction,
                            state.stamps,
                            state.totalStamps
                        ),
                        rawValue = state.stamps,
                        accent = MintSecondary,
                        description = stringResource(
                            R.string.state_collection,
                            state.stamps,
                            state.totalStamps
                        )
                    )
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_play),
                caption = if (district.isEmpty()) {
                    null
                } else {
                    stringResource(R.string.menu_play_caption, state.stage, district)
                },
                iconRes = R.drawable.ic_play,
                height = 132.dp,
                onClick = { onPlay(state.stage) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun MenuHeader(credits: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.app_title),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSecondary
                )
            }
        }
        Row(
            modifier = Modifier
                .height(36.dp)
                .background(NavyElevated.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                .border(1.dp, MintSecondary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = formatCount(credits),
                style = MaterialTheme.typography.titleMedium,
                color = MintSecondary
            )
        }
    }
}

@Composable
private fun HeroRouteBand(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "heroBand")
    val dashPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroDash"
    )
    val travel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroTravel"
    )

    BoxWithConstraints(modifier = modifier) {
        val bandWidth = maxWidth
        val bandHeight = maxHeight
        val nodes = listOf(
            0.06f to 0.78f,
            0.24f to 0.44f,
            0.42f to 0.68f,
            0.60f to 0.30f,
            0.78f to 0.62f,
            0.95f to 0.26f
        )
        val courier = pointAt(nodes, travel)
        val kiosk = nodes[3]

        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path()
            nodes.forEachIndexed { position, node ->
                val x = size.width * node.first
                val y = size.height * node.second
                if (position == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = CoralPrimary.copy(alpha = 0.85f),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f), dashPhase)
                )
            )
            nodes.forEach { node ->
                val center = Offset(size.width * node.first, size.height * node.second)
                drawCircle(
                    color = MintSecondary.copy(alpha = 0.9f),
                    radius = 7.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(34.dp)
                .offset(
                    x = offsetFor(bandWidth, kiosk.first, 34.dp),
                    y = offsetFor(bandHeight, kiosk.second, 34.dp)
                )
        )
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(52.dp)
                .offset(
                    x = offsetFor(bandWidth, courier.first, 52.dp),
                    y = offsetFor(bandHeight, courier.second, 52.dp)
                )
        )
    }
}

private fun offsetFor(span: Dp, fraction: Float, item: Dp): Dp = span * fraction - item / 2

private fun pointAt(nodes: List<Pair<Float, Float>>, travel: Float): Pair<Float, Float> {
    if (nodes.size < 2) return nodes.firstOrNull() ?: (0f to 0f)
    val segments = nodes.size - 1
    val scaled = (travel * segments).coerceIn(0f, segments.toFloat())
    val index = scaled.toInt().coerceAtMost(segments - 1)
    val local = scaled - index
    val from = nodes[index]
    val to = nodes[index + 1]
    return (from.first + (to.first - from.first) * local) to
        (from.second + (to.second - from.second) * local)
}

private fun timerLabel(state: MenuUiState): Int = when (state.timerMode) {
    com.Guzvowi6.Didlin.domain.model.TimerMode.RELAXED -> R.string.timer_relaxed
    com.Guzvowi6.Didlin.domain.model.TimerMode.STANDARD -> R.string.timer_standard
    com.Guzvowi6.Didlin.domain.model.TimerMode.EXPRESS -> R.string.timer_express
}
