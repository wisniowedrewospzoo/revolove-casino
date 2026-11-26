package com.Guzvowi6.Didlin.presentation.tutorial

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.PrimaryButton
import com.Guzvowi6.Didlin.core.ui.RouteTile
import com.Guzvowi6.Didlin.core.ui.SecondaryButton
import com.Guzvowi6.Didlin.core.ui.SectionHeader
import com.Guzvowi6.Didlin.data.sample.SampleData
import com.Guzvowi6.Didlin.domain.model.Tile
import com.Guzvowi6.Didlin.domain.model.TileType

@Composable
fun TutorialPanel(onMenu: () -> Unit) {
    val model: TutorialViewModel = viewModel(factory = ServiceLocator.factory)
    val step by model.step.collectAsStateWithLifecycle()
    val steps = SampleData.tutorialSteps
    val safeStep = step.coerceIn(0, steps.size - 1)

    AppBackdrop(
        overlay = listOf(Color(0xCC0B1222), Color(0xEB070F1C)),
        blobs = listOf(Blob(CoralPrimary.copy(alpha = 0.14f), 0.76f, 0.28f, 280.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SectionHeader(
                title = stringResource(R.string.title_tutorial),
                menuLabel = stringResource(R.string.cta_menu),
                onMenu = {
                    model.markSeen()
                    onMenu()
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MiniBoard(step = safeStep)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(steps[safeStep].first),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(steps[safeStep].second),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                for (position in steps.indices) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(8.dp)
                            .background(
                                if (position == safeStep) CoralPrimary else NavyBorder,
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (safeStep > 0) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_back),
                        onClick = model::back,
                        accent = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                PrimaryButton(
                    text = if (safeStep == TutorialViewModel.LAST_STEP) {
                        stringResource(R.string.cta_got_it)
                    } else {
                        stringResource(R.string.cta_next)
                    },
                    onClick = {
                        if (safeStep == TutorialViewModel.LAST_STEP) {
                            model.markSeen()
                            onMenu()
                        } else {
                            model.next()
                        }
                    },
                    height = 56.dp,
                    modifier = Modifier.weight(2f)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun MiniBoard(step: Int) {
    val tiles = miniTiles(step)
    val route = miniRoute(step)
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(NavyElevated.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .border(1.dp, MintSecondary.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column {
            for (row in 0 until 3) {
                Row {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        RouteTile(
                            tile = tiles[index],
                            size = 58.dp,
                            routeIndex = route.indexOf(index),
                            showValues = true,
                            highContrast = false,
                            enabled = false,
                            onTap = {}
                        )
                    }
                }
            }
        }
    }
}

private fun miniTiles(step: Int): List<Tile> {
    val types = when (step) {
        0 -> listOf(
            TileType.HUB, TileType.PLAIN, TileType.PLAIN,
            TileType.PLAIN, TileType.PLAIN, TileType.PLAIN,
            TileType.PLAIN, TileType.DEPOT, TileType.PLAIN
        )
        1 -> listOf(
            TileType.HUB, TileType.PLAIN, TileType.PLAIN,
            TileType.PLAIN, TileType.CHECKPOINT, TileType.PLAIN,
            TileType.PLAIN, TileType.DEPOT, TileType.PLAIN
        )
        2 -> listOf(
            TileType.PLAIN, TileType.TOLL, TileType.PLAIN,
            TileType.BLOCKED, TileType.PLAIN, TileType.PLAIN,
            TileType.PLAIN, TileType.DEPOT, TileType.PLAIN
        )
        else -> listOf(
            TileType.PLAIN, TileType.HUB, TileType.PLAIN,
            TileType.PLAIN, TileType.PLAIN, TileType.PLAIN,
            TileType.PLAIN, TileType.DEPOT, TileType.PLAIN
        )
    }
    val tokens = listOf(5, 3, 8, 3, 5, 3, 8, 0, 5)
    return types.mapIndexed { index, type ->
        Tile(
            index = index,
            row = index / 3,
            col = index % 3,
            type = type,
            tokens = if (type == TileType.PLAIN) tokens[index] else 0,
            rate = if (type == TileType.CHECKPOINT) 2.5f else 0f,
            surge = type == TileType.PLAIN && index < 3
        )
    }
}

private fun miniRoute(step: Int): List<Int> = when (step) {
    0 -> listOf(7, 4)
    1 -> listOf(7, 4, 3)
    2 -> listOf(7, 4)
    else -> listOf(7, 4, 1)
}
