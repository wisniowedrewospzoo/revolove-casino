package com.Guzvowi6.Didlin.core.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.core.theme.CoralDeep
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.GoldSurge
import com.Guzvowi6.Didlin.core.theme.HubTile
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.MintTile
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.NavyShade
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.domain.model.Tile
import com.Guzvowi6.Didlin.domain.model.TileType

@Composable
fun RouteTile(
    tile: Tile,
    size: Dp,
    routeIndex: Int,
    showValues: Boolean,
    highContrast: Boolean,
    enabled: Boolean,
    onTap: (Int) -> Unit
) {
    val onRoute = routeIndex >= 0
    val baseFill = when (tile.type) {
        TileType.PLAIN -> if (tile.surge) NavyElevated.copy(alpha = 0.92f) else NavyElevated.copy(alpha = 0.92f)
        TileType.CHECKPOINT -> MintTile
        TileType.TOLL -> CoralDeep
        TileType.BLOCKED -> NavyShade.copy(alpha = 0.95f)
        TileType.DEPOT -> NavyBorder
        TileType.HUB -> HubTile
    }
    val borderColor = when {
        onRoute -> CoralPrimary
        tile.type == TileType.CHECKPOINT -> MintSecondary.copy(alpha = 0.7f)
        tile.type == TileType.TOLL -> CoralPrimary.copy(alpha = 0.6f)
        tile.type == TileType.HUB -> MintSecondary
        tile.type == TileType.DEPOT -> Color.White.copy(alpha = 0.35f)
        tile.type == TileType.PLAIN && tile.surge -> GoldSurge.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.06f)
    }
    val borderWidth = when {
        onRoute -> 2.dp
        tile.type == TileType.HUB || tile.type == TileType.DEPOT -> 2.dp
        tile.type == TileType.CHECKPOINT || tile.type == TileType.TOLL -> 1.5.dp
        else -> 1.dp
    }
    val shape = RoundedCornerShape(12.dp)
    val description = tileDescription(tile, routeIndex)
    val hubScale = if (tile.type == TileType.HUB) hubPulseScale() else 1f

    Box(
        modifier = Modifier
            .size(size)
            .padding(2.dp)
            .graphicsLayer {
                scaleX = hubScale
                scaleY = hubScale
            }
            .background(baseFill, shape)
            .then(
                if (tile.surge && tile.type == TileType.PLAIN) {
                    Modifier.background(GoldSurge.copy(alpha = 0.14f), shape)
                } else {
                    Modifier
                }
            )
            .then(
                if (onRoute) Modifier.background(CoralPrimary.copy(alpha = 0.22f), shape) else Modifier
            )
            .border(borderWidth, borderColor, shape)
            .clickable(enabled = enabled) { onTap(tile.index) }
            .semantics { stateDescription = description },
        contentAlignment = Alignment.Center
    ) {
        when (tile.type) {
            TileType.PLAIN -> {
                if (showValues) {
                    Text(
                        text = tile.tokens.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (tile.surge) GoldSurge else TextSecondary
                    )
                }
            }
            TileType.CHECKPOINT -> {
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.6f)
                )
                Text(
                    text = stringResource(R.string.rate_value, formatRate(tile.rate)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }
            TileType.TOLL -> {
                Icon(
                    painter = painterResource(R.drawable.ic_warning),
                    contentDescription = null,
                    tint = CoralPrimary,
                    modifier = Modifier.size(size * 0.3f)
                )
                Text(
                    text = stringResource(R.string.toll_cost, GameConfig.TOLL_COST),
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }
            TileType.BLOCKED -> {
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.7f)
                )
            }
            TileType.DEPOT -> {
                Image(
                    painter = painterResource(R.drawable.icon_home),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
            TileType.HUB -> {
                Icon(
                    painter = painterResource(R.drawable.ic_place),
                    contentDescription = null,
                    tint = MintSecondary,
                    modifier = Modifier.size(size * 0.44f)
                )
            }
        }
        if (highContrast) {
            val marker = markerFor(tile.type)
            if (marker != null) {
                Text(
                    text = marker,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                )
            }
        }
        if (tile.surge && tile.type == TileType.PLAIN) {
            Text(
                text = stringResource(R.string.surge_chip),
                style = MaterialTheme.typography.labelSmall,
                color = GoldSurge,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
            )
        }
        if (onRoute) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(2.dp)
                    .size(16.dp)
                    .background(CoralPrimary, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (routeIndex + 1).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun markerFor(type: TileType): String? = when (type) {
    TileType.CHECKPOINT -> stringResource(R.string.marker_kiosk)
    TileType.TOLL -> stringResource(R.string.marker_toll)
    TileType.BLOCKED -> stringResource(R.string.marker_blocked)
    TileType.HUB -> stringResource(R.string.marker_hub)
    TileType.DEPOT -> stringResource(R.string.marker_depot)
    TileType.PLAIN -> null
}

@Composable
private fun tileDescription(tile: Tile, routeIndex: Int): String {
    if (routeIndex >= 0) return stringResource(R.string.tile_desc_route, routeIndex + 1)
    return when (tile.type) {
        TileType.PLAIN ->
            if (tile.surge) {
                stringResource(R.string.tile_desc_surge, tile.tokens * GameConfig.SURGE_MULTIPLIER)
            } else {
                stringResource(R.string.tile_desc_plain, tile.tokens)
            }
        TileType.CHECKPOINT -> stringResource(R.string.tile_desc_kiosk, formatRate(tile.rate))
        TileType.TOLL -> stringResource(R.string.tile_desc_toll, GameConfig.TOLL_COST)
        TileType.BLOCKED -> stringResource(R.string.tile_desc_blocked)
        TileType.DEPOT -> stringResource(R.string.tile_desc_depot)
        TileType.HUB -> stringResource(R.string.tile_desc_hub)
    }
}

@Composable
private fun hubPulseScale(): Float {
    val transition = rememberInfiniteTransition(label = "hubPulse")
    val value by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hubScaleValue"
    )
    return value
}
