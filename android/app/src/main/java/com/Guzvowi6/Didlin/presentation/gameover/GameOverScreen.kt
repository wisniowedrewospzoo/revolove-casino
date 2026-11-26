package com.Guzvowi6.Didlin.presentation.gameover

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.GoldSurge
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.PrimaryButton
import com.Guzvowi6.Didlin.core.ui.SecondaryButton
import com.Guzvowi6.Didlin.core.ui.StatRow
import com.Guzvowi6.Didlin.core.ui.formatCount
import com.Guzvowi6.Didlin.domain.model.RelayOutcome
import com.Guzvowi6.Didlin.domain.model.RelayResult

@Composable
fun GameOverScreen(
    result: RelayResult,
    onPlayAgain: (Int, Int) -> Unit,
    onNextStage: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val model: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        model.bind(result)
    }

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onNextStage = onNextStage,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: RelayResult,
    state: GameOverUiState,
    onPlayAgain: (Int, Int) -> Unit,
    onNextStage: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val won = result.outcome == RelayOutcome.DELIVERED
    val accent = if (won) MintSecondary else CoralPrimary
    val overlay = if (won) {
        listOf(Color(0xCC0B1222), Color(0xEB0E2A26))
    } else {
        listOf(Color(0xD10B1222), Color(0xEB2A1722))
    }
    val district = if (state.districtRes != 0) stringResource(state.districtRes) else ""
    val animatedCredits by animateIntAsState(
        targetValue = result.credits,
        animationSpec = tween(durationMillis = 620),
        label = "creditCount"
    )

    AppBackdrop(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                contentAlignment = Alignment.Center
            ) {
                if (won) {
                    WinRings()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(NavyElevated.copy(alpha = 0.88f), RoundedCornerShape(22.dp))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(outcomeTitle(result.outcome)),
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (district.isEmpty()) {
                            stringResource(R.string.result_seed_only, result.seed)
                        } else {
                            stringResource(
                                R.string.result_subtitle,
                                result.stage,
                                district,
                                result.seed
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = formatCount(animatedCredits),
                    style = MaterialTheme.typography.displayLarge,
                    color = if (won) MintSecondary else TextPrimary.copy(alpha = 0.7f),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            if (result.newBest) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(28.dp)
                        .background(CoralPrimary, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.result_new_best),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            StarsRow(stars = result.stars)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (result.tokensBanked != 0) {
                    StatRow(
                        label = stringResource(R.string.result_tokens_banked),
                        value = formatCount(result.tokensBanked),
                        accent = MintSecondary
                    )
                }
                if (result.surgeBonus != 0) {
                    StatRow(
                        label = stringResource(R.string.result_surge_bonus),
                        value = formatCount(result.surgeBonus),
                        accent = GoldSurge
                    )
                }
                if (result.tollsPaid != 0) {
                    StatRow(
                        label = stringResource(R.string.result_tolls_paid),
                        value = formatCount(-result.tollsPaid),
                        accent = CoralPrimary
                    )
                }
                if (result.overtime != 0) {
                    StatRow(
                        label = stringResource(R.string.result_overtime),
                        value = formatCount(result.overtime),
                        accent = MintSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RewardStrip(state = state)

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                iconRes = R.drawable.ic_refresh,
                onClick = { onPlayAgain(result.stage, result.attempt + 1) },
                height = 64.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.nextStage > 0) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_next_stage),
                        iconRes = R.drawable.ic_levels,
                        accent = MintSecondary,
                        onClick = { onNextStage(state.nextStage) },
                        modifier = Modifier.weight(1f)
                    )
                }
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    accent = TextPrimary,
                    onClick = onMenu,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun WinRings() {
    val transition = rememberInfiniteTransition(label = "winRings")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringWave"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (ring in 0 until 3) {
            val phase = (wave + ring * 0.33f) % 1f
            drawCircle(
                color = MintSecondary.copy(alpha = (1f - phase) * 0.35f),
                radius = 140.dp.toPx() * phase,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun StarsRow(stars: Int) {
    val starsState = stringResource(R.string.state_stars, stars)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = starsState },
        horizontalArrangement = Arrangement.Center
    ) {
        for (position in 0 until 3) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = if (position < stars) GoldSurge else NavyBorder,
                modifier = Modifier
                    .size(28.dp)
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
private fun RewardStrip(state: GameOverUiState) {
    val hasRewards = state.stampTitles.isNotEmpty() || state.missionTitles.isNotEmpty()
    if (!hasRewards) {
        Text(
            text = stringResource(R.string.result_no_stamps),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (title in state.stampTitles) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldSurge
                )
            }
        }
        state.missionTitles.forEachIndexed { position, title ->
            val pair = state.missionProgress.getOrNull(position)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MintSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (pair == null) {
                        stringResource(title)
                    } else {
                        stringResource(R.string.result_mission_progress, stringResource(title), pair.first, pair.second)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSecondary
                )
            }
        }
    }
}

private fun outcomeTitle(outcome: RelayOutcome): Int = when (outcome) {
    RelayOutcome.DELIVERED -> R.string.outcome_delivered
    RelayOutcome.EXPIRED -> R.string.outcome_expired
    RelayOutcome.COLLAPSED -> R.string.outcome_collapsed
    RelayOutcome.STALLED -> R.string.outcome_stalled
}
