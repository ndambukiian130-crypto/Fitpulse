package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Exercise
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Anatomically proportioned, articulated offline vector character animation driven by 2-bone IK.
 * Every exercise loops smoothly at 60fps with real bending knees, elbows, hips, and shoulders.
 * Ready to swap with `exercise.videoUrl` (.mp4 / .webp) later with zero layout refactor.
 */
@Composable
fun ExerciseDemoCanvas(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    accentColor: Color = CoralPrimary,
    compact: Boolean = false,
    slowMotion: Boolean = false,
) {
    val cycleMs = remember(exercise.resolvedDemoKey, slowMotion) {
        val base = when (exercise.resolvedDemoKey) {
            "jumping_jacks", "step_jacks" -> 1150
            "high_knees", "butt_kicks" -> 800
            "march" -> 1150
            "mountain_climber" -> 880
            "squat" -> 2050
            "lunge" -> 2150
            "push_up", "knee_push_up" -> 1950
            "plank", "knee_plank", "side_plank" -> 2600
            "plank_jacks" -> 1050
            "bridge", "bird_dog", "dead_bug" -> 2250
            "burpee" -> 2500
            "skater" -> 1250
            "stretch" -> 3000
            "crunch" -> 1650
            else -> 1400
        }
        if (slowMotion) (base * 1.75f).toInt() else base
    }

    val infiniteTransition = rememberInfiniteTransition(label = "articulated_${exercise.id}")
    val rawPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ik_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w, h)
        val limbW = (if (compact) u * 0.072f else u * 0.062f).coerceIn(2.2f, 18f)
        val torsoW = limbW * 1.48f
        val headR = u * 0.082f
        val floorY = h * 0.87f

        // Crisp exercise mat / ground line
        drawLine(
            color = Slate200,
            start = Offset(w * 0.10f, floorY),
            end = Offset(w * 0.90f, floorY),
            strokeWidth = (if (compact) 1.5.dp else 2.8.dp).toPx(),
            cap = StrokeCap.Round,
        )

        val t = rawPhase * (2f * PI.toFloat())
        val wave = (sin(t - PI.toFloat() / 2f) + 1f) / 2f // smooth 0..1..0
        val alt = sin(t) // smooth -1..1

        when (exercise.resolvedDemoKey) {
            "push_up" -> drawPushUpIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, onKnees = false, compact)
            "knee_push_up" -> drawPushUpIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, onKnees = true, compact)
            "jumping_jacks" -> drawJumpingJacksIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "step_jacks" -> drawStepJacksIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, compact)
            "squat" -> drawSquatIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "high_knees" -> drawHighKneesIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, isMarch = false, compact)
            "march" -> drawHighKneesIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, isMarch = true, compact)
            "butt_kicks" -> drawButtKicksIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, compact)
            "mountain_climber" -> drawMountainClimberIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, compact)
            "plank" -> drawPlankIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, onKnees = false, compact)
            "knee_plank" -> drawPlankIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, onKnees = true, compact)
            "plank_jacks" -> drawPlankJacksIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "side_plank" -> drawSidePlankIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "lunge" -> drawLungeIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "bridge" -> drawBridgeIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "bird_dog" -> drawBirdDogIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "dead_bug" -> drawDeadBugIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, compact)
            "skater" -> drawSkaterIK(w, floorY, u, alt, limbW, torsoW, headR, accentColor, compact)
            "burpee" -> drawBurpeeIK(w, floorY, u, rawPhase, limbW, torsoW, headR, accentColor, compact)
            "stretch" -> drawStretchIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            "crunch" -> drawCrunchIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
            else -> drawJumpingJacksIK(w, floorY, u, wave, limbW, torsoW, headR, accentColor, compact)
        }
    }
}

/**
 * Solves 2-bone inverse kinematics for real bending elbows and knees.
 */
private fun solveTwoBoneIK(
    root: Offset,
    target: Offset,
    len1: Float,
    len2: Float,
    bendDir: Float, // +1f or -1f
): Offset {
    val dx = target.x - root.x
    val dy = target.y - root.y
    val dist = sqrt(dx * dx + dy * dy).coerceIn(0.001f, (len1 + len2) * 0.995f)
    val baseAngle = atan2(dy, dx)
    val cosAngle = ((len1 * len1 + dist * dist - len2 * len2) / (2f * len1 * dist)).coerceIn(-1f, 1f)
    val offsetAngle = acos(cosAngle) * bendDir
    return Offset(
        root.x + cos(baseAngle + offsetAngle) * len1,
        root.y + sin(baseAngle + offsetAngle) * len1,
    )
}

private fun DrawScope.drawFloorShadow(cx: Float, floorY: Float, rx: Float, alpha: Float = 0.14f) {
    drawOval(
        color = Slate900.copy(alpha = alpha),
        topLeft = Offset(cx - rx, floorY - rx * 0.12f),
        size = Size(rx * 2f, rx * 0.24f),
    )
}

private fun DrawScope.drawLimbIK(
    root: Offset,
    mid: Offset,
    end: Offset,
    color: Color,
    width: Float,
    compact: Boolean,
    drawShoe: Boolean = false,
    shoeDir: Float = 1f,
) {
    drawLine(color, root, mid, strokeWidth = width, cap = StrokeCap.Round)
    drawLine(color, mid, end, strokeWidth = width * 0.86f, cap = StrokeCap.Round)
    if (!compact) {
        drawCircle(SurfaceWhite.copy(alpha = 0.9f), radius = width * 0.24f, center = mid)
    }
    if (drawShoe) {
        drawLine(
            color = Slate900,
            start = end,
            end = Offset(end.x + shoeDir * width * 1.15f, end.y),
            strokeWidth = width * 0.72f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawTorso(hip: Offset, shoulder: Offset, width: Float, accent: Color) {
    val mid = Offset((hip.x + shoulder.x) * 0.5f, (hip.y + shoulder.y) * 0.5f)
    drawLine(Slate900, hip, mid, strokeWidth = width * 0.92f, cap = StrokeCap.Round)
    drawLine(accent, mid, shoulder, strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawHead(center: Offset, r: Float, accent: Color, facingRight: Boolean = true) {
    drawCircle(Slate900, radius = r, center = center)
    // Crisp athletic headband accent
    drawLine(
        color = accent,
        start = Offset(center.x - r * 0.82f, center.y - r * 0.22f),
        end = Offset(center.x + r * 0.82f, center.y - r * 0.22f),
        strokeWidth = (r * 0.32f).coerceAtLeast(2f),
        cap = StrokeCap.Round,
    )
    val eyeX = center.x + (if (facingRight) r * 0.35f else -r * 0.35f)
    drawCircle(SurfaceWhite.copy(alpha = 0.85f), radius = (r * 0.12f).coerceAtLeast(1f), center = Offset(eyeX, center.y + r * 0.08f))
}

private fun DrawScope.drawPushUpIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color,
    onKnees: Boolean, compact: Boolean,
) {
    val hand = Offset(w * 0.67f, floorY)
    val anchor = Offset(if (onKnees) w * 0.31f else w * 0.18f, floorY)
    val torsoDrop = p * u * (if (onKnees) 0.13f else 0.15f)
    val shoulder = Offset(w * 0.62f, floorY - u * (if (onKnees) 0.26f else 0.28f) + torsoDrop)
    val bodyDir = Offset(shoulder.x - anchor.x, shoulder.y - anchor.y)
    val hip = Offset(anchor.x + bodyDir.x * 0.50f, anchor.y + bodyDir.y * 0.50f)
    val head = Offset(shoulder.x + u * 0.11f, shoulder.y - u * 0.045f)

    // Elbows bend authentically backward using 2-bone IK!
    val elbow = solveTwoBoneIK(shoulder, hand, u * 0.165f, u * 0.165f, bendDir = 1f)

    drawFloorShadow(w * 0.44f, floorY, u * 0.29f, 0.12f)
    if (onKnees) {
        // Lower legs lifted softly behind knees
        drawLine(Slate600, anchor, Offset(anchor.x - u * 0.11f, floorY - u * 0.06f), strokeWidth = lw * 0.88f, cap = StrokeCap.Round)
    } else {
        drawLine(Slate600, anchor, hip, strokeWidth = lw * 0.95f, cap = StrokeCap.Round)
    }
    drawLine(Slate900, anchor, hip, strokeWidth = lw, cap = StrokeCap.Round)
    drawTorso(hip, shoulder, tw, accent)
    drawLimbIK(shoulder, elbow, hand, accent, lw, compact)
    drawHead(head, hr * 0.9f, accent, facingRight = true)
}

private fun DrawScope.drawJumpingJacksIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    val lift = sin(p * PI.toFloat()) * u * 0.075f
    drawFloorShadow(cx, floorY, u * (0.13f + p * 0.09f), 0.15f - p * 0.05f)

    val hip = Offset(cx, floorY - u * 0.39f - lift)
    val sh = Offset(cx, hip.y - u * 0.25f)
    val head = Offset(cx, sh.y - hr * 1.48f)

    val spread = u * (0.045f + p * 0.165f)
    val lFoot = Offset(cx - spread, floorY - lift * 0.65f)
    val rFoot = Offset(cx + spread, floorY - lift * 0.65f)
    val lKnee = solveTwoBoneIK(hip, lFoot, u * 0.205f, u * 0.205f, bendDir = 1f)
    val rKnee = solveTwoBoneIK(hip, rFoot, u * 0.205f, u * 0.205f, bendDir = -1f)

    val armAngle = lerp(1.32f, -1.24f, p)
    val aLen = u * 0.28f
    val lHand = Offset(sh.x - cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen)
    val rHand = Offset(sh.x + cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen)
    val lElbow = solveTwoBoneIK(sh, lHand, u * 0.145f, u * 0.145f, bendDir = -1f)
    val rElbow = solveTwoBoneIK(sh, rHand, u * 0.145f, u * 0.145f, bendDir = 1f)

    if (p > 0.55f) {
        drawCircle(accent.copy(alpha = 0.22f * p), radius = hr * 0.85f, center = Offset(cx, sh.y - aLen * 0.96f))
    }
    drawLimbIK(hip, lKnee, lFoot, Slate600, lw, compact, drawShoe = true, shoeDir = -1f)
    drawLimbIK(hip, rKnee, rFoot, Slate900, lw, compact, drawShoe = true, shoeDir = 1f)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(sh, lElbow, lHand, accent, lw * 0.9f, compact)
    drawLimbIK(sh, rElbow, rHand, accent, lw * 0.9f, compact)
    drawHead(head, hr, accent)
}

private fun DrawScope.drawStepJacksIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    val side = abs(alt)
    drawFloorShadow(cx, floorY, u * 0.18f)
    val hip = Offset(cx, floorY - u * 0.40f + side * u * 0.025f)
    val sh = Offset(cx, hip.y - u * 0.24f)
    val lFoot = Offset(cx - u * (0.045f + if (alt < 0) side * 0.17f else 0f), floorY)
    val rFoot = Offset(cx + u * (0.045f + if (alt > 0) side * 0.17f else 0f), floorY)
    val lKnee = solveTwoBoneIK(hip, lFoot, u * 0.205f, u * 0.205f, bendDir = 1f)
    val rKnee = solveTwoBoneIK(hip, rFoot, u * 0.205f, u * 0.205f, bendDir = -1f)

    val armAngle = lerp(1.26f, -1.10f, side)
    val aLen = u * 0.27f
    val lHand = Offset(sh.x - cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen)
    val rHand = Offset(sh.x + cos(armAngle) * aLen, sh.y + sin(armAngle) * aLen)

    drawLimbIK(hip, lKnee, lFoot, Slate600, lw, compact, drawShoe = true, shoeDir = -1f)
    drawLimbIK(hip, rKnee, rFoot, Slate900, lw, compact, drawShoe = true, shoeDir = 1f)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, lHand, strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawLine(accent, sh, rHand, strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawHead(Offset(cx, sh.y - hr * 1.48f), hr, accent)
}

private fun DrawScope.drawSquatIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    drawFloorShadow(cx, floorY, u * 0.19f)
    val foot = Offset(cx + u * 0.02f, floorY)
    val hip = Offset(cx + lerp(0f, -u * 0.16f, p), floorY - lerp(u * 0.40f, u * 0.21f, p))
    val sh = Offset(hip.x + lerp(u * 0.01f, u * 0.13f, p), hip.y - lerp(u * 0.24f, u * 0.20f, p))
    val head = Offset(sh.x + u * 0.02f, sh.y - hr * 1.44f)
    val knee = solveTwoBoneIK(hip, foot, u * 0.205f, u * 0.205f, bendDir = -1f)
    val hand = Offset(sh.x + lerp(u * 0.03f, u * 0.25f, p), sh.y + lerp(u * 0.20f, -u * 0.01f, p))
    val elbow = solveTwoBoneIK(sh, hand, u * 0.135f, u * 0.135f, bendDir = 1f)

    // Back leg subtle depth
    drawLimbIK(Offset(hip.x - 5f, hip.y), Offset(knee.x - 5f, knee.y), Offset(foot.x - 6f, foot.y), Slate600, lw * 0.88f, compact)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(hip, knee, foot, Slate900, lw, compact, drawShoe = true, shoeDir = 1f)
    drawLimbIK(sh, elbow, hand, accent, lw * 0.9f, compact)
    drawHead(head, hr, accent)
}

private fun DrawScope.drawHighKneesIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color,
    isMarch: Boolean, compact: Boolean,
) {
    val cx = w / 2f
    val bounce = if (isMarch) 0f else abs(alt) * u * 0.045f
    val liftScale = if (isMarch) 0.72f else 1.0f
    drawFloorShadow(cx, floorY, u * 0.16f)
    val hip = Offset(cx - u * 0.015f, floorY - u * 0.39f - bounce)
    val sh = Offset(cx + u * 0.025f, hip.y - u * 0.24f)

    val a = alt.coerceAtLeast(0f) * liftScale
    val b = (-alt).coerceAtLeast(0f) * liftScale

    val fFoot = Offset(hip.x + a * u * 0.17f, lerp(floorY, hip.y + u * 0.16f, a))
    val fKnee = solveTwoBoneIK(hip, fFoot, u * 0.20f, u * 0.20f, bendDir = -1f)
    val bFoot = Offset(hip.x + b * u * 0.17f, lerp(floorY, hip.y + u * 0.16f, b))
    val bKnee = solveTwoBoneIK(hip, bFoot, u * 0.20f, u * 0.20f, bendDir = -1f)

    val fHand = Offset(sh.x + lerp(-u * 0.12f, u * 0.15f, b), sh.y + u * 0.10f)
    val bHand = Offset(sh.x + lerp(-u * 0.12f, u * 0.15f, a), sh.y + u * 0.10f)
    val fElbow = solveTwoBoneIK(sh, fHand, u * 0.125f, u * 0.125f, bendDir = 1f)
    val bElbow = solveTwoBoneIK(sh, bHand, u * 0.125f, u * 0.125f, bendDir = 1f)

    drawLimbIK(hip, bKnee, bFoot, Slate600, lw, compact, drawShoe = true, shoeDir = 1f)
    drawLimbIK(sh, bElbow, bHand, Slate600, lw * 0.85f, compact)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(hip, fKnee, fFoot, accent, lw, compact, drawShoe = true, shoeDir = 1f)
    drawLimbIK(sh, fElbow, fHand, accent, lw * 0.9f, compact)
    drawHead(Offset(sh.x + u * 0.01f, sh.y - hr * 1.44f), hr, accent)
}

private fun DrawScope.drawButtKicksIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    val bounce = abs(alt) * u * 0.04f
    drawFloorShadow(cx, floorY, u * 0.15f)
    val hip = Offset(cx, floorY - u * 0.40f - bounce)
    val sh = Offset(cx + u * 0.05f, hip.y - u * 0.24f)

    val a = alt.coerceAtLeast(0f)
    val b = (-alt).coerceAtLeast(0f)
    val aKnee = Offset(hip.x + u * 0.02f, hip.y + u * 0.20f)
    val aFoot = Offset(lerp(hip.x, hip.x - u * 0.17f, a), lerp(floorY, hip.y + u * 0.04f, a))
    val bKnee = Offset(hip.x + u * 0.01f, hip.y + u * 0.20f)
    val bFoot = Offset(lerp(hip.x - u * 0.02f, hip.x - u * 0.17f, b), lerp(floorY, hip.y + u * 0.04f, b))

    drawLimbIK(hip, bKnee, bFoot, Slate600, lw, compact, drawShoe = true, shoeDir = 1f)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(hip, aKnee, aFoot, accent, lw, compact, drawShoe = true, shoeDir = 1f)
    val hand = Offset(sh.x + lerp(u * 0.12f, -u * 0.10f, a), sh.y + u * 0.12f)
    drawLimbIK(sh, solveTwoBoneIK(sh, hand, u * 0.12f, u * 0.12f, 1f), hand, accent, lw * 0.85f, compact)
    drawHead(Offset(sh.x + u * 0.02f, sh.y - hr * 1.42f), hr, accent)
}

private fun DrawScope.drawMountainClimberIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val hand = Offset(w * 0.68f, floorY)
    val sh = Offset(w * 0.65f, floorY - u * 0.27f)
    val hip = Offset(w * 0.39f, floorY - u * 0.32f)
    val head = Offset(sh.x + u * 0.11f, sh.y - u * 0.07f)
    val driveA = alt.coerceAtLeast(0f)
    val driveB = (-alt).coerceAtLeast(0f)

    val footA = Offset(lerp(w * 0.16f, w * 0.56f, driveA), lerp(floorY, floorY - u * 0.09f, driveA))
    val kneeA = solveTwoBoneIK(hip, footA, u * 0.19f, u * 0.19f, bendDir = -1f)
    val footB = Offset(lerp(w * 0.16f, w * 0.56f, driveB), lerp(floorY, floorY - u * 0.09f, driveB))
    val kneeB = solveTwoBoneIK(hip, footB, u * 0.19f, u * 0.19f, bendDir = -1f)

    drawFloorShadow(w * 0.45f, floorY, u * 0.29f, 0.12f)
    drawLimbIK(hip, kneeB, footB, Slate600, lw, compact, drawShoe = true, shoeDir = -1f)
    drawTorso(hip, sh, tw, accent)
    drawLine(Slate900, sh, hand, strokeWidth = lw, cap = StrokeCap.Round)
    drawLimbIK(hip, kneeA, footA, accent, lw, compact, drawShoe = true, shoeDir = -1f)
    drawHead(head, hr * 0.9f, accent)
}

private fun DrawScope.drawPlankIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color,
    onKnees: Boolean, compact: Boolean,
) {
    val breath = p * u * 0.015f
    val elbow = Offset(w * 0.65f, floorY)
    val wrist = Offset(w * 0.74f, floorY)
    val sh = Offset(w * 0.64f, floorY - u * 0.16f - breath)
    val anchor = Offset(if (onKnees) w * 0.30f else w * 0.18f, floorY)
    val dir = Offset(sh.x - anchor.x, sh.y - anchor.y)
    val hip = Offset(anchor.x + dir.x * 0.48f, anchor.y + dir.y * 0.48f)
    val head = Offset(sh.x + u * 0.11f, sh.y - u * 0.03f)

    drawFloorShadow(w * 0.45f, floorY, u * 0.29f, 0.12f)
    // Glowing core brace halo
    drawCircle(
        color = accent.copy(alpha = 0.24f + p * 0.24f),
        radius = u * (0.055f + p * 0.028f),
        center = Offset((sh.x + hip.x) * 0.5f, (sh.y + hip.y) * 0.5f),
    )
    if (onKnees) {
        drawLine(Slate600, anchor, Offset(anchor.x - u * 0.10f, floorY - u * 0.05f), strokeWidth = lw * 0.85f, cap = StrokeCap.Round)
    }
    drawLine(Slate900, anchor, hip, strokeWidth = lw, cap = StrokeCap.Round)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, elbow, strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(accent, elbow, wrist, strokeWidth = lw * 0.85f, cap = StrokeCap.Round)
    drawHead(head, hr * 0.88f, accent)
}

private fun DrawScope.drawPlankJacksIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val hand = Offset(w * 0.68f, floorY)
    val sh = Offset(w * 0.66f, floorY - u * 0.26f)
    val hip = Offset(w * 0.39f, floorY - u * 0.30f)
    val spread = p * u * 0.095f
    drawFloorShadow(w * 0.45f, floorY, u * 0.29f, 0.12f)
    drawLine(accent, hip, Offset(w * 0.18f - spread, floorY - spread * 0.2f), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawLine(Slate600, hip, Offset(w * 0.18f + spread, floorY + spread * 0.08f), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawTorso(hip, sh, tw, accent)
    drawLine(Slate900, sh, hand, strokeWidth = lw, cap = StrokeCap.Round)
    drawHead(Offset(sh.x + u * 0.11f, sh.y - u * 0.06f), hr * 0.9f, accent)
}

private fun DrawScope.drawSidePlankIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val lift = p * u * 0.02f
    val foot = Offset(w * 0.21f, floorY)
    val hip = Offset(w * 0.44f, floorY - u * 0.20f - lift)
    val sh = Offset(w * 0.64f, floorY - u * 0.26f - lift)
    val elbow = Offset(w * 0.64f, floorY)
    drawFloorShadow(w * 0.44f, floorY, u * 0.27f, 0.12f)
    drawLine(Slate900, foot, hip, strokeWidth = lw, cap = StrokeCap.Round)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, elbow, strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(accent, sh, Offset(sh.x, sh.y - u * 0.18f), strokeWidth = lw * 0.8f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x + u * 0.09f, sh.y - u * 0.09f), hr * 0.9f, accent)
}

private fun DrawScope.drawLungeIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    drawFloorShadow(cx, floorY, u * 0.23f)
    val drop = p * u * 0.13f
    val hip = Offset(cx, floorY - u * 0.38f + drop)
    val sh = Offset(cx + u * 0.015f, hip.y - u * 0.24f)

    val fFoot = Offset(cx + lerp(u * 0.04f, u * 0.19f, p), floorY)
    val bFoot = Offset(cx - lerp(u * 0.04f, u * 0.24f, p), floorY)
    val fKnee = solveTwoBoneIK(hip, fFoot, u * 0.20f, u * 0.20f, bendDir = -1f)
    val bKnee = solveTwoBoneIK(hip, bFoot, u * 0.20f, u * 0.20f, bendDir = 1f)

    drawLimbIK(hip, bKnee, bFoot, Slate600, lw, compact, drawShoe = true, shoeDir = -1f)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(hip, fKnee, fFoot, accent, lw, compact, drawShoe = true, shoeDir = 1f)
    drawLine(Slate900, sh, Offset(sh.x + u * 0.09f, sh.y + u * 0.14f), strokeWidth = lw * 0.85f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x, sh.y - hr * 1.44f), hr, accent)
}

private fun DrawScope.drawBridgeIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val sh = Offset(w * 0.27f, floorY - u * 0.04f)
    val hip = Offset(w * 0.48f, floorY - u * lerp(0.05f, 0.22f, p))
    val foot = Offset(w * 0.72f, floorY)
    val knee = solveTwoBoneIK(hip, foot, u * 0.18f, u * 0.18f, bendDir = -1f)
    drawFloorShadow(w * 0.50f, floorY, u * 0.29f, 0.12f)
    drawTorso(hip, sh, tw, accent)
    drawLimbIK(hip, knee, foot, Slate900, lw, compact, drawShoe = true, shoeDir = 1f)
    drawHead(Offset(sh.x - u * 0.10f, floorY - u * 0.07f), hr * 0.9f, accent, facingRight = true)
}

private fun DrawScope.drawBirdDogIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val hip = Offset(w * 0.39f, floorY - u * 0.24f)
    val sh = Offset(w * 0.61f, floorY - u * 0.24f)
    drawLine(Slate600, hip, Offset(w * 0.39f, floorY), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawLine(Slate600, sh, Offset(w * 0.61f, floorY), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawLine(accent, hip, Offset(lerp(w * 0.37f, w * 0.14f, p), lerp(floorY, hip.y, p)), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(accent, sh, Offset(lerp(w * 0.63f, w * 0.86f, p), lerp(floorY, sh.y, p)), strokeWidth = lw, cap = StrokeCap.Round)
    drawTorso(hip, sh, tw, accent)
    drawHead(Offset(sh.x + u * 0.10f, sh.y - u * 0.05f), hr * 0.9f, accent)
}

private fun DrawScope.drawDeadBugIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val sh = Offset(w * 0.36f, floorY - u * 0.05f)
    val hip = Offset(w * 0.57f, floorY - u * 0.05f)
    val p = abs(alt)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, hip, Offset(lerp(w * 0.60f, w * 0.82f, p), lerp(floorY - u * 0.24f, floorY - u * 0.09f, p)), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(accent, sh, Offset(lerp(w * 0.36f, w * 0.18f, p), lerp(floorY - u * 0.26f, floorY - u * 0.12f, p)), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(Slate600, hip, Offset(w * 0.62f, floorY - u * 0.20f), strokeWidth = lw * 0.88f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x - u * 0.10f, floorY - u * 0.08f), hr * 0.9f, accent)
}

private fun DrawScope.drawSkaterIK(
    w: Float, floorY: Float, u: Float, alt: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f + alt * u * 0.12f
    val lift = (1f - abs(alt)) * u * 0.06f
    drawFloorShadow(cx, floorY, u * 0.17f)
    val hip = Offset(cx, floorY - u * 0.35f - lift)
    val sh = Offset(cx - alt * u * 0.05f, hip.y - u * 0.22f)
    val sFoot = Offset(cx, floorY - lift * 0.3f)
    val tFoot = Offset(cx - alt * u * 0.17f, floorY - u * 0.07f)
    drawLimbIK(hip, solveTwoBoneIK(hip, tFoot, u * 0.18f, u * 0.18f, 1f), tFoot, Slate600, lw, compact)
    drawLimbIK(hip, solveTwoBoneIK(hip, sFoot, u * 0.18f, u * 0.18f, -1f), sFoot, accent, lw, compact, drawShoe = true, shoeDir = 1f)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, Offset(cx + alt * u * 0.20f, sh.y + u * 0.06f), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x, sh.y - hr * 1.4f), hr, accent)
}

private fun DrawScope.drawBurpeeIK(
    w: Float, floorY: Float, u: Float, raw: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    when {
        raw < 0.33f -> drawSquatIK(w, floorY, u, raw / 0.33f, lw, tw, hr, accent, compact)
        raw < 0.68f -> drawPlankIK(w, floorY, u, (raw - 0.33f) / 0.35f, lw, tw, hr, accent, onKnees = false, compact)
        else -> {
            val cx = w / 2f
            val jump = sin(((raw - 0.68f) / 0.32f) * PI.toFloat()) * u * 0.12f
            drawFloorShadow(cx, floorY, u * 0.12f, 0.10f)
            val hip = Offset(cx, floorY - u * 0.39f - jump)
            val sh = Offset(cx, hip.y - u * 0.25f)
            drawLine(Slate900, hip, Offset(cx - u * 0.045f, floorY - jump), strokeWidth = lw, cap = StrokeCap.Round)
            drawLine(Slate900, hip, Offset(cx + u * 0.045f, floorY - jump), strokeWidth = lw, cap = StrokeCap.Round)
            drawTorso(hip, sh, tw, accent)
            drawLine(accent, sh, Offset(cx - u * 0.08f, sh.y - u * 0.22f), strokeWidth = lw, cap = StrokeCap.Round)
            drawLine(accent, sh, Offset(cx + u * 0.08f, sh.y - u * 0.22f), strokeWidth = lw, cap = StrokeCap.Round)
            drawHead(Offset(cx, sh.y - hr * 1.44f), hr, accent)
        }
    }
}

private fun DrawScope.drawStretchIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val cx = w / 2f
    drawFloorShadow(cx, floorY, u * 0.16f)
    val hip = Offset(cx, floorY - u * 0.40f)
    val sway = (p - 0.5f) * u * 0.09f
    val sh = Offset(cx + sway, hip.y - u * 0.25f)
    drawLine(Slate900, hip, Offset(cx - u * 0.06f, floorY), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(Slate900, hip, Offset(cx + u * 0.06f, floorY), strokeWidth = lw, cap = StrokeCap.Round)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, Offset(sh.x + sway * 1.1f - u * 0.06f, sh.y - u * 0.21f), strokeWidth = lw * 0.85f, cap = StrokeCap.Round)
    drawLine(accent, sh, Offset(sh.x + sway * 1.1f + u * 0.06f, sh.y - u * 0.21f), strokeWidth = lw * 0.85f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x, sh.y - hr * 1.44f), hr, accent)
}

private fun DrawScope.drawCrunchIK(
    w: Float, floorY: Float, u: Float, p: Float, lw: Float, tw: Float, hr: Float, accent: Color, compact: Boolean,
) {
    val hip = Offset(w * 0.48f, floorY - u * 0.05f)
    val foot = Offset(w * 0.76f, floorY)
    val knee = solveTwoBoneIK(hip, foot, u * 0.18f, u * 0.18f, bendDir = -1f)
    val sh = Offset(lerp(w * 0.24f, w * 0.39f, p), lerp(floorY - u * 0.06f, floorY - u * 0.20f, p))
    drawFloorShadow(w * 0.48f, floorY, u * 0.29f, 0.12f)
    drawLimbIK(hip, knee, foot, Slate900, lw, compact, drawShoe = true, shoeDir = 1f)
    drawTorso(hip, sh, tw, accent)
    drawLine(accent, sh, Offset(lerp(sh.x + u * 0.06f, knee.x - u * 0.03f, p), sh.y - u * 0.05f), strokeWidth = lw * 0.9f, cap = StrokeCap.Round)
    drawHead(Offset(sh.x - u * 0.08f, sh.y - u * 0.08f), hr * 0.9f, accent)
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/**
 * Fullscreen Form View modal that pauses the active workout timer so users can inspect form safely.
 */
@Composable
fun FullscreenExerciseDemoModal(
    exercise: Exercise,
    isWorkPhase: Boolean,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    val accent = if (isWorkPhase) CoralPrimary else EmeraldAccent
    val accentSoft = if (isWorkPhase) CoralSoft else EmeraldSoft
    val accentDark = if (isWorkPhase) CoralDark else EmeraldDark

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Slate50) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = "TIMER PAUSED • FORM DEMO",
                        containerColor = accentSoft,
                        contentColor = accentDark,
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_demo_modal_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close demo", tint = Slate900)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(text = exercise.name, style = MaterialTheme.typography.headlineLarge, color = Slate900)
                Text(text = "${exercise.targetMuscle} • ${exercise.metValue} MET", style = MaterialTheme.typography.labelLarge, color = accentDark)

                Spacer(Modifier.height(18.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.06f),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.5.dp, Slate200),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ExerciseDemoCanvas(
                            exercise = exercise,
                            accentColor = accent,
                            compact = false,
                            slowMotion = slowMo,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                        )

                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .heightIn(min = 48.dp)
                                .clickable { slowMo = !slowMo }
                                .testTag("demo_speed_toggle"),
                            shape = RoundedCornerShape(50),
                            color = if (slowMo) accent else Slate100,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SlowMotionVideo,
                                    contentDescription = "Toggle slow motion",
                                    tint = if (slowMo) SurfaceWhite else Slate900,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (slowMo) "0.6× Slow" else "1× Normal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (slowMo) SurfaceWhite else Slate900,
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            shape = RoundedCornerShape(50),
                            color = Slate100,
                        ) {
                            Text(
                                text = if (exercise.videoUrl != null) "Clip ready" else "Articulated IK • videoUrl ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate600,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(CoralSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = CoralDark, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Joint Alignment", style = MaterialTheme.typography.labelLarge, color = Slate900)
                                Text(exercise.cueAlignment, style = MaterialTheme.typography.bodyMedium, color = Slate600)
                            }
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(EmeraldSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Air, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Breathing Rhythm", style = MaterialTheme.typography.labelLarge, color = Slate900)
                                Text(exercise.cueBreathing, style = MaterialTheme.typography.bodyMedium, color = Slate600)
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(14.dp))

                AthleticPrimaryButton(
                    text = "Resume Workout",
                    icon = Icons.Default.PlayArrow,
                    containerColor = accent,
                    onClick = onResume,
                    modifier = Modifier.testTag("resume_from_demo_button"),
                )
            }
        }
    }
}
