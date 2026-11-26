package com.Guzvowi6.Didlin.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Guzvowi6.Didlin.core.theme.NavyBorder

@Composable
fun ProgressTrack(
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 420),
        label = "track"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(NavyBorder, RoundedCornerShape(height / 2))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .background(accent, RoundedCornerShape(height / 2))
        )
    }
}
