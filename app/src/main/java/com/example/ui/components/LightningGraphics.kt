package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FreakyGuardShieldEmblem(
    isArmed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh

    val infiniteTransition = rememberInfiniteTransition(label = "shield_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            val glowColor = if (isArmed) primary else muted
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (isArmed) 0.34f * pulse else 0.14f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.56f,
                ),
                radius = w * 0.56f,
                center = Offset(cx, cy),
            )

            // Angular shield path
            val shieldPath = Path().apply {
                moveTo(cx, h * 0.10f)
                lineTo(w * 0.86f, h * 0.24f)
                lineTo(w * 0.80f, h * 0.62f)
                lineTo(cx, h * 0.90f)
                lineTo(w * 0.20f, h * 0.62f)
                lineTo(w * 0.14f, h * 0.24f)
                close()
            }

            val shieldBrush = if (isArmed) {
                Brush.linearGradient(
                    colors = listOf(primary.copy(alpha = 0.28f), secondary.copy(alpha = 0.14f)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(surfaceColor, surfaceColor.copy(alpha = 0.7f)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                )
            }

            drawPath(path = shieldPath, brush = shieldBrush)
            drawPath(
                path = shieldPath,
                color = if (isArmed) primary else muted.copy(alpha = 0.6f),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Central lightning bolt
            val boltPath = Path().apply {
                moveTo(cx + w * 0.08f, h * 0.24f)
                lineTo(cx - w * 0.14f, h * 0.52f)
                lineTo(cx + w * 0.01f, h * 0.52f)
                lineTo(cx - w * 0.08f, h * 0.76f)
                lineTo(cx + w * 0.16f, h * 0.46f)
                lineTo(cx + w * 0.01f, h * 0.46f)
                close()
            }
            drawPath(
                path = boltPath,
                brush = Brush.verticalGradient(
                    colors = if (isArmed) listOf(secondary, primary) else listOf(muted, muted.copy(alpha = 0.6f)),
                ),
            )
        }
    }
}

@Composable
fun LightningBackdropCanvas(
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lightning_backdrop")
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flicker",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.26f * flicker), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.25f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, h * 0.25f),
        )

        // Left jagged lightning arc
        val leftArc = Path().apply {
            moveTo(w * 0.18f, 0f)
            lineTo(w * 0.08f, h * 0.18f)
            lineTo(w * 0.22f, h * 0.23f)
            lineTo(w * 0.11f, h * 0.44f)
        }
        drawPath(
            path = leftArc,
            color = secondaryColor.copy(alpha = 0.55f * flicker),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Right jagged lightning arc
        val rightArc = Path().apply {
            moveTo(w * 0.84f, 0f)
            lineTo(w * 0.92f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.41f)
        }
        drawPath(
            path = rightArc,
            color = accentColor.copy(alpha = 0.65f * flicker),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
