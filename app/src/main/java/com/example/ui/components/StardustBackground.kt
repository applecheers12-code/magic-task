package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.TaskIconKey
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.PastelLavenderSky
import com.example.ui.theme.RainbowCoral
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowOrchid
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowPeriwinkle
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.SoftPearlCream
import com.example.ui.theme.StardustGoldBright
import com.example.ui.theme.TwilightSkyBottom
import com.example.ui.theme.TwilightSkyTop
import com.example.ui.theme.VividRainbowGradient
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarMote(val xFrac: Float, val yFrac: Float, val sizeDp: Float, val phase: Float)

private val AmbientStardustMotes = listOf(
    StarMote(0.08f, 0.10f, 7f, 0.0f),
    StarMote(0.22f, 0.18f, 5f, 1.1f),
    StarMote(0.86f, 0.12f, 8f, 2.0f),
    StarMote(0.92f, 0.26f, 5.5f, 0.7f),
    StarMote(0.14f, 0.34f, 6f, 2.8f),
    StarMote(0.76f, 0.31f, 5f, 1.7f),
    StarMote(0.06f, 0.62f, 6f, 3.4f),
    StarMote(0.93f, 0.58f, 7f, 4.1f),
    StarMote(0.18f, 0.84f, 5f, 2.2f),
    StarMote(0.84f, 0.80f, 6f, 5.0f),
)

@Composable
fun StardustSkyBackground(
    bedtimeMode: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val topColor by animateColorAsState(
        targetValue = if (bedtimeMode) TwilightSkyTop else PastelLavenderSky,
        animationSpec = tween(700),
        label = "sky_top",
    )
    val bottomColor by animateColorAsState(
        targetValue = if (bedtimeMode) TwilightSkyBottom else SoftPearlCream,
        animationSpec = tween(700),
        label = "sky_bottom",
    )

    val infinite = rememberInfiniteTransition(label = "stardust_twinkle")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinkle_phase",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, bottomColor))),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            AmbientStardustMotes.forEach { mote ->
                val alpha = (0.30f + 0.55f * ((sin(phase + mote.phase) + 1f) / 2f))
                    .coerceIn(0.15f, 0.95f)
                val starColor = if (bedtimeMode) {
                    StardustGoldBright.copy(alpha = alpha)
                } else {
                    StardustGoldBright.copy(alpha = alpha * 0.85f)
                }
                drawFourPointStar(
                    center = Offset(w * mote.xFrac, h * mote.yFrac),
                    radius = mote.sizeDp.dp.toPx(),
                    color = starColor,
                )
            }
        }
        content()
    }
}

@Composable
fun StardustBurstOverlay(
    triggerId: Long?,
    modifier: Modifier = Modifier,
) {
    if (triggerId == null) return
    val progress = remember(triggerId) { Animatable(0f) }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        )
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.34f
            val maxRadius = size.minDimension * 0.45f
            val p = progress.value
            val alpha = (1f - p).coerceIn(0f, 1f)

            for (i in 0 until 18) {
                val angle = (i * (2.0 * PI / 18.0)).toFloat() + p * 0.4f
                val dist = maxRadius * (0.25f + 0.75f * p) * if (i % 2 == 0) 1f else 0.72f
                val x = cx + cos(angle) * dist
                val y = cy + sin(angle) * dist - p * 40f
                val color = VividRainbowGradient[i % VividRainbowGradient.size].copy(alpha = alpha)
                val starRadius = (8.dp.toPx() * (1f - p * 0.4f)).coerceAtLeast(3f)
                drawFourPointStar(
                    center = Offset(x, y),
                    radius = starRadius,
                    color = color,
                )
            }
        }
    }
}

fun taskIconVector(iconKey: TaskIconKey): ImageVector = when (iconKey) {
    TaskIconKey.SPELLING -> Icons.Rounded.Spellcheck
    TaskIconKey.BOOK -> Icons.AutoMirrored.Rounded.MenuBook
    TaskIconKey.PENCIL -> Icons.Rounded.Edit
    TaskIconKey.PIANO -> Icons.Rounded.MusicNote
    TaskIconKey.ENGLISH -> Icons.Rounded.AutoStories
    TaskIconKey.MATH -> Icons.Rounded.Calculate
    TaskIconKey.STAR -> Icons.Rounded.AutoAwesome
    TaskIconKey.HEART -> Icons.Rounded.Favorite
}

fun taskIconPastelColor(iconKey: TaskIconKey): Color = when (iconKey) {
    TaskIconKey.SPELLING -> RainbowOrchid
    TaskIconKey.BOOK -> RainbowMint
    TaskIconKey.PENCIL -> RainbowPeach
    TaskIconKey.PIANO -> RainbowCoral
    TaskIconKey.ENGLISH -> RainbowSky
    TaskIconKey.MATH -> RainbowPeriwinkle
    TaskIconKey.STAR -> RainbowSun
    TaskIconKey.HEART -> RainbowCoral
}

@Composable
fun TaskIconBadge(
    iconKey: TaskIconKey,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(taskIconPastelColor(iconKey).copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = taskIconVector(iconKey),
            contentDescription = iconKey.label,
            tint = DeepIndigoInk,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}
