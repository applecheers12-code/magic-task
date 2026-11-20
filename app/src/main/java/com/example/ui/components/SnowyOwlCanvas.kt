package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SnowyMood
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.MoonlitLavender
import com.example.ui.theme.RainbowCoral
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowOrchid
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.StardustGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SnowyOwlCanvas(
    mood: SnowyMood,
    modifier: Modifier = Modifier,
    size: Dp = 186.dp,
    onTapSnowy: (() -> Unit)? = null,
) {
    val infinite = rememberInfiniteTransition(label = "snowy_anim")

    // Gentle vertical hover bob
    val floatOffset by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == SnowyMood.SLEEPY) 2600 else 1500,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "snowy_float",
    )

    // Wing flutter angle
    val wingFlap by infinite.animateFloat(
        initialValue = if (mood == SnowyMood.WEEKEND_PLAY || mood == SnowyMood.FED) -14f else -5f,
        targetValue = if (mood == SnowyMood.WEEKEND_PLAY || mood == SnowyMood.FED) 12f else 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    SnowyMood.WEEKEND_PLAY -> 420
                    SnowyMood.FED -> 650
                    SnowyMood.SLEEPY -> 2400
                    else -> 1100
                },
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "snowy_wings",
    )

    // Blink progress: 0f = wide open, 1f = fully closed
    val blinkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == SnowyMood.SLEEPY) 3200 else 4200,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowy_blink",
    )

    // Sparkle shimmer phase
    val sparklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowy_sparkle",
    )

    // Compute eyelid closure:
    // Sleepy mode -> slow heavy drooping eyelids (55%..100% closed, smooth sleepy blinking!)
    // Awake mode -> crisp natural blink near the end of the cycle
    val eyelidClosure = if (mood == SnowyMood.SLEEPY) {
        val wave = (sin(blinkCycle * 2f * PI.toFloat() - PI.toFloat() / 2f) + 1f) / 2f
        0.52f + 0.48f * wave
    } else {
        when {
            blinkCycle > 0.92f && blinkCycle <= 0.96f -> (blinkCycle - 0.92f) / 0.04f
            blinkCycle > 0.96f -> (1f - blinkCycle) / 0.04f
            else -> 0f
        }
    }

    val accessibilityLabel = when (mood) {
        SnowyMood.SLEEPY -> "Snowy the fairy owl is sleepy with blinking eyes"
        SnowyMood.FED -> "Snowy the fairy owl is happily fed"
        SnowyMood.WEEKEND_PLAY -> "Snowy the fairy owl is sparkling from vitamins and playtime"
        SnowyMood.FEEDING_REMINDER -> "Snowy the fairy owl needs feeding"
        SnowyMood.HUNGRY -> "Snowy the fairy owl is waiting for daily tasks"
    }

    val clickableModifier = if (onTapSnowy != null) {
        modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTapSnowy,
            )
            .semantics { contentDescription = accessibilityLabel }
    } else {
        modifier
            .size(size)
            .semantics { contentDescription = accessibilityLabel }
    }

    Canvas(modifier = clickableModifier) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.49f + floatOffset * (h / 200f)
        val unit = w / 200f

        // 1. Soft pastel rainbow arch behind Snowy
        val rainbowBands = listOf(
            RainbowCoral,
            RainbowPeach,
            RainbowSun,
            RainbowMint,
            RainbowSky,
            RainbowOrchid,
        )
        val rainbowAlpha = if (mood == SnowyMood.SLEEPY) 0.25f else 0.65f
        rainbowBands.forEachIndexed { idx, bandColor ->
            val radius = (86f - idx * 6.5f) * unit
            drawArc(
                color = bandColor.copy(alpha = rainbowAlpha),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - radius, h * 0.66f - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 6.5f * unit, cap = StrokeCap.Round),
            )
        }

        // 2. Fluffy rainbow cloud base under Snowy
        val cloudColor = if (mood == SnowyMood.SLEEPY) Color(0xFF473A7A) else Color.White
        val cloudY = h * 0.80f
        drawCircle(cloudColor.copy(alpha = 0.92f), radius = 22f * unit, center = Offset(cx - 38f * unit, cloudY))
        drawCircle(cloudColor.copy(alpha = 0.96f), radius = 26f * unit, center = Offset(cx - 14f * unit, cloudY - 5f * unit))
        drawCircle(cloudColor.copy(alpha = 0.98f), radius = 27f * unit, center = Offset(cx + 14f * unit, cloudY - 5f * unit))
        drawCircle(cloudColor.copy(alpha = 0.92f), radius = 22f * unit, center = Offset(cx + 38f * unit, cloudY))
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(cx - 52f * unit, cloudY - 6f * unit),
            size = Size(104f * unit, 26f * unit),
            cornerRadius = CornerRadius(14f * unit, 14f * unit),
        )

        // 3. Iridescent Pastel Fairy Wings (animated flutter)
        val wingBrushLeft = Brush.linearGradient(
            colors = listOf(Color(0xFFE0F2FE), Color(0xFFFCE7F3), Color(0xFFFEF3C7), Color(0xFFDDD6FE)),
            start = Offset(cx - 88f * unit, cy - 35f * unit),
            end = Offset(cx - 20f * unit, cy + 25f * unit),
        )
        val wingBrushRight = Brush.linearGradient(
            colors = listOf(Color(0xFFDDD6FE), Color(0xFFFEF3C7), Color(0xFFFCE7F3), Color(0xFFE0F2FE)),
            start = Offset(cx + 20f * unit, cy + 25f * unit),
            end = Offset(cx + 88f * unit, cy - 35f * unit),
        )
        val wingOutline = Color(0xFF8B7EC8).copy(alpha = 0.55f)

        // Left upper & lower fairy wing
        rotate(degrees = wingFlap, pivot = Offset(cx - 26f * unit, cy + 2f * unit)) {
            val leftUpper = Path().apply {
                moveTo(cx - 26f * unit, cy + 2f * unit)
                cubicTo(
                    cx - 64f * unit, cy - 42f * unit,
                    cx - 92f * unit, cy - 26f * unit,
                    cx - 72f * unit, cy + 6f * unit,
                )
                cubicTo(
                    cx - 60f * unit, cy + 16f * unit,
                    cx - 42f * unit, cy + 14f * unit,
                    cx - 26f * unit, cy + 2f * unit,
                )
                close()
            }
            drawPath(leftUpper, brush = wingBrushLeft)
            drawPath(leftUpper, color = wingOutline, style = Stroke(width = 2.2f * unit))

            val leftLower = Path().apply {
                moveTo(cx - 26f * unit, cy + 8f * unit)
                cubicTo(
                    cx - 62f * unit, cy + 10f * unit,
                    cx - 68f * unit, cy + 36f * unit,
                    cx - 42f * unit, cy + 34f * unit,
                )
                cubicTo(
                    cx - 32f * unit, cy + 32f * unit,
                    cx - 26f * unit, cy + 20f * unit,
                    cx - 26f * unit, cy + 8f * unit,
                )
                close()
            }
            drawPath(leftLower, brush = wingBrushLeft)
            drawPath(leftLower, color = wingOutline, style = Stroke(width = 2.0f * unit))
        }

        // Right upper & lower fairy wing
        rotate(degrees = -wingFlap, pivot = Offset(cx + 26f * unit, cy + 2f * unit)) {
            val rightUpper = Path().apply {
                moveTo(cx + 26f * unit, cy + 2f * unit)
                cubicTo(
                    cx + 64f * unit, cy - 42f * unit,
                    cx + 92f * unit, cy - 26f * unit,
                    cx + 72f * unit, cy + 6f * unit,
                )
                cubicTo(
                    cx + 60f * unit, cy + 16f * unit,
                    cx + 42f * unit, cy + 14f * unit,
                    cx + 26f * unit, cy + 2f * unit,
                )
                close()
            }
            drawPath(rightUpper, brush = wingBrushRight)
            drawPath(rightUpper, color = wingOutline, style = Stroke(width = 2.2f * unit))

            val rightLower = Path().apply {
                moveTo(cx + 26f * unit, cy + 8f * unit)
                cubicTo(
                    cx + 62f * unit, cy + 10f * unit,
                    cx + 68f * unit, cy + 36f * unit,
                    cx + 42f * unit, cy + 34f * unit,
                )
                cubicTo(
                    cx + 32f * unit, cy + 32f * unit,
                    cx + 26f * unit, cy + 20f * unit,
                    cx + 26f * unit, cy + 8f * unit,
                )
                close()
            }
            drawPath(rightLower, brush = wingBrushRight)
            drawPath(rightLower, color = wingOutline, style = Stroke(width = 2.0f * unit))
        }

        // 4. Snowy's Cute Feet
        val footColor = Color(0xFFF59E0B)
        drawOval(
            color = footColor,
            topLeft = Offset(cx - 21f * unit, cy + 38f * unit),
            size = Size(16f * unit, 9f * unit),
        )
        drawOval(
            color = footColor,
            topLeft = Offset(cx + 5f * unit, cy + 38f * unit),
            size = Size(16f * unit, 9f * unit),
        )

        // 5. Snowy's Plump Snowy-White Body & Ear Tufts
        val owlOutline = Color(0xFF4C3B78)
        val bodyBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F1FF)),
            startY = cy - 46f * unit,
            endY = cy + 44f * unit,
        )

        // Ear tufts
        val leftTuft = Path().apply {
            moveTo(cx - 32f * unit, cy - 26f * unit)
            lineTo(cx - 38f * unit, cy - 49f * unit)
            lineTo(cx - 14f * unit, cy - 37f * unit)
            close()
        }
        val rightTuft = Path().apply {
            moveTo(cx + 32f * unit, cy - 26f * unit)
            lineTo(cx + 38f * unit, cy - 49f * unit)
            lineTo(cx + 14f * unit, cy - 37f * unit)
            close()
        }
        drawPath(leftTuft, brush = bodyBrush)
        drawPath(rightTuft, brush = bodyBrush)
        drawPath(leftTuft, color = owlOutline, style = Stroke(width = 2.8f * unit, cap = StrokeCap.Round))
        drawPath(rightTuft, color = owlOutline, style = Stroke(width = 2.8f * unit, cap = StrokeCap.Round))

        // Main plump body oval
        drawOval(
            brush = bodyBrush,
            topLeft = Offset(cx - 42f * unit, cy - 42f * unit),
            size = Size(84f * unit, 84f * unit),
        )
        drawOval(
            color = owlOutline,
            topLeft = Offset(cx - 42f * unit, cy - 42f * unit),
            size = Size(84f * unit, 84f * unit),
            style = Stroke(width = 2.8f * unit),
        )

        // Soft snowy belly feather patch
        drawOval(
            color = Color(0xFFEDE9FE).copy(alpha = 0.65f),
            topLeft = Offset(cx - 25f * unit, cy + 4f * unit),
            size = Size(50f * unit, 32f * unit),
        )
        // Little scalloped chest feathers
        for (i in -1..1) {
            drawArc(
                color = Color(0xFFC4B5FD),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + i * 13f * unit - 6f * unit, cy + 12f * unit),
                size = Size(12f * unit, 8f * unit),
                style = Stroke(width = 2.0f * unit, cap = StrokeCap.Round),
            )
        }

        // Cute tucked snowy side feathers
        drawArc(
            color = owlOutline,
            startAngle = 100f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(cx - 41f * unit, cy - 2f * unit),
            size = Size(22f * unit, 36f * unit),
            style = Stroke(width = 2.4f * unit, cap = StrokeCap.Round),
        )
        drawArc(
            color = owlOutline,
            startAngle = -45f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(cx + 19f * unit, cy - 2f * unit),
            size = Size(22f * unit, 36f * unit),
            style = Stroke(width = 2.4f * unit, cap = StrokeCap.Round),
        )

        // Rosy fairy cheeks
        val cheekColor = if (mood == SnowyMood.FED || mood == SnowyMood.WEEKEND_PLAY) {
            Color(0xFFF472B6).copy(alpha = 0.45f)
        } else {
            Color(0xFFF9A8D4).copy(alpha = 0.35f)
        }
        drawOval(cheekColor, topLeft = Offset(cx - 32f * unit, cy - 5f * unit), size = Size(13f * unit, 8f * unit))
        drawOval(cheekColor, topLeft = Offset(cx + 19f * unit, cy - 5f * unit), size = Size(13f * unit, 8f * unit))

        // 6. Animated Eyes (wide sparkling awake OR slow sleepy blinking eyelids!)
        val leftEyeCenter = Offset(cx - 16f * unit, cy - 13f * unit)
        val rightEyeCenter = Offset(cx + 16f * unit, cy - 13f * unit)
        val eyeRadius = 11.5f * unit

        drawSnowyEye(
            center = leftEyeCenter,
            radius = eyeRadius,
            eyelidClosure = eyelidClosure,
            isSleepy = mood == SnowyMood.SLEEPY,
            owlOutline = owlOutline,
            unit = unit,
        )
        drawSnowyEye(
            center = rightEyeCenter,
            radius = eyeRadius,
            eyelidClosure = eyelidClosure,
            isSleepy = mood == SnowyMood.SLEEPY,
            owlOutline = owlOutline,
            unit = unit,
        )

        // 7. Cute golden-orange beak
        val beak = Path().apply {
            moveTo(cx - 5.5f * unit, cy - 8f * unit)
            lineTo(cx + 5.5f * unit, cy - 8f * unit)
            lineTo(cx, cy + 1f * unit)
            close()
        }
        drawPath(beak, color = Color(0xFFFB923C))
        drawPath(beak, color = owlOutline, style = Stroke(width = 2.0f * unit, cap = StrokeCap.Round))

        // 8. Mood-specific Magical Flourishes!
        when (mood) {
            SnowyMood.SLEEPY -> {
                // Crescent moon + drifting dreamy golden stars
                val moonCenter = Offset(cx + 58f * unit, cy - 48f * unit)
                drawCircle(StardustGoldBright, radius = 11f * unit, center = moonCenter)
                drawCircle(Color(0xFF281F52), radius = 9.5f * unit, center = Offset(moonCenter.x + 5f * unit, moonCenter.y - 3f * unit))

                val zDrift = ((sparklePhase / (2f * PI.toFloat())) * 16f) * unit
                drawFourPointStar(
                    center = Offset(cx - 56f * unit, cy - 44f * unit - zDrift * 0.4f),
                    radius = 7f * unit,
                    color = StardustGoldBright.copy(alpha = 0.85f),
                )
                drawFourPointStar(
                    center = Offset(cx + 42f * unit, cy - 28f * unit - zDrift * 0.5f),
                    radius = 5.5f * unit,
                    color = MoonlitLavender.copy(alpha = 0.9f),
                )
            }
            SnowyMood.FED, SnowyMood.WEEKEND_PLAY -> {
                // Celebratory orbiting golden stardust stars!
                val starColors = listOf(StardustGoldBright, RainbowCoral, RainbowSky, RainbowMint)
                for (i in 0..3) {
                    val angle = sparklePhase + i * (PI.toFloat() / 2f)
                    val sx = cx + cos(angle) * 66f * unit
                    val sy = cy - 12f * unit + sin(angle) * 32f * unit
                    drawFourPointStar(
                        center = Offset(sx, sy),
                        radius = (6.5f + (i % 2) * 2.5f) * unit,
                        color = starColors[i],
                    )
                }
            }
            SnowyMood.FEEDING_REMINDER -> {
                // Soft pulsing golden star-berry halo above Snowy
                val pulse = 0.7f + 0.3f * sin(sparklePhase * 2f)
                drawFourPointStar(
                    center = Offset(cx, cy - 58f * unit),
                    radius = 10f * unit * pulse,
                    color = StardustGoldBright,
                )
            }
            SnowyMood.HUNGRY -> {
                // Subtle twinkling magic star above head
                val twinkle = 0.65f + 0.35f * sin(sparklePhase)
                drawFourPointStar(
                    center = Offset(cx, cy - 56f * unit),
                    radius = 7.5f * unit * twinkle,
                    color = StardustGoldBright,
                )
            }
        }
    }
}

private fun DrawScope.drawSnowyEye(
    center: Offset,
    radius: Float,
    eyelidClosure: Float,
    isSleepy: Boolean,
    owlOutline: Color,
    unit: Float,
) {
    // Soft eye socket ring
    drawCircle(
        color = Color(0xFFF3E8FF),
        radius = radius * 1.18f,
        center = center,
    )

    if (eyelidClosure >= 0.92f) {
        // Fully closed peaceful curved eyelash smile
        drawArc(
            color = owlOutline,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.45f),
            size = Size(radius * 1.7f, radius * 1.1f),
            style = Stroke(width = 2.8f * unit, cap = StrokeCap.Round),
        )
        return
    }

    // Deep starry iris
    drawCircle(
        color = DeepIndigoInk,
        radius = radius * 0.86f,
        center = center,
    )
    // Bright specular sparkles inside eye
    drawCircle(
        color = Color.White,
        radius = radius * 0.32f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.25f),
    )
    drawCircle(
        color = Color(0xFFE9D5FF),
        radius = radius * 0.14f,
        center = Offset(center.x + radius * 0.28f, center.y + radius * 0.22f),
    )

    // Upper eyelid cover (smoothly droops for blinking & sleepy 9:50 PM mode!)
    if (eyelidClosure > 0.04f) {
        val lidHeight = radius * 2.1f * eyelidClosure
        val lidColor = if (isSleepy) Color(0xFFEDE9FE) else Color(0xFFFFFFFF)
        drawRoundRect(
            color = lidColor,
            topLeft = Offset(center.x - radius * 1.05f, center.y - radius * 1.05f),
            size = Size(radius * 2.1f, lidHeight),
            cornerRadius = CornerRadius(radius * 0.5f, radius * 0.5f),
        )
        // Curved sleepy lash line along the bottom of the drooping eyelid
        val lashY = center.y - radius * 1.05f + lidHeight
        drawLine(
            color = owlOutline,
            start = Offset(center.x - radius * 0.9f, lashY),
            end = Offset(center.x + radius * 0.9f, lashY),
            strokeWidth = 2.4f * unit,
            cap = StrokeCap.Round,
        )
    }
}

fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.32f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
