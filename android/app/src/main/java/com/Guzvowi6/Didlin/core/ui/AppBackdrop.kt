package com.Guzvowi6.Didlin.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.theme.NavyDeep

data class Blob(
    val color: Color,
    val centerX: Float,
    val centerY: Float,
    val radius: Dp
)

@Composable
fun AppBackdrop(
    overlay: List<Color>,
    modifier: Modifier = Modifier,
    blobs: List<Blob> = emptyList(),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(overlay))
        )
        if (blobs.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (blob in blobs) {
                    val center = Offset(size.width * blob.centerX, size.height * blob.centerY)
                    val radius = blob.radius.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(blob.color, Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
        }
        content()
    }
}
