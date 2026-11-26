package com.Guzvowi6.Didlin.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Guzvowi6.Didlin.core.theme.MintSecondary

@Composable
fun HintStrip(
    text: String,
    dimmed: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (dimmed) 0.45f else 1f,
        animationSpec = tween(durationMillis = 600),
        label = "hintAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(alpha)
            .background(Color.Black.copy(alpha = 0.32f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MintSecondary,
            textAlign = TextAlign.Center
        )
    }
}
