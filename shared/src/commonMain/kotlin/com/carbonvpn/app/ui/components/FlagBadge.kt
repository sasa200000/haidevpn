package com.carbonvpn.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.carbonvpn.app.ui.theme.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.carbonvpn.app.shared.resources.Res

/** Rainbow palette for the flag neon ring — cycles every second. */
internal val FlagNeonColors = listOf(
    Color(0xFFFF3B30), // red
    Color(0xFFFF9500), // orange
    Color(0xFFFFCC00), // yellow
    Color(0xFF34C759), // green
    Color(0xFF00C7BE), // teal
    Color(0xFF007AFF), // blue
    Color(0xFFAF52DE), // purple
    Color(0xFFFF2D55), // pink
)

/** Draws a thin rainbow neon ring sized to wrap a flag badge. */
@Composable
private fun NeonFlagRingBox(modifier: Modifier, padding: Dp) {
    val transition = rememberInfiniteTransition(label = "flag-neon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "flag-neon-phase",
    )
    val color = FlagNeonColors[((phase * FlagNeonColors.size).toInt()).coerceIn(0, FlagNeonColors.lastIndex)]
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        val r = (size.minDimension - stroke.width) / 2f
        drawOval(
            brush = Brush.sweepGradient(listOf(color, color.copy(alpha = 0.2f))),
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2, r * 2),
            style = stroke,
        )
    }
}

@Composable
fun FlagBadge(
    countryCode: String?,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    neon: Boolean = true,
) {
    val code = countryCode?.uppercase()
    val assetName = code?.lowercase()

    var bytes by remember(assetName) { mutableStateOf<ByteArray?>(null) }
    LaunchedEffect(assetName) {
        bytes = if (assetName == null) null
        else runCatching { Res.readBytes("files/flags/$assetName.svg") }.getOrNull()
    }

    val shape = RoundedCornerShape(6.dp)
    val flagBytes = bytes
    val platformContext = LocalPlatformContext.current
    val hasFlag = flagBytes != null || code != null

    Box(modifier, contentAlignment = Alignment.Center) {
        // Neon ring around the flag, colour cycles every second (only when a country is shown)
        if (neon && hasFlag) {
            NeonFlagRingBox(
                modifier = Modifier
                    .size(width = size * 1.4f + 4.dp, height = size + 4.dp),
                padding = 2.dp,
            )
        }
        when {
            flagBytes != null -> AsyncImage(
                model = remember(flagBytes) {
                    ImageRequest.Builder(platformContext).data(flagBytes).build()
                },
                contentDescription = code,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = size * 1.4f, height = size)
                    .clip(shape),
            )
            code != null -> CodeBadge(code, Modifier, size, shape)
            else -> CodeBadge("··", Modifier, size, shape)
        }
    }
}

@Composable
private fun CodeBadge(
    text: String,
    modifier: Modifier,
    size: Dp,
    shape: androidx.compose.ui.graphics.Shape,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = shape,
        modifier = modifier.size(width = size * 1.4f, height = size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
