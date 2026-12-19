package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class HeroSceneMeta(
    val badge: String,
    val title: String,
    val subtitle: String,
)

private val heroScenes = listOf(
    HeroSceneMeta(
        badge = "TRAIN TOGETHER • AT HOME",
        title = "Zero equipment. Pure momentum.",
        subtitle = "Guided bodyweight sessions crafted for real living rooms.",
    ),
    HeroSceneMeta(
        badge = "CONSISTENCY TRANSFORMS",
        title = "Stronger every week.",
        subtitle = "Track steady fat loss, streaks, and energy one session at a time.",
    ),
    HeroSceneMeta(
        badge = "FITPULSE • INTERVAL ENGINE",
        title = "Feel the rhythm. Own the burn.",
        subtitle = "Articulated form cues, voice coaching, and smart MET tracking.",
    ),
)

@Composable
fun AnimatedHeroShowcase(
    modifier: Modifier = Modifier,
) {
    var activeScene by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(4600L)
            activeScene = (activeScene + 1) % heroScenes.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hero_showcase")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hero_motion_phase",
    )
    val morphPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_morph_phase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(252.dp)
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Slate950, Slate900, Slate800)
                )
            ),
    ) {
        // Crossfading animated scenes
        AnimatedContent(
            targetState = activeScene,
            transitionSpec = { fadeIn(tween(800)) togetherWith fadeOut(tween(800)) },
            label = "hero_scene_crossfade",
            modifier = Modifier.fillMaxSize(),
        ) { sceneIndex ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (sceneIndex) {
                    0 -> drawHomeCrewScene(phase)
                    1 -> drawTransformationScene(morphPhase, phase)
                    else -> drawRhythmicMotionScene(phase)
                }
            }
        }

        // Classy dark-to-soft-scrim overlay for effortless headline readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x18020617),
                            Color(0x400F172A),
                            Color(0xD80F172A),
                        )
                    )
                ),
        )

        // Brand Mark Top-Left
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CoralPrimary)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "FITPULSE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = SurfaceWhite,
                )
            }
            Text(
                text = "HOME TRAINING",
                style = MaterialTheme.typography.labelSmall,
                color = SurfaceWhite.copy(alpha = 0.78f),
            )
        }

        // Scene caption + interactive dots at bottom
        val meta = heroScenes[activeScene]
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            AnimatedContent(
                targetState = meta,
                transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(450)) },
                label = "hero_caption",
            ) { current ->
                Column {
                    Text(
                        text = current.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SurfaceWhite,
                    )
                    Text(
                        text = current.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.85f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                heroScenes.indices.forEach { idx ->
                    val selected = idx == activeScene
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (selected) 26.dp else 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) CoralPrimary else SurfaceWhite.copy(alpha = 0.35f)
                            )
                            .clickable { activeScene = idx }
                            .testTag("hero_dot_$idx"),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHomeCrewScene(phase: Float) {
    val w = size.width
    val h = size.height
    val floorY = h * 0.66f
    val t = phase * 2f * PI.toFloat()
    val wave = (sin(t - PI.toFloat() / 2f) + 1f) / 2f

    // Ambient sunlit home studio window glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CoralPrimary.copy(alpha = 0.30f), Color.Transparent),
            center = Offset(w * 0.25f, h * 0.34f),
            radius = w * 0.45f,
        ),
        radius = w * 0.45f,
        center = Offset(w * 0.25f, h * 0.34f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(EmeraldAccent.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(w * 0.78f, h * 0.30f),
            radius = w * 0.42f,
        ),
        radius = w * 0.42f,
        center = Offset(w * 0.78f, h * 0.30f),
    )

    // Minimalist arched window frame background
    for (i in 0..2) {
        val left = w * (0.14f + i * 0.27f)
        drawRoundRect(
            color = SurfaceWhite.copy(alpha = 0.06f),
            topLeft = Offset(left, h * 0.14f),
            size = Size(w * 0.18f, h * 0.52f),
            cornerRadius = CornerRadius(40f, 40f),
        )
    }

    // Subtle glowing floor line
    drawLine(
        color = SurfaceWhite.copy(alpha = 0.18f),
        start = Offset(w * 0.08f, floorY),
        end = Offset(w * 0.92f, floorY),
        strokeWidth = 2.dp.toPx(),
    )

    // Left silhouette: Jumping Jacks
    drawHeroSilhouetteJack(Offset(w * 0.24f, floorY), h * 0.34f, wave, CoralPrimary)
    // Center silhouette: Squats (slightly larger focal figure)
    drawHeroSilhouetteSquat(Offset(w * 0.50f, floorY), h * 0.40f, wave, SurfaceWhite)
    // Right silhouette: High Knees
    drawHeroSilhouetteHighKnee(Offset(w * 0.76f, floorY), h * 0.34f, sin(t * 2f), EmeraldAccent)
}

private fun DrawScope.drawHeroSilhouetteJack(base: Offset, s: Float, p: Float, tint: Color) {
    val lift = sin(p * PI.toFloat()) * s * 0.09f
    val hip = Offset(base.x, base.y - s * 0.42f - lift)
    val sh = Offset(base.x, hip.y - s * 0.28f)
    val spread = s * (0.06f + p * 0.18f)
    val armAngle = (1.25f * (1f - p)) + (-1.15f * p)
    val aLen = s * 0.30f
    drawCircle(tint.copy(alpha = 0.95f), radius = s * 0.09f, center = Offset(sh.x, sh.y - s * 0.14f))
    drawLine(tint.copy(alpha = 0.9f), hip, sh, strokeWidth = s * 0.13f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x - cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen), strokeWidth = s * 0.065f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x + cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen), strokeWidth = s * 0.065f, cap = StrokeCap.Round)
    drawLine(tint, hip, Offset(base.x - spread, base.y - lift * 0.4f), strokeWidth = s * 0.075f, cap = StrokeCap.Round)
    drawLine(tint, hip, Offset(base.x + spread, base.y - lift * 0.4f), strokeWidth = s * 0.075f, cap = StrokeCap.Round)
}

private fun DrawScope.drawHeroSilhouetteSquat(base: Offset, s: Float, p: Float, tint: Color) {
    val drop = p * s * 0.16f
    val hip = Offset(base.x, base.y - s * 0.40f + drop)
    val sh = Offset(base.x, hip.y - s * 0.28f + drop * 0.1f)
    val kneeSpread = s * (0.08f + p * 0.10f)
    drawCircle(tint, radius = s * 0.095f, center = Offset(sh.x, sh.y - s * 0.14f))
    drawLine(tint, hip, sh, strokeWidth = s * 0.16f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x - s * 0.20f, sh.y + s * (0.20f - p * 0.18f)), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x + s * 0.20f, sh.y + s * (0.20f - p * 0.18f)), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
    drawLine(tint, hip, Offset(base.x - kneeSpread, base.y - s * 0.20f + drop * 0.3f), strokeWidth = s * 0.085f, cap = StrokeCap.Round)
    drawLine(tint, Offset(base.x - kneeSpread, base.y - s * 0.20f + drop * 0.3f), Offset(base.x - s * 0.10f, base.y), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
    drawLine(tint, hip, Offset(base.x + kneeSpread, base.y - s * 0.20f + drop * 0.3f), strokeWidth = s * 0.085f, cap = StrokeCap.Round)
    drawLine(tint, Offset(base.x + kneeSpread, base.y - s * 0.20f + drop * 0.3f), Offset(base.x + s * 0.10f, base.y), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawHeroSilhouetteHighKnee(base: Offset, s: Float, alt: Float, tint: Color) {
    val lift = alt.coerceAtLeast(0f)
    val hip = Offset(base.x, base.y - s * 0.42f - abs(alt) * s * 0.04f)
    val sh = Offset(base.x, hip.y - s * 0.28f)
    drawCircle(tint, radius = s * 0.09f, center = Offset(sh.x, sh.y - s * 0.14f))
    drawLine(tint, hip, sh, strokeWidth = s * 0.13f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x + s * (0.14f * -alt), sh.y + s * 0.18f), strokeWidth = s * 0.065f, cap = StrokeCap.Round)
    drawLine(tint, sh, Offset(sh.x + s * (0.14f * alt), sh.y + s * 0.18f), strokeWidth = s * 0.065f, cap = StrokeCap.Round)
    val fKnee = Offset(base.x + s * 0.14f * lift, hip.y + s * (0.20f - 0.16f * lift))
    drawLine(tint, hip, fKnee, strokeWidth = s * 0.075f, cap = StrokeCap.Round)
    drawLine(tint, fKnee, Offset(fKnee.x - s * 0.03f, base.y - s * 0.18f * lift), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
    drawLine(tint, hip, Offset(base.x - s * 0.05f, base.y), strokeWidth = s * 0.075f, cap = StrokeCap.Round)
}

/**
 * Tasteful, uplifting transformation visual:
 * morphs smoothly from a heavier relaxed posture -> energized movement -> leaner upright posture.
 */
private fun DrawScope.drawTransformationScene(morph: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val floorY = h * 0.67f
    val s = h * 0.44f

    // Warm coral-to-emerald horizon glow
    val glowColor = if (morph < 0.5f) CoralPrimary else EmeraldAccent
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(cx, h * 0.40f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(cx, h * 0.40f),
    )

    // Ascending progress arc behind athlete
    val arcPath = Path().apply {
        moveTo(w * 0.12f, floorY - 6f)
        quadraticTo(cx, floorY - s * (0.85f + morph * 0.25f), w * 0.88f, h * 0.18f)
    }
    drawPath(
        path = arcPath,
        brush = Brush.horizontalGradient(listOf(CoralPrimary.copy(alpha = 0.4f), EmeraldAccent)),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
    )

    // Three subtle ghosted stages (left = start heavier frame, center = active morph, right = energized leaner frame)
    drawTransformationFigure(
        base = Offset(w * 0.25f, floorY),
        scale = s * 0.84f,
        leanFactor = 0f,
        color = SurfaceWhite.copy(alpha = 0.24f),
        armsUp = 0.05f,
    )
    drawTransformationFigure(
        base = Offset(cx, floorY),
        scale = s,
        leanFactor = morph,
        color = if (morph > 0.55f) EmeraldAccent.copy(alpha = 0.96f) else CoralPrimary.copy(alpha = 0.95f),
        armsUp = morph * 0.85f + sin(pulse * 2f * PI.toFloat()) * 0.08f,
    )
    drawTransformationFigure(
        base = Offset(w * 0.75f, floorY),
        scale = s * 0.88f,
        leanFactor = 1f,
        color = EmeraldAccent.copy(alpha = 0.34f),
        armsUp = 0.9f,
    )

    drawLine(
        color = SurfaceWhite.copy(alpha = 0.2f),
        start = Offset(w * 0.08f, floorY),
        end = Offset(w * 0.92f, floorY),
        strokeWidth = 2.dp.toPx(),
    )
}

private fun DrawScope.drawTransformationFigure(
    base: Offset,
    scale: Float,
    leanFactor: Float, // 0 = heavier starting frame, 1 = leaner athletic frame
    color: Color,
    armsUp: Float,
) {
    val torsoWidth = scale * (0.28f - leanFactor * 0.12f) // smooth belly/waist taper
    val hipWidth = scale * (0.12f - leanFactor * 0.04f)
    val shoulderDrop = (1f - leanFactor) * scale * 0.04f
    val heightBoost = leanFactor * scale * 0.06f

    val hipY = base.y - scale * 0.42f - heightBoost * 0.3f
    val shY = hipY - scale * 0.27f + shoulderDrop - heightBoost * 0.5f
    val headCenter = Offset(base.x, shY - scale * 0.13f)

    // Head
    drawCircle(color = color, radius = scale * 0.09f, center = headCenter)

    // Rounded torso / midsection morph
    drawRoundRect(
        color = color,
        topLeft = Offset(base.x - torsoWidth / 2f, shY),
        size = Size(torsoWidth, hipY - shY + scale * 0.04f),
        cornerRadius = CornerRadius(torsoWidth * 0.5f, torsoWidth * 0.5f),
    )

    // Legs
    val legStroke = scale * (0.095f - leanFactor * 0.025f)
    drawLine(color, Offset(base.x - hipWidth, hipY), Offset(base.x - scale * 0.09f, base.y), strokeWidth = legStroke, cap = StrokeCap.Round)
    drawLine(color, Offset(base.x + hipWidth, hipY), Offset(base.x + scale * 0.09f, base.y), strokeWidth = legStroke, cap = StrokeCap.Round)

    // Arms rising smoothly with energy
    val armStroke = scale * (0.072f - leanFactor * 0.015f)
    val armAngle = (1.15f * (1f - armsUp)) + (-0.95f * armsUp)
    val armLen = scale * 0.29f
    drawLine(
        color,
        Offset(base.x - torsoWidth * 0.44f, shY + scale * 0.05f),
        Offset(base.x - torsoWidth * 0.44f - cos(armAngle) * armLen, shY + scale * 0.05f + sin(armAngle) * armLen),
        strokeWidth = armStroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(base.x + torsoWidth * 0.44f, shY + scale * 0.05f),
        Offset(base.x + torsoWidth * 0.44f + cos(armAngle) * armLen, shY + scale * 0.05f + sin(armAngle) * armLen),
        strokeWidth = armStroke,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawRhythmicMotionScene(phase: Float) {
    val w = size.width
    val h = size.height
    val t = phase * 2f * PI.toFloat()

    // Diagonal kinetic ribbons
    for (i in 0..4) {
        val shift = (phase * 120f + i * 70f) % (w * 1.4f)
        drawLine(
            color = if (i % 2 == 0) CoralPrimary.copy(alpha = 0.22f) else EmeraldAccent.copy(alpha = 0.18f),
            start = Offset(shift - 180f, h),
            end = Offset(shift + 90f, 0f),
            strokeWidth = (6f + i * 2.5f).dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Center breathing pulse rings
    val rPulse = 1f + sin(t) * 0.12f
    val center = Offset(w * 0.50f, h * 0.39f)
    drawCircle(CoralPrimary.copy(alpha = 0.15f), radius = h * 0.32f * rPulse, center = center)
    drawCircle(EmeraldAccent.copy(alpha = 0.22f), radius = h * 0.20f * rPulse, center = center)

    // Athletic heartbeat ECG wave across showcase
    val ecg = Path()
    val midY = h * 0.40f
    val steps = 60
    for (i in 0..steps) {
        val x = (i.toFloat() / steps) * w
        val nx = (i.toFloat() / steps - phase + 1f) % 1f
        val spike = when {
            nx in 0.42f..0.46f -> -h * 0.18f * sin(((nx - 0.42f) / 0.04f) * PI.toFloat())
            nx in 0.46f..0.50f -> h * 0.13f * sin(((nx - 0.46f) / 0.04f) * PI.toFloat())
            nx in 0.50f..0.55f -> -h * 0.07f * sin(((nx - 0.50f) / 0.05f) * PI.toFloat())
            else -> sin((i * 0.45f) + t) * 4f
        }
        val y = midY + spike
        if (i == 0) ecg.moveTo(x, y) else ecg.lineTo(x, y)
    }
    drawPath(
        path = ecg,
        brush = Brush.horizontalGradient(listOf(CoralPrimary, SurfaceWhite, EmeraldAccent)),
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
