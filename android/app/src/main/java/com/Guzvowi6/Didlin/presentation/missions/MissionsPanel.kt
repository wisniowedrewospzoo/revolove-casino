package com.Guzvowi6.Didlin.presentation.missions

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.ProgressTrack
import com.Guzvowi6.Didlin.core.ui.SecondaryButton
import com.Guzvowi6.Didlin.core.ui.SectionHeader
import com.Guzvowi6.Didlin.core.ui.formatCount

@Composable
fun MissionsPanel(onMenu: () -> Unit) {
    val model: MissionsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.refresh()
    }

    AppBackdrop(
        overlay = listOf(Color(0xCC0B1222), Color(0xEB070F1C)),
        blobs = listOf(Blob(CoralPrimary.copy(alpha = 0.14f), 0.3f, 0.7f, 280.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SectionHeader(
                title = stringResource(R.string.title_missions),
                menuLabel = stringResource(R.string.cta_menu),
                onMenu = onMenu,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.sprite_2),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatCount(state.credits),
                            style = MaterialTheme.typography.titleMedium,
                            color = MintSecondary
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.missions.forEach { mission ->
                    MissionCard(
                        mission = mission,
                        onClaim = { model.claim(mission.id) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.missions_footer),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun MissionCard(mission: MissionView, onClaim: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .background(NavyElevated.copy(alpha = 0.85f), shape)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(mission.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(mission.descRes),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProgressTrack(
                progress = mission.progress.toFloat() / mission.target.coerceAtLeast(1).toFloat(),
                accent = if (mission.complete) CoralPrimary else MintSecondary,
                height = 6.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.menu_fraction,
                        mission.progress,
                        mission.target
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mission.complete) CoralPrimary else TextSecondary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.missions_reward, mission.reward),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSecondary
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        if (mission.claimed) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .background(MintSecondary.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                    .border(1.dp, MintSecondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.cta_claimed),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSecondary
                )
            }
        } else {
            SecondaryButton(
                text = stringResource(R.string.cta_claim),
                iconRes = R.drawable.ic_check,
                enabled = mission.complete,
                accent = CoralPrimary,
                onClick = onClaim,
                stateLabel = if (mission.complete) {
                    stringResource(R.string.state_claim_ready)
                } else {
                    stringResource(
                        R.string.state_claim_locked,
                        mission.progress,
                        mission.target
                    )
                }
            )
        }
    }
}
