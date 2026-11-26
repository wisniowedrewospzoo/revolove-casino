package com.Guzvowi6.Didlin.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RouteCanvas(
    route: List<Int>,
    cols: Int,
    tile: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    thickness: Dp = 5.dp
) {
    Canvas(modifier = modifier) {
        if (route.size < 2) return@Canvas
        val step = tile.toPx()
        val path = Path()
        route.forEachIndexed { position, index ->
            val x = (index % cols) * step + step / 2f
            val y = (index / cols) * step + step / 2f
            if (position == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = thickness.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
