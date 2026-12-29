package com.carbonvpn.app.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carbonvpn.app.domain.model.NeonStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val NeonIdle = Color(0xFFFFD000)
internal val NeonRainbow = listOf(
    Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00),
    Color(0xFF34C759), Color(0xFF00C7BE), Color(0xFF007AFF),
    Color(0xFFAF52DE), Color(0xFFFF2D55),
)

/** haidevpn: pick the live colour, cycling the rainbow every second. */
internal fun neonCycleColor(phase: Float): Color =
    NeonRainbow[((phase * NeonRainbow.size).toInt()).coerceIn(0, NeonRainbow.lastIndex)]

/** haidevpn: true when the light-play is enabled and its shape is not Off. */
internal fun NeonStyle.allow(): Boolean = this != NeonStyle.Off

@Composable
fun BoxScope.NeonGlow(
    active: Boolean,
    glowWidth: Dp = 3.dp,
    style: NeonStyle = NeonStyle.Orbit,
) {
    val transition = rememberInfiniteTransition(label = "neon")
    val spin by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2400, easing = LinearEasing), RepeatMode.Restart),
        label = "neon-spin",
    )
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing), RepeatMode.Restart),
        label = "neon-phase",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "neon-pulse",
    )
    if (!style.allow()) return
    val glowColor = if (active) neonCycleColor(phase) else NeonIdle
    Canvas(Modifier.fillMaxSize().padding(-glowWidth)) {
        val stroke = Stroke(width = glowWidth.toPx(), cap = StrokeCap.Round)
        val r = (size.minDimension - stroke.width) / 2f
        when (style) {
            NeonStyle.Pulse -> {
                val grow = 1f + pulse * 0.5f
                val pr = r * grow
                drawOval(
                    brush = Brush.sweepGradient(listOf(glowColor.copy(alpha = 0.5f), glowColor.copy(alpha = 0.5f))),
                    topLeft = Offset(center.x - pr, center.y - pr),
                    size = Size(pr * 2, pr * 2),
                    style = Stroke(width = glowWidth.toPx() * (1.6f - pulse * 0.8f), cap = StrokeCap.Round),
                )
            }

            else -> {
                drawOval(
                    brush = Brush.sweepGradient(listOf(glowColor.copy(alpha = 0.35f), glowColor.copy(alpha = 0.35f))),
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2, r * 2),
                    style = stroke,
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(glowColor, glowColor.copy(alpha = 0.1f))),
                    startAngle = spin,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2, r * 2),
                    style = Stroke(width = glowWidth.toPx() * 1.4f, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
fun SeaWaveGraph(
    active: Boolean,
    modifier: Modifier = Modifier,
    waveCount: Int = 3,
    style: NeonStyle = NeonStyle.Orbit,
) {
    if (!style.allow()) return
    val transition = rememberInfiniteTransition(label = "sea")
    val shift by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1600, easing = LinearEasing), RepeatMode.Restart),
        label = "sea-shift",
    )
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing), RepeatMode.Restart),
        label = "sea-phase",
    )
    val base = if (active) neonCycleColor(phase) else NeonIdle
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        val amp = h * 0.28f
        for (wave in 0 until waveCount) {
            val color = when (wave) {
                0 -> base
                1 -> base.copy(alpha = 0.6f)
                else -> base.copy(alpha = 0.35f)
            }
            val offset = shift + wave * 30f
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, mid)
                val step = 4f
                var x = 0f
                while (x <= w) {
                    val y = mid + sin((x / w * 4f * PI.toFloat() * 2f) + (offset * PI.toFloat() / 180f)) * amp * (if (wave == 0) 1f else 0.7f)
                    lineTo(x, y)
                    x += step
                }
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    0f to color.copy(alpha = 0.85f),
                    0.6f to color.copy(alpha = 0.25f),
                    1f to Color.Transparent,
                ),
            )
        }
    }
}

/**
 * Neon border around a rounded-rect content (traffic cards, protocol card).
 * Idle: canary yellow; live: rainbow cycling every second.
 */
@Composable
fun NeonBorder(
    active: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    strokeWidth: Dp = 2.dp,
    style: NeonStyle = NeonStyle.Orbit,
) {
    if (!style.allow()) return
    val transition = rememberInfiniteTransition(label = "neon-border")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing), RepeatMode.Restart),
        label = "neon-border-phase",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "neon-border-pulse",
    )
    val glowColor = if (active) neonCycleColor(phase) else NeonIdle
    Canvas(modifier = modifier) {
        val r = cornerRadius.toPx()
        val w = size.width
        val h = size.height
        when (style) {
            NeonStyle.Pulse -> {
                val grow = 1f + pulse * 0.35f
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(glowColor, glowColor.copy(alpha = 0.4f))),
                    topLeft = Offset(-(grow - 1f) * w / 2f, -(grow - 1f) * h / 2f),
                    size = Size(w * grow, h * grow),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r * grow),
                    style = Stroke(width = strokeWidth.toPx() * (1.6f - pulse * 0.6f)),
                )
            }

            else -> {
                // faint base ring
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(glowColor.copy(alpha = 0.25f), glowColor.copy(alpha = 0.25f))),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r),
                    style = Stroke(width = strokeWidth.toPx()),
                )
                // rotating bright corner arc
                val t = (phase * 6.2831853f)
                val px = w / 2f + (w / 2f - r) * cos(t)
                val py = h / 2f + (h / 2f - r) * sin(t)
                drawCircle(
                    brush = Brush.radialGradient(listOf(glowColor, glowColor.copy(alpha = 0f)), center = Offset(px, py), radius = strokeWidth.toPx() * 3),
                    radius = strokeWidth.toPx() * 2f,
                    center = Offset(px, py),
                )
            }
        }
    }
}
