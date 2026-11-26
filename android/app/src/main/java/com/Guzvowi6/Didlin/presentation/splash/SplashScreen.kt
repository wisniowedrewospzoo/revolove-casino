package com.Guzvowi6.Didlin.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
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
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val model: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by model.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val loadingState = stringResource(R.string.splash_loading)
    val transition = rememberInfiniteTransition(label = "splashDecor")
    val dashPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dashPhase"
    )
    val dotPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotPulse"
    )
    val cardGlow by transition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cardGlow"
    )

    AppBackdrop(
        overlay = listOf(
            Color(0xF20B1222),
            Color(0xE60B1222),
            Color(0xF5070F1C)
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path()
            val points = listOf(
                Offset(size.width * 0.08f, size.height * 0.78f),
                Offset(size.width * 0.30f, size.height * 0.64f),
                Offset(size.width * 0.52f, size.height * 0.72f),
                Offset(size.width * 0.74f, size.height * 0.54f),
                Offset(size.width * 0.93f, size.height * 0.62f)
            )
            points.forEachIndexed { position, point ->
                if (position == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            drawPath(
                path = path,
                color = CoralPrimary.copy(alpha = 0.7f),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 18f), dashPhase)
                )
            )
            points.forEachIndexed { position, point ->
                drawCircle(
                    color = MintSecondary.copy(
                        alpha = (dotPulse + position * 0.06f).coerceIn(0.15f, 0.9f)
                    ),
                    radius = 4.dp.toPx(),
                    center = point
                )
            }
            drawCircle(
                color = MintSecondary.copy(alpha = dotPulse * 0.5f),
                radius = 5.dp.toPx(),
                center = Offset(size.width * 0.18f, size.height * 0.24f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = CoralPrimary,
                        spotColor = CoralPrimary
                    )
                    .background(NavyElevated.copy(alpha = 0.72f), RoundedCornerShape(28.dp))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = cardGlow),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.app_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(128.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                color = CoralPrimary,
                trackColor = NavyBorder,
                modifier = Modifier
                    .width(190.dp)
                    .height(4.dp)
                    .semantics { stateDescription = loadingState }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.alpha(0.9f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.disclaimer_virtual),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
