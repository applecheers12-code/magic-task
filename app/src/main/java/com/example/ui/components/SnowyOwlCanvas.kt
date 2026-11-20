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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SnowyGrowthStage
import com.example.data.SnowyMood
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.MoonlitLavender
import com.example.ui.theme.RainbowCoral
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowOrchid
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.StardustGold
import com.example.ui.theme.StardustGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SnowyOwlCanvas(
    mood: SnowyMood,
    modifier: Modifier = Modifier,
    growthStage: SnowyGrowthStage = SnowyGrowthStage.STAGE_9_FAIRY_OWL,
    size: Dp = 186.dp,
    onTapSnowy: (() -> Unit)? = null,
) {
    val infinite = rememberInfiniteTransition(label = "snowy_anim")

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

    val eggWiggle by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (growthStage == SnowyGrowthStage.STAGE_3_CRACKING_EGG) 460 else 820,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "egg_wiggle",
    )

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

    val sparklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowy_sparkle",
    )

    val eyelidClosure = if (mood == SnowyMood.SLEEPY) {
        val wave = (sin(blinkCycle * 2f * PI.toFloat() - PI.toFloat() / 2f) + 1f) / 2f
        0.54f + 0.46f * wave
    } else {
        when {
            blinkCycle > 0.92f && blinkCycle <= 0.96f -> (blinkCycle - 0.92f) / 0.04f
            blinkCycle > 0.96f -> (1f - blinkCycle) / 0.04f
            else -> 0f
        }
    }

    val accessibilityLabel = "Snowy stage ${growthStage.stageNumber} of 12, ${growthStage.displayName}"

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
        val unit = w / 200f

        // 1. Soft pastel rainbow arch behind Snowy (brighter as Snowy grows)
        val rainbowBands = listOf(
            RainbowCoral,
            RainbowPeach,
            RainbowSun,
            RainbowMint,
            RainbowSky,
            RainbowOrchid,
        )
        val stageBoost = 0.45f + (growthStage.stageNumber / 12f) * 0.40f
        val rainbowAlpha = if (mood == SnowyMood.SLEEPY) 0.22f else stageBoost
        rainbowBands.forEachIndexed { idx, bandColor ->
            val radius = (86f - idx * 6.2f) * unit
            drawArc(
                color = bandColor.copy(alpha = rainbowAlpha),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - radius, h * 0.68f - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 6.2f * unit, cap = StrokeCap.Round),
            )
        }

        // 2. Fluffy rainbow cloud base under Snowy
        val cloudColor = if (mood == SnowyMood.SLEEPY) Color(0xFF473A7A) else Color.White
        val cloudY = h * 0.81f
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

        val owlOutline = Color(0xFF4C3B78)

        // 3. Draw Snowy according to 12-stage Weekly Growth Journey!
        when (growthStage) {
            SnowyGrowthStage.STAGE_1_DREAMY_EGG,
            SnowyGrowthStage.STAGE_2_WIGGLING_EGG,
            SnowyGrowthStage.STAGE_3_CRACKING_EGG -> {
                val angle = when (growthStage) {
                    SnowyGrowthStage.STAGE_1_DREAMY_EGG -> 0f
                    SnowyGrowthStage.STAGE_2_WIGGLING_EGG -> eggWiggle * 0.7f
                    else -> eggWiggle
                }
                drawMagicalEgg(
                    cx = cx,
                    cy = h * 0.56f,
                    unit = unit,
                    wiggleDeg = angle,
                    showGlow = growthStage.stageNumber >= 2,
                    showCracks = growthStage == SnowyGrowthStage.STAGE_3_CRACKING_EGG,
                    sparklePhase = sparklePhase,
                    outlineColor = owlOutline,
                )
            }

            SnowyGrowthStage.STAGE_4_PEEKING_OUT -> {
                drawPeekingEggOwl(
                    cx = cx,
                    cy = h * 0.55f + floatOffset * 0.35f * unit,
                    unit = unit,
                    eyelidClosure = eyelidClosure,
                    isSleepy = mood == SnowyMood.SLEEPY,
                    outlineColor = owlOutline,
                )
            }

            else -> {
                // Stages 5..12: Grow visibly little by little from Tiny Hatchling -> Bigger & Stronger Majestic Snowy!
                val stageScale = when (growthStage) {
                    SnowyGrowthStage.STAGE_5_TINY_HATCHLING -> 0.58f
                    SnowyGrowthStage.STAGE_6_FLUFFY_BABY -> 0.65f
                    SnowyGrowthStage.STAGE_7_WING_SPROUT -> 0.72f
                    SnowyGrowthStage.STAGE_8_CURIOUS_FLEDGLING -> 0.79f
                    SnowyGrowthStage.STAGE_9_FAIRY_OWL -> 0.87f
                    SnowyGrowthStage.STAGE_10_STARLIGHT_OWL -> 0.94f
                    SnowyGrowthStage.STAGE_11_RAINBOW_GUARDIAN -> 1.00f
                    SnowyGrowthStage.STAGE_12_MAJESTIC_STRONG -> 1.07f
                    else -> 0.87f
                }

                // Anchor feet neatly above cloud as Snowy grows taller
                val cy = (h * 0.75f - (44f * stageScale * unit)) + floatOffset * (h / 210f)
                val s = unit * stageScale

                // Radiant aura ring for Stage 11 & Stage 12
                if (growthStage.stageNumber >= 11 && mood != SnowyMood.SLEEPY) {
                    val auraPulse = 1f + 0.05f * sin(sparklePhase * 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                StardustGoldBright.copy(alpha = if (growthStage == SnowyGrowthStage.STAGE_12_MAJESTIC_STRONG) 0.36f else 0.22f),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = 74f * s * auraPulse,
                        ),
                        radius = 74f * s * auraPulse,
                        center = Offset(cx, cy),
                    )
                }

                // Tiny broken shell shard beside Stage 5 Tiny Hatchling
                if (growthStage == SnowyGrowthStage.STAGE_5_TINY_HATCHLING) {
                    val shard = Path().apply {
                        moveTo(cx + 30f * unit, h * 0.74f)
                        lineTo(cx + 46f * unit, h * 0.71f)
                        lineTo(cx + 42f * unit, h * 0.77f)
                        close()
                    }
                    drawPath(shard, color = Color(0xFFF3E8FF))
                    drawPath(shard, color = owlOutline, style = Stroke(width = 1.8f * unit))
                }

                // Wings evolve gradually from Stage 6 nubs -> Stage 12 full majestic iridescent fairy wings!
                if (growthStage.stageNumber >= 6) {
                    val wingSpanFactor = when (growthStage) {
                        SnowyGrowthStage.STAGE_6_FLUFFY_BABY -> 0.45f
                        SnowyGrowthStage.STAGE_7_WING_SPROUT -> 0.68f
                        SnowyGrowthStage.STAGE_8_CURIOUS_FLEDGLING -> 0.82f
                        SnowyGrowthStage.STAGE_9_FAIRY_OWL -> 0.96f
                        SnowyGrowthStage.STAGE_10_STARLIGHT_OWL -> 1.04f
                        SnowyGrowthStage.STAGE_11_RAINBOW_GUARDIAN -> 1.12f
                        SnowyGrowthStage.STAGE_12_MAJESTIC_STRONG -> 1.22f
                        else -> 0.9f
                    }
                    val showLowerWings = growthStage.stageNumber >= 8
                    drawFairyWings(
                        cx = cx,
                        cy = cy,
                        s = s,
                        wingSpan = wingSpanFactor,
                        wingFlap = wingFlap,
                        showLowerWings = showLowerWings,
                    )
                }

                // Feet
                val footColor = Color(0xFFF59E0B)
                drawOval(footColor, topLeft = Offset(cx - 21f * s, cy + 38f * s), size = Size(16f * s, 9f * s))
                drawOval(footColor, topLeft = Offset(cx + 5f * s, cy + 38f * s), size = Size(16f * s, 9f * s))

                // Body & Ear tufts
                val bodyBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F1FF)),
                    startY = cy - 46f * s,
                    endY = cy + 44f * s,
                )
                val tuftHeight = if (growthStage.stageNumber <= 6) 44f else 51f
                val leftTuft = Path().apply {
                    moveTo(cx - 32f * s, cy - 25f * s)
                    lineTo(cx - 38f * s, cy - tuftHeight * s)
                    lineTo(cx - 14f * s, cy - 36f * s)
                    close()
                }
                val rightTuft = Path().apply {
                    moveTo(cx + 32f * s, cy - 25f * s)
                    lineTo(cx + 38f * s, cy - tuftHeight * s)
                    lineTo(cx + 14f * s, cy - 36f * s)
                    close()
                }
                drawPath(leftTuft, brush = bodyBrush)
                drawPath(rightTuft, brush = bodyBrush)
                drawPath(leftTuft, color = owlOutline, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))
                drawPath(rightTuft, color = owlOutline, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))

                drawOval(bodyBrush, topLeft = Offset(cx - 42f * s, cy - 42f * s), size = Size(84f * s, 84f * s))
                drawOval(
                    color = owlOutline,
                    topLeft = Offset(cx - 42f * s, cy - 42f * s),
                    size = Size(84f * s, 84f * s),
                    style = Stroke(width = 2.6f * s),
                )

                // Belly patch & scalloped feathers (richer from Stage 7+)
                drawOval(
                    color = Color(0xFFEDE9FE).copy(alpha = 0.65f),
                    topLeft = Offset(cx - 25f * s, cy + 4f * s),
                    size = Size(50f * s, 32f * s),
                )
                if (growthStage.stageNumber >= 7) {
                    for (i in -1..1) {
                        drawArc(
                            color = Color(0xFFC4B5FD),
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx + i * 13f * s - 6f * s, cy + 12f * s),
                            size = Size(12f * s, 8f * s),
                            style = Stroke(width = 2.0f * s, cap = StrokeCap.Round),
                        )
                    }
                }

                // Tucked side feathers
                drawArc(
                    color = owlOutline,
                    startAngle = 100f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(cx - 41f * s, cy - 2f * s),
                    size = Size(22f * s, 36f * s),
                    style = Stroke(width = 2.3f * s, cap = StrokeCap.Round),
                )
                drawArc(
                    color = owlOutline,
                    startAngle = -45f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(cx + 19f * s, cy - 2f * s),
                    size = Size(22f * s, 36f * s),
                    style = Stroke(width = 2.3f * s, cap = StrokeCap.Round),
                )

                // Rosy cheeks
                val cheekColor = if (mood == SnowyMood.FED || mood == SnowyMood.WEEKEND_PLAY) {
                    Color(0xFFF472B6).copy(alpha = 0.45f)
                } else {
                    Color(0xFFF9A8D4).copy(alpha = 0.36f)
                }
                drawOval(cheekColor, topLeft = Offset(cx - 32f * s, cy - 5f * s), size = Size(13f * s, 8f * s))
                drawOval(cheekColor, topLeft = Offset(cx + 19f * s, cy - 5f * s), size = Size(13f * s, 8f * s))

                // Eyes (natural blinking or slow sleepy blinking at 9:50 PM!)
                val eyeRadius = 11.5f * s
                drawSnowyEye(
                    center = Offset(cx - 16f * s, cy - 13f * s),
                    radius = eyeRadius,
                    eyelidClosure = eyelidClosure,
                    isSleepy = mood == SnowyMood.SLEEPY,
                    owlOutline = owlOutline,
                    unit = s,
                )
                drawSnowyEye(
                    center = Offset(cx + 16f * s, cy - 13f * s),
                    radius = eyeRadius,
                    eyelidClosure = eyelidClosure,
                    isSleepy = mood == SnowyMood.SLEEPY,
                    owlOutline = owlOutline,
                    unit = s,
                )

                // Beak
                val beak = Path().apply {
                    moveTo(cx - 5.5f * s, cy - 8f * s)
                    lineTo(cx + 5.5f * s, cy - 8f * s)
                    lineTo(cx, cy + 1f * s)
                    close()
                }
                drawPath(beak, color = Color(0xFFFB923C))
                drawPath(beak, color = owlOutline, style = Stroke(width = 2.0f * s, cap = StrokeCap.Round))

                // Stage 10–11 Forehead Star Gem
                if (growthStage == SnowyGrowthStage.STAGE_10_STARLIGHT_OWL ||
                    growthStage == SnowyGrowthStage.STAGE_11_RAINBOW_GUARDIAN
                ) {
                    drawFourPointStar(
                        center = Offset(cx, cy - 30f * s),
                        radius = 6.5f * s,
                        color = StardustGoldBright,
                    )
                }

                // Stage 12 Bigger & Stronger Majestic Golden Crown!
                if (growthStage == SnowyGrowthStage.STAGE_12_MAJESTIC_STRONG) {
                    drawGoldenStarCrown(
                        cx = cx,
                        crownBottomY = cy - 39f * s,
                        s = s,
                        outlineColor = owlOutline,
                    )
                }
            }
        }

        // 4. Mood-specific Magical Flourishes (Bedtime moon & soft chime notes, OR happy stars!)
        when (mood) {
            SnowyMood.SLEEPY -> {
                // Glowing crescent moon on left + floating musical lullaby chime notes on right
                val moonCenter = Offset(cx - 58f * unit, h * 0.24f)
                drawCircle(StardustGoldBright, radius = 12f * unit, center = moonCenter)
                drawCircle(
                    Color(0xFF281F52),
                    radius = 10.5f * unit,
                    center = Offset(moonCenter.x + 5.5f * unit, moonCenter.y - 3f * unit),
                )

                val drift = sin(sparklePhase) * 4f * unit
                drawLullabyMusicNote(
                    center = Offset(cx + 52f * unit, h * 0.23f + drift),
                    scale = unit * 0.95f,
                    color = StardustGoldBright,
                )
                drawLullabyMusicNote(
                    center = Offset(cx + 72f * unit, h * 0.31f - drift),
                    scale = unit * 0.72f,
                    color = MoonlitLavender,
                )
                drawFourPointStar(
                    center = Offset(cx + 42f * unit, h * 0.16f - drift * 0.6f),
                    radius = 5f * unit,
                    color = StardustGoldBright.copy(alpha = 0.85f),
                )
            }

            SnowyMood.FED, SnowyMood.WEEKEND_PLAY -> {
                val starColors = listOf(StardustGoldBright, RainbowCoral, RainbowSky, RainbowMint)
                for (i in 0..3) {
                    val angle = sparklePhase + i * (PI.toFloat() / 2f)
                    val sx = cx + cos(angle) * 68f * unit
                    val sy = h * 0.45f + sin(angle) * 30f * unit
                    drawFourPointStar(
                        center = Offset(sx, sy),
                        radius = (6.5f + (i % 2) * 2.5f) * unit,
                        color = starColors[i],
                    )
                }
            }

            SnowyMood.FEEDING_REMINDER -> {
                val pulse = 0.72f + 0.28f * sin(sparklePhase * 2f)
                drawFourPointStar(
                    center = Offset(cx, h * 0.15f),
                    radius = 10f * unit * pulse,
                    color = StardustGoldBright,
                )
            }

            SnowyMood.HUNGRY -> {
                val twinkle = 0.65f + 0.35f * sin(sparklePhase)
                drawFourPointStar(
                    center = Offset(cx + 56f * unit, h * 0.22f),
                    radius = 6.5f * unit * twinkle,
                    color = StardustGoldBright,
                )
            }
        }
    }
}

private fun DrawScope.drawMagicalEgg(
    cx: Float,
    cy: Float,
    unit: Float,
    wiggleDeg: Float,
    showGlow: Boolean,
    showCracks: Boolean,
    sparklePhase: Float,
    outlineColor: Color,
) {
    if (showGlow) {
        val pulse = 0.85f + 0.15f * sin(sparklePhase * 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(StardustGoldBright.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, cy),
                radius = 58f * unit * pulse,
            ),
            radius = 58f * unit * pulse,
            center = Offset(cx, cy),
        )
    }

    rotate(degrees = wiggleDeg, pivot = Offset(cx, cy + 28f * unit)) {
        val eggPath = Path().apply {
            moveTo(cx, cy - 38f * unit)
            cubicTo(cx + 30f * unit, cy - 36f * unit, cx + 38f * unit, cy + 4f * unit, cx + 32f * unit, cy + 26f * unit)
            cubicTo(cx + 26f * unit, cy + 42f * unit, cx - 26f * unit, cy + 42f * unit, cx - 32f * unit, cy + 26f * unit)
            cubicTo(cx - 38f * unit, cy + 4f * unit, cx - 30f * unit, cy - 36f * unit, cx, cy - 38f * unit)
            close()
        }
        val eggBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFEDE9FE), Color(0xFFFEF3C7)),
            startY = cy - 38f * unit,
            endY = cy + 40f * unit,
        )
        drawPath(eggPath, brush = eggBrush)
        drawPath(eggPath, color = outlineColor, style = Stroke(width = 2.8f * unit))

        // Cute pastel rainbow speckles on the egg
        drawCircle(RainbowOrchid.copy(alpha = 0.65f), radius = 6.5f * unit, center = Offset(cx - 14f * unit, cy - 8f * unit))
        drawCircle(RainbowSky.copy(alpha = 0.65f), radius = 5.5f * unit, center = Offset(cx + 15f * unit, cy + 8f * unit))
        drawCircle(RainbowCoral.copy(alpha = 0.55f), radius = 4.5f * unit, center = Offset(cx - 8f * unit, cy + 18f * unit))
        drawCircle(RainbowMint.copy(alpha = 0.65f), radius = 4f * unit, center = Offset(cx + 9f * unit, cy - 16f * unit))

        if (showCracks) {
            val crackPath = Path().apply {
                moveTo(cx - 26f * unit, cy - 2f * unit)
                lineTo(cx - 11f * unit, cy + 8f * unit)
                lineTo(cx - 2f * unit, cy - 7f * unit)
                lineTo(cx + 10f * unit, cy + 7f * unit)
                lineTo(cx + 26f * unit, cy - 4f * unit)
            }
            drawPath(
                crackPath,
                color = StardustGoldBright,
                style = Stroke(width = 4.5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                crackPath,
                color = outlineColor,
                style = Stroke(width = 2.2f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun DrawScope.drawPeekingEggOwl(
    cx: Float,
    cy: Float,
    unit: Float,
    eyelidClosure: Float,
    isSleepy: Boolean,
    outlineColor: Color,
) {
    // Little snowy head peeking up above the cracked shell
    val headCy = cy - 12f * unit
    val s = unit * 0.72f
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F1FF)),
        startY = headCy - 36f * s,
        endY = headCy + 28f * s,
    )
    drawCircle(bodyBrush, radius = 36f * s, center = Offset(cx, headCy))
    drawCircle(outlineColor, radius = 36f * s, center = Offset(cx, headCy), style = Stroke(width = 2.6f * s))

    // Cute tilted broken top shell cap resting on head
    val capPath = Path().apply {
        moveTo(cx - 22f * s, headCy - 24f * s)
        cubicTo(cx - 10f * s, headCy - 52f * s, cx + 18f * s, headCy - 48f * s, cx + 25f * s, headCy - 22f * s)
        lineTo(cx + 10f * s, headCy - 29f * s)
        lineTo(cx, headCy - 21f * s)
        lineTo(cx - 11f * s, headCy - 30f * s)
        close()
    }
    drawPath(capPath, color = Color(0xFFFEF3C7))
    drawPath(capPath, color = outlineColor, style = Stroke(width = 2.2f * s, join = StrokeJoin.Round))

    // Rosy cheeks + peeking eyes + beak
    drawOval(Color(0xFFF9A8D4).copy(alpha = 0.42f), topLeft = Offset(cx - 28f * s, headCy - 1f * s), size = Size(11f * s, 7f * s))
    drawOval(Color(0xFFF9A8D4).copy(alpha = 0.42f), topLeft = Offset(cx + 17f * s, headCy - 1f * s), size = Size(11f * s, 7f * s))

    drawSnowyEye(Offset(cx - 13f * s, headCy - 8f * s), 10f * s, eyelidClosure, isSleepy, outlineColor, s)
    drawSnowyEye(Offset(cx + 13f * s, headCy - 8f * s), 10f * s, eyelidClosure, isSleepy, outlineColor, s)

    val beak = Path().apply {
        moveTo(cx - 5f * s, headCy - 2f * s)
        lineTo(cx + 5f * s, headCy - 2f * s)
        lineTo(cx, headCy + 6f * s)
        close()
    }
    drawPath(beak, color = Color(0xFFFB923C))
    drawPath(beak, color = outlineColor, style = Stroke(width = 1.8f * s))

    // Lower cracked eggshell cradle
    val bottomShell = Path().apply {
        moveTo(cx - 32f * unit, cy + 2f * unit)
        lineTo(cx - 18f * unit, cy + 12f * unit)
        lineTo(cx - 6f * unit, cy + 1f * unit)
        lineTo(cx + 6f * unit, cy + 12f * unit)
        lineTo(cx + 18f * unit, cy + 1f * unit)
        lineTo(cx + 32f * unit, cy + 3f * unit)
        cubicTo(cx + 30f * unit, cy + 38f * unit, cx - 30f * unit, cy + 38f * unit, cx - 32f * unit, cy + 2f * unit)
        close()
    }
    drawPath(
        bottomShell,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFEDE9FE)),
            startY = cy,
            endY = cy + 38f * unit,
        ),
    )
    drawPath(bottomShell, color = outlineColor, style = Stroke(width = 2.6f * unit, join = StrokeJoin.Round))
}

internal fun DrawScope.drawFairyWings(
    cx: Float,
    cy: Float,
    s: Float,
    wingSpan: Float,
    wingFlap: Float,
    showLowerWings: Boolean,
) {
    val span = s * wingSpan
    val wingBrushLeft = Brush.linearGradient(
        colors = listOf(Color(0xFFE0F2FE), Color(0xFFFCE7F3), Color(0xFFFEF3C7), Color(0xFFDDD6FE)),
        start = Offset(cx - 88f * span, cy - 35f * span),
        end = Offset(cx - 20f * s, cy + 25f * s),
    )
    val wingBrushRight = Brush.linearGradient(
        colors = listOf(Color(0xFFDDD6FE), Color(0xFFFEF3C7), Color(0xFFFCE7F3), Color(0xFFE0F2FE)),
        start = Offset(cx + 20f * s, cy + 25f * s),
        end = Offset(cx + 88f * span, cy - 35f * span),
    )
    val wingOutline = Color(0xFF8B7EC8).copy(alpha = 0.58f)

    rotate(degrees = wingFlap, pivot = Offset(cx - 26f * s, cy + 2f * s)) {
        val leftUpper = Path().apply {
            moveTo(cx - 26f * s, cy + 2f * s)
            cubicTo(
                cx - 64f * span, cy - 42f * span,
                cx - 92f * span, cy - 26f * span,
                cx - 72f * span, cy + 6f * span,
            )
            cubicTo(
                cx - 60f * span, cy + 16f * span,
                cx - 42f * span, cy + 14f * span,
                cx - 26f * s, cy + 2f * s,
            )
            close()
        }
        drawPath(leftUpper, brush = wingBrushLeft)
        drawPath(leftUpper, color = wingOutline, style = Stroke(width = 2.2f * s))

        if (showLowerWings) {
            val leftLower = Path().apply {
                moveTo(cx - 26f * s, cy + 8f * s)
                cubicTo(
                    cx - 62f * span, cy + 10f * span,
                    cx - 68f * span, cy + 36f * span,
                    cx - 42f * span, cy + 34f * span,
                )
                cubicTo(
                    cx - 32f * span, cy + 32f * span,
                    cx - 26f * s, cy + 20f * s,
                    cx - 26f * s, cy + 8f * s,
                )
                close()
            }
            drawPath(leftLower, brush = wingBrushLeft)
            drawPath(leftLower, color = wingOutline, style = Stroke(width = 2.0f * s))
        }
    }

    rotate(degrees = -wingFlap, pivot = Offset(cx + 26f * s, cy + 2f * s)) {
        val rightUpper = Path().apply {
            moveTo(cx + 26f * s, cy + 2f * s)
            cubicTo(
                cx + 64f * span, cy - 42f * span,
                cx + 92f * span, cy - 26f * span,
                cx + 72f * span, cy + 6f * span,
            )
            cubicTo(
                cx + 60f * span, cy + 16f * span,
                cx + 42f * span, cy + 14f * span,
                cx + 26f * s, cy + 2f * s,
            )
            close()
        }
        drawPath(rightUpper, brush = wingBrushRight)
        drawPath(rightUpper, color = wingOutline, style = Stroke(width = 2.2f * s))

        if (showLowerWings) {
            val rightLower = Path().apply {
                moveTo(cx + 26f * s, cy + 8f * s)
                cubicTo(
                    cx + 62f * span, cy + 10f * span,
                    cx + 68f * span, cy + 36f * span,
                    cx + 42f * span, cy + 34f * span,
                )
                cubicTo(
                    cx + 32f * span, cy + 32f * span,
                    cx + 26f * s, cy + 20f * s,
                    cx + 26f * s, cy + 8f * s,
                )
                close()
            }
            drawPath(rightLower, brush = wingBrushRight)
            drawPath(rightLower, color = wingOutline, style = Stroke(width = 2.0f * s))
        }
    }
}

private fun DrawScope.drawGoldenStarCrown(
    cx: Float,
    crownBottomY: Float,
    s: Float,
    outlineColor: Color,
) {
    val crownPath = Path().apply {
        moveTo(cx - 18f * s, crownBottomY)
        lineTo(cx - 21f * s, crownBottomY - 16f * s)
        lineTo(cx - 9f * s, crownBottomY - 8f * s)
        lineTo(cx, crownBottomY - 22f * s)
        lineTo(cx + 9f * s, crownBottomY - 8f * s)
        lineTo(cx + 21f * s, crownBottomY - 16f * s)
        lineTo(cx + 18f * s, crownBottomY)
        close()
    }
    drawPath(
        crownPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFEF08A), StardustGoldBright, StardustGold),
            startY = crownBottomY - 22f * s,
            endY = crownBottomY,
        ),
    )
    drawPath(crownPath, color = outlineColor, style = Stroke(width = 2.0f * s, join = StrokeJoin.Round))
    drawCircle(RainbowCoral, radius = 2.8f * s, center = Offset(cx, crownBottomY - 6f * s))
}

internal fun DrawScope.drawLullabyMusicNote(
    center: Offset,
    scale: Float,
    color: Color,
) {
    // Note head
    drawOval(
        color = color,
        topLeft = Offset(center.x - 5.5f * scale, center.y + 4f * scale),
        size = Size(8.5f * scale, 6.2f * scale),
    )
    // Stem
    drawLine(
        color = color,
        start = Offset(center.x + 2.2f * scale, center.y + 6.5f * scale),
        end = Offset(center.x + 2.2f * scale, center.y - 10f * scale),
        strokeWidth = 2.2f * scale,
        cap = StrokeCap.Round,
    )
    // Flag
    val flag = Path().apply {
        moveTo(center.x + 2.2f * scale, center.y - 10f * scale)
        quadraticTo(center.x + 10f * scale, center.y - 7f * scale, center.x + 8f * scale, center.y - 1f * scale)
    }
    drawPath(flag, color = color, style = Stroke(width = 2.2f * scale, cap = StrokeCap.Round))
}

private fun DrawScope.drawSnowyEye(
    center: Offset,
    radius: Float,
    eyelidClosure: Float,
    isSleepy: Boolean,
    owlOutline: Color,
    unit: Float,
) {
    drawCircle(
        color = Color(0xFFF3E8FF),
        radius = radius * 1.18f,
        center = center,
    )

    if (eyelidClosure >= 0.92f) {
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

    drawCircle(
        color = DeepIndigoInk,
        radius = radius * 0.86f,
        center = center,
    )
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

    if (eyelidClosure > 0.04f) {
        val lidHeight = radius * 2.1f * eyelidClosure
        val lidColor = if (isSleepy) Color(0xFFEDE9FE) else Color(0xFFFFFFFF)
        drawRoundRect(
            color = lidColor,
            topLeft = Offset(center.x - radius * 1.05f, center.y - radius * 1.05f),
            size = Size(radius * 2.1f, lidHeight),
            cornerRadius = CornerRadius(radius * 0.5f, radius * 0.5f),
        )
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
