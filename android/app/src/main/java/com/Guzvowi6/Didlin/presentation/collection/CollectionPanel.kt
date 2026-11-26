package com.Guzvowi6.Didlin.presentation.collection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.Guzvowi6.Didlin.core.theme.GoldSurge
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.ProgressTrack
import com.Guzvowi6.Didlin.core.ui.SectionHeader
import com.Guzvowi6.Didlin.core.ui.StampBadge
import com.Guzvowi6.Didlin.core.ui.formatCount

@Composable
fun CollectionPanel(onMenu: () -> Unit) {
    val model: CollectionViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.refresh()
    }

    val selected = state.stamps.firstOrNull { it.id == state.selectedId }

    AppBackdrop(
        overlay = listOf(Color(0xCC0B1222), Color(0xEB070F1C)),
        blobs = listOf(Blob(GoldSurge.copy(alpha = 0.12f), 0.22f, 0.3f, 280.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SectionHeader(
                title = stringResource(R.string.title_collection),
                menuLabel = stringResource(R.string.cta_menu),
                onMenu = onMenu,
                trailing = {
                    Text(
                        text = stringResource(
                            R.string.menu_fraction,
                            state.unlockedCount,
                            state.total
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MintSecondary
                    )
                }
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                ProgressTrack(
                    progress = if (state.total == 0) {
                        0f
                    } else {
                        state.unlockedCount.toFloat() / state.total.toFloat()
                    },
                    accent = MintSecondary
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.stamps, key = { it.id }) { stamp ->
                    StampBadge(
                        title = if (stamp.unlocked) {
                            stringResource(stamp.titleRes)
                        } else {
                            stringResource(R.string.collection_locked_title)
                        },
                        unlocked = stamp.unlocked,
                        selected = stamp.id == state.selectedId,
                        stateLabel = if (stamp.unlocked) {
                            stringResource(R.string.state_stamp_unlocked)
                        } else {
                            stringResource(
                                R.string.state_stamp_locked,
                                stamp.progress,
                                stamp.target
                            )
                        },
                        onClick = { model.select(stamp.id) }
                    )
                }
            }

            AnimatedVisibility(
                visible = selected != null,
                enter = expandVertically(tween(220)),
                exit = shrinkVertically(tween(180))
            ) {
                val detail = selected
                if (detail != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(NavyElevated.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
                            .border(1.dp, MintSecondary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = stringResource(detail.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(detail.conditionRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                ProgressTrack(
                                    progress = detail.progress.toFloat() /
                                        detail.target.coerceAtLeast(1).toFloat(),
                                    accent = GoldSurge,
                                    height = 6.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    R.string.menu_fraction,
                                    detail.progress.coerceAtMost(detail.target),
                                    detail.target
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldSurge
                            )
                        }
                    }
                }
            }

            if (state.unlockedCount == 0) {
                Text(
                    text = stringResource(R.string.collection_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
