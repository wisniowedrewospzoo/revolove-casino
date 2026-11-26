package com.Guzvowi6.Didlin.presentation.levelmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.Guzvowi6.Didlin.core.theme.NavyShade
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.ProgressTrack
import com.Guzvowi6.Didlin.core.ui.SectionHeader
import com.Guzvowi6.Didlin.core.ui.formatCount

@Composable
fun LevelMapPanel(
    onMenu: () -> Unit,
    onStage: (Int) -> Unit
) {
    val model: LevelMapViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.refresh()
    }

    AppBackdrop(
        overlay = listOf(Color(0xBD0B1222), Color(0xE6070F1C)),
        blobs = listOf(Blob(MintSecondary.copy(alpha = 0.12f), 0.5f, 0.42f, 280.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SectionHeader(
                title = stringResource(R.string.title_level_map),
                menuLabel = stringResource(R.string.cta_menu),
                onMenu = onMenu,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = GoldSurge,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                R.string.menu_fraction,
                                state.totalStars,
                                state.maxStars
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldSurge
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.nodes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { node ->
                            StageCard(
                                node = node,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                onOpen = {
                                    if (node.unlocked) onStage(node.index) else model.showLockedNotice()
                                }
                            )
                        }
                    }
                }
            }

            if (state.lockedNotice) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(CoralPrimary.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                        .border(1.dp, CoralPrimary, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.level_locked_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DistrictChip(nameRes = R.string.district_harbour, accent = MintSecondary, modifier = Modifier.weight(1f))
                DistrictChip(nameRes = R.string.district_market, accent = GoldSurge, modifier = Modifier.weight(1f))
                DistrictChip(nameRes = R.string.district_glass, accent = CoralPrimary, modifier = Modifier.weight(1f))
                DistrictChip(nameRes = R.string.district_night, accent = TextSecondary, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StageCard(
    node: StageNode,
    modifier: Modifier,
    onOpen: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val stateLabel = if (node.unlocked) {
        stringResource(R.string.state_stage_unlocked, node.index, node.stars)
    } else {
        stringResource(R.string.state_stage_locked, node.index)
    }
    Column(
        modifier = modifier
            .background(
                if (node.unlocked) NavyElevated.copy(alpha = 0.88f) else NavyShade,
                shape
            )
            .border(
                1.dp,
                if (node.unlocked) MintSecondary.copy(alpha = 0.3f) else NavyBorder,
                shape
            )
            .clickable(onClick = onOpen)
            .semantics { stateDescription = stateLabel }
            .padding(12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.level_stage_number, node.index),
                style = MaterialTheme.typography.headlineMedium,
                color = if (node.unlocked) TextPrimary else TextMuted
            )
            if (!node.unlocked) {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = stringResource(node.nameRes),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (position in 0 until 3) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = if (position < node.stars) GoldSurge else NavyBorder,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (node.unlocked && node.best > 0) {
            Text(
                text = stringResource(R.string.level_best, formatCount(node.best)),
                style = MaterialTheme.typography.labelSmall,
                color = MintSecondary
            )
        } else if (!node.unlocked) {
            Text(
                text = stringResource(R.string.level_clear_previous, node.index - 1),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        } else {
            ProgressTrack(progress = node.stars / 3f, accent = MintSecondary)
        }
    }
}

@Composable
private fun DistrictChip(nameRes: Int, accent: Color, modifier: Modifier) {
    Box(
        modifier = modifier
            .height(28.dp)
            .background(accent.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(nameRes),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            textAlign = TextAlign.Center
        )
    }
}
