package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CareType
import com.example.data.SnowyGrowthStage
import com.example.data.SnowyMood
import com.example.ui.CelebrationEvent
import com.example.ui.theme.ButtercreamGold
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.EnchantedViolet
import com.example.ui.theme.PlumSlate
import com.example.ui.theme.RainbowCoral
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowOrchid
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.StardustGold
import com.example.ui.theme.StardustGoldBright
import com.example.ui.theme.VividRainbowGradient
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Badge Earned Pop-Up Dialog:
 * - Matches the completed task's CareType (FEED = Star-Berry, VITAMINS = Heart, PLAYTIME = Bouncing Ball).
 * - Eating animations open & close Snowy's beak while the Star or Heart shrinks less and less.
 * - Playtime flips/flaps Snowy's rainbow wings while the rainbow ball keeps bouncing continuously.
 * - Auto-dismisses after 4 seconds with a visible countdown bar and an immediate "Yay!" close button.
 */
@Composable
fun BadgeEarnedCartoonDialog(
    event: CelebrationEvent.TaskBadge,
    onDismiss: () -> Unit,
) {
    val progress = remember(event.triggerId) { Animatable(0f) }

    LaunchedEffect(event.triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 4_000, easing = LinearEasing),
        )
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CloudWhite,
            border = BorderStroke(2.5.dp, Brush.horizontalGradient(VividRainbowGradient)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 368.dp)
                .testTag("badge_earned_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header + Stardust Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.badge_earned_heading),
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepIndigoInk,
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ButtercreamGold,
                        border = BorderStroke(1.dp, StardustGold.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StardustGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "+${event.stardustDelta}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepIndigoInk,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Soft pastel cartoon stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFF5F3FF), Color(0xFFFFFBF4)),
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    SnowyRewardCartoonCanvas(
                        careType = event.careType,
                        progress = progress.value,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = event.badgeName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = EnchantedViolet,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumSlate,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 4-second rainbow countdown progress bar
                val remainingFraction = (1f - progress.value).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(SoftLilac),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(remainingFraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(VividRainbowGradient)),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnchantedViolet,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dismiss_badge_dialog_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_yay),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

/**
 * Custom animated cartoon showing Snowy matching the earned task's care type:
 * - FEED: Beak opens & closes rhythmically while the golden Star-Berry shrinks bite-by-bite.
 * - VITAMINS: Beak opens & closes rhythmically while the glowing Heart Vitamin shrinks bite-by-bite.
 * - PLAYTIME: Rainbow wings flip/flap energetically while the rainbow striped ball keeps bouncing continuously.
 */
@Composable
private fun SnowyRewardCartoonCanvas(
    careType: CareType,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "reward_cartoon")

    val playWingFlap by infinite.animateFloat(
        initialValue = -36f,
        targetValue = 38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 270, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "play_wing_flap",
    )

    val ballPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ball_bounce_phase",
    )

    val gentleShimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cartoon_shimmer",
    )

    val cartoonDescription = when (careType) {
        CareType.FEED -> "Snowy happily eating a star-berry treat"
        CareType.VITAMINS -> "Snowy happily eating a glowing heart vitamin"
        CareType.PLAYTIME -> "Snowy flapping wings with a bouncing rainbow ball"
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = cartoonDescription
        }
    ) {
        val w = size.width
        val h = size.height
        val unit = minOf(w / 240f, h / 185f)
        val owlOutline = Color(0xFF4C3B78)

        // Soft background pastel sparkles
        val bgStars = listOf(
            Offset(w * 0.14f, h * 0.20f) to StardustGoldBright,
            Offset(w * 0.86f, h * 0.18f) to RainbowCoral,
            Offset(w * 0.16f, h * 0.78f) to RainbowSky,
            Offset(w * 0.88f, h * 0.72f) to RainbowMint,
        )
        bgStars.forEachIndexed { i, (pt, color) ->
            val twinkle = 0.7f + 0.3f * sin(gentleShimmer + i * 1.4f)
            drawFourPointStar(pt, radius = 6.5f * unit * twinkle, color = color)
        }

        when (careType) {
            CareType.FEED, CareType.VITAMINS -> {
                val cx = w * 0.44f
                // 6 energetic bite cycles across the 4-second timeline
                val chompWave = abs(sin(progress * 6f * PI.toFloat()))
                val isStillEating = progress < 0.88f
                val mouthOpenAmount = if (isStillEating) chompWave else 0.18f * abs(sin(gentleShimmer * 2f))
                val munchBob = if (isStillEating) -3.5f * unit * chompWave else sin(gentleShimmer) * 2.5f * unit
                val cy = h * 0.54f + munchBob

                // Soft glowing aura behind Snowy (stronger as Snowy eats the treat!)
                val auraAlpha = 0.15f + 0.25f * progress
                val auraColor = if (careType == CareType.VITAMINS) Color(0xFFF472B6) else StardustGoldBright
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = auraAlpha), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = 74f * unit,
                    ),
                    radius = 74f * unit,
                    center = Offset(cx, cy),
                )

                // Soft cloud shadow beneath Snowy
                drawOval(
                    color = SoftLilac.copy(alpha = 0.75f),
                    topLeft = Offset(cx - 46f * unit, h * 0.82f),
                    size = Size(92f * unit, 16f * unit),
                )

                // Happy fluttering wings
                val wingAngle = -10f + 16f * chompWave
                drawCartoonSnowyBody(
                    cx = cx,
                    cy = cy,
                    s = unit * 0.92f,
                    wingFlap = wingAngle,
                    mouthOpen = mouthOpenAmount,
                    outlineColor = owlOutline,
                )

                // Treat right beside Snowy's beak — shrinks bite by bite (less and less!)
                val remaining = (1f - (progress / 0.88f)).coerceIn(0f, 1f)
                val treatCenter = Offset(
                    x = cx + (52f - 10f * (1f - remaining)) * unit,
                    y = cy - 4f * unit + sin(progress * 12f * PI.toFloat()) * 2.5f * unit,
                )

                if (remaining > 0.04f) {
                    val treatScale = 0.20f + 0.80f * remaining
                    val biteFactor = (1f - remaining).coerceIn(0f, 1f)
                    if (careType == CareType.FEED) {
                        drawShrinkingStarBerry(
                            center = treatCenter,
                            radius = 25f * unit * treatScale,
                            biteDepth = biteFactor,
                            outlineColor = owlOutline,
                        )
                    } else {
                        drawShrinkingHeartVitamin(
                            center = treatCenter,
                            radius = 24f * unit * treatScale,
                            biteDepth = biteFactor,
                            outlineColor = owlOutline,
                        )
                    }

                    // Flying sparkle crumbs popping off on each bite!
                    val crumbBurst = abs(sin(progress * 6f * PI.toFloat()))
                    val crumbColor = if (careType == CareType.VITAMINS) Color(0xFFFB7185) else StardustGoldBright
                    for (c in 0..3) {
                        val angle = -0.9f + c * 0.65f
                        val dist = (14f + 22f * crumbBurst) * unit
                        val crumbPos = Offset(
                            treatCenter.x + cos(angle) * dist,
                            treatCenter.y + sin(angle) * dist - 6f * unit * crumbBurst,
                        )
                        drawCircle(
                            color = crumbColor.copy(alpha = (1f - crumbBurst * 0.65f).coerceIn(0.2f, 1f)),
                            radius = (2.2f + (c % 2) * 1.1f) * unit,
                            center = crumbPos,
                        )
                    }
                } else {
                    // Finished eating — joyful floating hearts & stars!
                    val finishT = ((progress - 0.88f) / 0.12f).coerceIn(0f, 1f)
                    drawMiniHeart(
                        center = Offset(cx + 38f * unit, cy - (20f + 18f * finishT) * unit),
                        size = 11f * unit,
                        color = Color(0xFFF43F5E),
                    )
                    drawFourPointStar(
                        center = Offset(cx + 58f * unit, cy - (6f + 14f * finishT) * unit),
                        radius = 8f * unit,
                        color = StardustGoldBright,
                    )
                    drawMiniHeart(
                        center = Offset(cx - 42f * unit, cy - (26f + 14f * finishT) * unit),
                        size = 8.5f * unit,
                        color = RainbowOrchid,
                    )
                }
            }

            CareType.PLAYTIME -> {
                val owlCx = w * 0.36f
                // Cheerful playful hop synchronized with energetic wing flipping/flapping
                val hop = abs(sin(ballPhase)) * 10f * unit
                val owlCy = h * 0.56f - hop
                val groundY = h * 0.84f

                // Ground shadows for Snowy and the bouncing ball
                drawOval(
                    color = SoftLilac.copy(alpha = 0.78f),
                    topLeft = Offset(owlCx - 38f * unit, groundY - 5f * unit),
                    size = Size(76f * unit, 13f * unit),
                )

                // Snowy flipping/flapping rainbow wings energetically!
                drawCartoonSnowyBody(
                    cx = owlCx,
                    cy = owlCy,
                    s = unit * 0.86f,
                    wingFlap = playWingFlap,
                    mouthOpen = 0.35f, // Joyful happy chirping smile!
                    outlineColor = owlOutline,
                )

                // Continuously bouncing rainbow ball on the right
                val bounceHeightFactor = sin(ballPhase).coerceIn(0f, 1f) // 0 at ground, 1 at peak
                val ballRadius = 18.5f * unit
                val ballX = w * 0.74f + cos(gentleShimmer) * 7f * unit
                val ballY = (groundY - ballRadius) - bounceHeightFactor * 66f * unit

                // Dynamic ball shadow (wider & darker near ground, tiny at peak)
                val shadowScale = 1.15f - 0.55f * bounceHeightFactor
                drawOval(
                    color = Color(0xFFC4B5FD).copy(alpha = 0.65f - 0.3f * bounceHeightFactor),
                    topLeft = Offset(ballX - 18f * unit * shadowScale, groundY - 4f * unit),
                    size = Size(36f * unit * shadowScale, 10f * unit * shadowScale),
                )

                // Cute dashed bounce motion arc behind the ball
                val arcPath = Path().apply {
                    moveTo(ballX - 26f * unit, groundY - 12f * unit)
                    quadraticTo(ballX - 12f * unit, groundY - 78f * unit, ballX, groundY - 82f * unit)
                }
                drawPath(
                    path = arcPath,
                    color = RainbowOrchid.copy(alpha = 0.55f),
                    style = Stroke(
                        width = 2.2f * unit,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * unit, 5f * unit)),
                    ),
                )

                // Squash & stretch when ball impacts the ground!
                val impactSquash = if (bounceHeightFactor < 0.18f) {
                    (0.18f - bounceHeightFactor) / 0.18f
                } else {
                    0f
                }
                val ballScaleX = 1f + 0.18f * impactSquash
                val ballScaleY = 1f - 0.18f * impactSquash

                scale(scaleX = ballScaleX, scaleY = ballScaleY, pivot = Offset(ballX, ballY)) {
                    drawRainbowPlayBall(
                        center = Offset(ballX, ballY),
                        radius = ballRadius,
                        outlineColor = owlOutline,
                    )
                }

                // Floating musical notes celebrating playtime
                val noteDrift = sin(gentleShimmer) * 5f * unit
                drawLullabyMusicNote(
                    center = Offset(w * 0.57f, h * 0.22f + noteDrift),
                    scale = unit * 0.9f,
                    color = EnchantedViolet,
                )
                drawLullabyMusicNote(
                    center = Offset(w * 0.85f, h * 0.30f - noteDrift),
                    scale = unit * 0.72f,
                    color = RainbowCoral,
                )
            }
        }
    }
}

private fun DrawScope.drawCartoonSnowyBody(
    cx: Float,
    cy: Float,
    s: Float,
    wingFlap: Float,
    mouthOpen: Float,
    outlineColor: Color,
) {
    // Rainbow fairy wings behind body
    drawFairyWings(
        cx = cx,
        cy = cy,
        s = s,
        wingSpan = 1.05f,
        wingFlap = wingFlap,
        showLowerWings = true,
    )

    // Little orange feet
    val footColor = Color(0xFFF59E0B)
    drawOval(footColor, topLeft = Offset(cx - 20f * s, cy + 36f * s), size = Size(15f * s, 9f * s))
    drawOval(footColor, topLeft = Offset(cx + 5f * s, cy + 36f * s), size = Size(15f * s, 9f * s))

    // Fluffy body & ear tufts
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF3EEFF)),
        startY = cy - 44f * s,
        endY = cy + 44f * s,
    )
    val leftTuft = Path().apply {
        moveTo(cx - 31f * s, cy - 24f * s)
        lineTo(cx - 37f * s, cy - 50f * s)
        lineTo(cx - 13f * s, cy - 35f * s)
        close()
    }
    val rightTuft = Path().apply {
        moveTo(cx + 31f * s, cy - 24f * s)
        lineTo(cx + 37f * s, cy - 50f * s)
        lineTo(cx + 13f * s, cy - 35f * s)
        close()
    }
    drawPath(leftTuft, brush = bodyBrush)
    drawPath(rightTuft, brush = bodyBrush)
    drawPath(leftTuft, color = outlineColor, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))
    drawPath(rightTuft, color = outlineColor, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))

    drawOval(bodyBrush, topLeft = Offset(cx - 41f * s, cy - 41f * s), size = Size(82f * s, 82f * s))
    drawOval(
        color = outlineColor,
        topLeft = Offset(cx - 41f * s, cy - 41f * s),
        size = Size(82f * s, 82f * s),
        style = Stroke(width = 2.6f * s),
    )

    // Belly patch
    drawOval(
        color = Color(0xFFEDE9FE).copy(alpha = 0.7f),
        topLeft = Offset(cx - 24f * s, cy + 6f * s),
        size = Size(48f * s, 30f * s),
    )

    // Rosy happy cheeks
    drawOval(Color(0xFFF472B6).copy(alpha = 0.48f), topLeft = Offset(cx - 33f * s, cy - 4f * s), size = Size(13f * s, 8f * s))
    drawOval(Color(0xFFF472B6).copy(alpha = 0.48f), topLeft = Offset(cx + 20f * s, cy - 4f * s), size = Size(13f * s, 8f * s))

    // Joyful happy curved cartoon eyes (^ ^)
    drawArc(
        color = outlineColor,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - 26f * s, cy - 21f * s),
        size = Size(19f * s, 16f * s),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )
    drawArc(
        color = outlineColor,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx + 7f * s, cy - 21f * s),
        size = Size(19f * s, 16f * s),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )

    // Animated Open & Close Beak/Mouth!
    val openPx = (mouthOpen.coerceIn(0f, 1f)) * 11f * s
    val beakTopY = cy - 9f * s
    val beakCenterY = cy - 1f * s

    if (openPx > 1.2f * s) {
        // Warm pink open mouth interior
        drawOval(
            color = Color(0xFFFB7185),
            topLeft = Offset(cx - 6.5f * s, beakCenterY - 2f * s),
            size = Size(13f * s, openPx + 4f * s),
        )
        drawOval(
            color = outlineColor,
            topLeft = Offset(cx - 6.5f * s, beakCenterY - 2f * s),
            size = Size(13f * s, openPx + 4f * s),
            style = Stroke(width = 1.8f * s),
        )
        // Lower beak opening downward
        val lowerBeak = Path().apply {
            moveTo(cx - 6f * s, beakCenterY + openPx * 0.55f)
            lineTo(cx + 6f * s, beakCenterY + openPx * 0.55f)
            lineTo(cx, beakCenterY + openPx + 6f * s)
            close()
        }
        drawPath(lowerBeak, color = Color(0xFFF59E0B))
        drawPath(lowerBeak, color = outlineColor, style = Stroke(width = 1.8f * s, join = StrokeJoin.Round))
    }

    // Upper beak lifting slightly as Snowy chomps
    val upperLift = openPx * 0.28f
    val upperBeak = Path().apply {
        moveTo(cx - 7.5f * s, beakTopY - upperLift)
        lineTo(cx + 7.5f * s, beakTopY - upperLift)
        lineTo(cx, beakCenterY + 2f * s - upperLift)
        close()
    }
    drawPath(upperBeak, color = Color(0xFFFB923C))
    drawPath(upperBeak, color = outlineColor, style = Stroke(width = 2.0f * s, join = StrokeJoin.Round))
}

/**
 * Golden 5-point Star-Berry for daily FEED tasks, shrinking bite-by-bite as Snowy eats it.
 */
private fun DrawScope.drawShrinkingStarBerry(
    center: Offset,
    radius: Float,
    biteDepth: Float,
    outlineColor: Color,
) {
    // Soft golden glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(StardustGoldBright.copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = radius * 1.55f,
        ),
        radius = radius * 1.55f,
        center = center,
    )

    val starPath = Path()
    val innerRadius = radius * 0.48f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val px = center.x + (r * cos(angle)).toFloat()
        val py = center.y + (r * sin(angle)).toFloat()
        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
    }
    starPath.close()

    drawPath(
        path = starPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFEF08A), StardustGoldBright, Color(0xFFF59E0B)),
            startY = center.y - radius,
            endY = center.y + radius,
        ),
    )
    drawPath(
        path = starPath,
        color = outlineColor,
        style = Stroke(width = 2.2f, join = StrokeJoin.Round),
    )

    // Cute shine highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = radius * 0.16f,
        center = Offset(center.x - radius * 0.18f, center.y - radius * 0.22f),
    )

    // Visible crescent bite mark on the left side facing Snowy's beak as bites are taken
    if (biteDepth > 0.14f) {
        drawCircle(
            color = Color(0xFFF9F7FE),
            radius = radius * (0.28f + 0.18f * biteDepth),
            center = Offset(center.x - radius * 0.72f, center.y - radius * 0.05f),
        )
    }
}

/**
 * Glowing Heart Vitamin for weekend VITAMINS tasks (replaces star), shrinking bite-by-bite as Snowy eats it.
 */
private fun DrawScope.drawShrinkingHeartVitamin(
    center: Offset,
    radius: Float,
    biteDepth: Float,
    outlineColor: Color,
) {
    // Soft rosy vitamin halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF472B6).copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = radius * 1.6f,
        ),
        radius = radius * 1.6f,
        center = center,
    )

    val heartPath = Path().apply {
        moveTo(center.x, center.y + radius * 0.92f)
        cubicTo(
            center.x - radius * 1.25f, center.y + radius * 0.22f,
            center.x - radius * 1.15f, center.y - radius * 0.88f,
            center.x, center.y - radius * 0.28f,
        )
        cubicTo(
            center.x + radius * 1.15f, center.y - radius * 0.88f,
            center.x + radius * 1.25f, center.y + radius * 0.22f,
            center.x, center.y + radius * 0.92f,
        )
        close()
    }

    drawPath(
        path = heartPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFDA4AF), Color(0xFFF43F5E), Color(0xFFEC4899)),
            startY = center.y - radius,
            endY = center.y + radius,
        ),
    )
    drawPath(
        path = heartPath,
        color = outlineColor,
        style = Stroke(width = 2.2f, join = StrokeJoin.Round),
    )

    // Glossy heart highlight
    drawOval(
        color = Color.White.copy(alpha = 0.65f),
        topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.48f),
        size = Size(radius * 0.34f, radius * 0.20f),
    )

    // Visible bite mark on the left lobe facing Snowy's beak as Snowy munches!
    if (biteDepth > 0.14f) {
        drawCircle(
            color = Color(0xFFF9F7FE),
            radius = radius * (0.28f + 0.18f * biteDepth),
            center = Offset(center.x - radius * 0.78f, center.y - radius * 0.08f),
        )
    }
}

private fun DrawScope.drawMiniHeart(
    center: Offset,
    size: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.8f)
        cubicTo(
            center.x - size * 1.1f, center.y + size * 0.1f,
            center.x - size * 0.9f, center.y - size * 0.8f,
            center.x, center.y - size * 0.25f,
        )
        cubicTo(
            center.x + size * 0.9f, center.y - size * 0.8f,
            center.x + size * 1.1f, center.y + size * 0.1f,
            center.x, center.y + size * 0.8f,
        )
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawRainbowPlayBall(
    center: Offset,
    radius: Float,
    outlineColor: Color,
) {
    // Rainbow gradient beach-ball sphere
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                RainbowCoral,
                RainbowPeach,
                RainbowSun,
                RainbowMint,
                RainbowSky,
                RainbowOrchid,
                RainbowCoral,
            ),
            center = center,
        ),
        radius = radius,
        center = center,
    )
    // Playful center white star dot + curved stripe lines
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = radius * 0.24f, center = center)
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = radius * 0.20f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
    )
    drawCircle(
        color = outlineColor,
        radius = radius,
        center = center,
        style = Stroke(width = 2.4f),
    )
}

/**
 * 12-Stage Weekly Growth Evolution Pop-Up Dialog:
 * Plays when 100% of the week's tasks are completed (or replayed from the Badges tab).
 * Animates smoothly from Stage 1 (Dreamy Egg) through hatching, baby owlet, wing sprout,
 * fledgling, all the way to Stage 12 (Bigger & Stronger Majestic Snowy with Star Crown!).
 */
@Composable
fun WeeklyEvolutionDialog(
    onDismiss: () -> Unit,
) {
    val stages = remember { SnowyGrowthStage.entries }
    var stageIndex by remember { mutableIntStateOf(0) }
    var replaySeed by remember { mutableIntStateOf(0) }

    LaunchedEffect(replaySeed) {
        stageIndex = 0
        for (i in 1 until stages.size) {
            delay(620L)
            stageIndex = i
        }
    }

    val activeStage = stages[stageIndex]
    val finished = stageIndex == stages.lastIndex

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CloudWhite,
            border = BorderStroke(2.8.dp, Brush.horizontalGradient(VividRainbowGradient)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .widthIn(max = 384.dp)
                .testTag("weekly_evolution_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.evolution_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepIndigoInk,
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Stage X / 12 badge pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (finished) ButtercreamGold else SoftLilac,
                    border = BorderStroke(
                        1.dp,
                        if (finished) StardustGold else EnchantedViolet.copy(alpha = 0.35f),
                    ),
                ) {
                    Text(
                        text = "Stage ${activeStage.stageNumber} / 12 · ${activeStage.displayName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepIndigoInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live animated 12-stage Snowy growth canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(212.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFF3E8FF), Color(0xFFFFFBF4)),
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    SnowyOwlCanvas(
                        mood = SnowyMood.WEEKEND_PLAY,
                        growthStage = activeStage,
                        size = 198.dp,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = activeStage.stageCaption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DeepIndigoInk,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 12-stage progress bar
                val growthRatio = (stageIndex + 1f) / stages.size.toFloat()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(SoftLilac),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(growthRatio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(VividRainbowGradient)),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (finished) {
                        TextButton(
                            onClick = { replaySeed++ },
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("replay_evolution_in_dialog_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(stringResource(R.string.action_replay))
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnchantedViolet,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("dismiss_evolution_dialog_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_hooray),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Daily Victory Dance Celebration Pop-Up Dialog:
 * Plays after the final task's Badge Earned cartoon completes.
 * Shows Snowy dancing joyfully at its current weekly growth stage with the exact message:
 * "Congratulations! All tasks completed."
 */
@Composable
fun DailyDanceCelebrationDialog(
    growthStage: SnowyGrowthStage,
    onReplayMelody: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CloudWhite,
            border = BorderStroke(2.8.dp, Brush.horizontalGradient(VividRainbowGradient)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .widthIn(max = 384.dp)
                .testTag("daily_dance_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = EnchantedViolet,
                        modifier = Modifier.size(22.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(24.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = RainbowCoral,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.daily_all_done_congrats),
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepIndigoInk,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFF3E8FF), Color(0xFFFFFBF4)),
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    SnowyOwlCanvas(
                        mood = SnowyMood.DANCING,
                        growthStage = growthStage,
                        size = 204.dp,
                        onTapSnowy = onReplayMelody,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onReplayMelody,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("replay_dance_melody_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(stringResource(R.string.action_dance_tune))
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnchantedViolet,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("dismiss_dance_dialog_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_yay),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
