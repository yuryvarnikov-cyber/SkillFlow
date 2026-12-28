package com.example.skillflow.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class Limb { NONE, ARM, HAND, LEG, SECOND_LEG }

internal class ExerciseFigure(
    frames: List<String>,
    val accent: Limb = Limb.NONE,
    private val loop: Boolean = false,
    val wall: Float? = null,
    val support: Pair<Float, Float>? = null,
    stepMs: Int = 1_200,
    /** The band goes from the hand to the foot (LEG) or to the other hand (ARM). */
    val band: Limb = Limb.NONE
) {
    private val anchor = frames.first().first()
    private val poses = frames.map { frame -> frame.drop(2).split(' ').map(String::toFloat) }
    private val steps = poses.size - 1

    val durationMs = steps * if (loop) 900 else 2 * stepMs

    /** Pose at [time] 0..1: a loop runs in a circle, other figures go there and back. */
    fun at(time: Float): Joints {
        val position = time * if (loop) steps else steps * 2
        val step = position.toInt().coerceAtMost((if (loop) steps else steps * 2) - 1)
        val part = position - step
        fun pose(index: Int) = poses[if (index <= steps) index else 2 * steps - index]
        val eased = if (loop) part else (1f - cos(PI.toFloat() * part)) / 2f
        val from = pose(step)
        val to = pose(step + 1)
        return Joints(anchor, from.indices.map { from[it] + (to[it] - from[it]) * eased })
    }

    /** Space needed by the whole movement, so that the figure keeps its size while moving. */
    val bounds: FloatArray by lazy {
        val points = (0 until 24).flatMap { at(it / 24f).all }
        floatArrayOf(points.minOf { it.x } - 9f, points.maxOf { it.x } + 9f, points.maxOf { it.y } + 12f)
    }
}

/** Joint positions; the floor is y = 0, up is positive. */
internal class Joints(anchor: Char, v: List<Float>) {
    private fun Offset.step(length: Float, degrees: Float): Offset {
        val angle = degrees * PI.toFloat() / 180f
        return Offset(x + length * cos(angle), y + length * sin(angle))
    }

    private val raw: List<Offset> = buildList {
        val shoulder = Offset.Zero
        val elbow = shoulder.step(30f, v[2])
        val wrist = elbow.step(30f, v[3])
        val elbow2 = shoulder.step(30f, v[4])
        val spine = shoulder.step(27f, v[6])
        val hip = spine.step(27f, v[7])
        val knee = hip.step(42f, v[8])
        val ankle = knee.step(42f, v[9])
        val knee2 = hip.step(42f, v[11])
        val ankle2 = knee2.step(42f, v[12])
        addAll(listOf(shoulder, elbow, wrist, elbow2, elbow2.step(30f, v[5]), spine, hip, knee, ankle))
        addAll(listOf(ankle.step(13f, v[10]), knee2, ankle2, ankle2.step(13f, v[13]), shoulder.step(17f, v[14])))
        if (v.size > 15) add(wrist.step(11f, v[15]))
    }

    private val shift = Offset(v[0], v[1]) - raw[when (anchor) { 'H' -> 2; 'A' -> 8; else -> 6 }]
    val all: List<Offset> = raw.map { it + shift }
    val arm = listOf(all[0], all[1], all[2])
    val secondArm = listOf(all[0], all[3], all[4])
    val leg = listOf(all[6], all[7], all[8], all[9])
    val secondLeg = listOf(all[6], all[10], all[11], all[12])
    val head = all[13]
    val hand = all.getOrNull(14)?.let { listOf(all[2], it) }
}

/** Shows the exercise: your own video if it is in the assets, otherwise the drawn figure. */
@Composable
fun ExerciseIllustration(exerciseId: String, side: String?, videoAsset: String?, modifier: Modifier = Modifier) {
    val assets = LocalContext.current.assets
    val hasVideo = remember(videoAsset) {
        videoAsset != null && runCatching { assets.open(videoAsset).close() }.isSuccess
    }
    if (hasVideo) {
        ExerciseVideo(videoAsset, modifier)
        return
    }
    val figure = exerciseFigures[exerciseId] ?: return
    val transition = rememberInfiniteTransition(label = "exercise")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(figure.durationMs, easing = LinearEasing), RepeatMode.Restart),
        label = "pose"
    )
    val ink = MaterialTheme.colorScheme.onBackground
    val far = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val accent = MaterialTheme.colorScheme.primary
    val floor = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val mirror = if (side == "L" || side == "CCW") -1f else 1f
        scale(mirror, 1f) { drawFigure(figure, figure.at(time.coerceIn(0f, 1f)), ink, far, accent, floor) }
    }
}

private fun DrawScope.drawFigure(
    figure: ExerciseFigure, joints: Joints, ink: Color, far: Color, accent: Color, floor: Color
) {
    val (left, right, top) = figure.bounds
    val unit = min(size.width / (right - left), size.height / (top + 9f)).coerceAtMost(2.2f * density)
    val ground = size.height - 7f * unit
    val centre = size.width / 2f - (left + right) / 2f * unit
    fun Offset.place() = Offset(centre + x * unit, ground - y * unit)

    fun limb(points: List<Offset>, color: Color, width: Float = 9f) {
        val path = Path()
        points.map { it.place() }.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
        drawPath(path, color, style = Stroke(width * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    val floorY = ground + 5f * unit
    figure.wall?.let { x ->
        val wallX = Offset(x, 0f).place().x
        drawLine(floor, Offset(wallX, 0f), Offset(wallX, floorY), 3f * unit)
    }
    figure.support?.let { (x, height) ->
        val corner = Offset(x - 14f, height - 5f).place()
        drawRect(floor, corner, Size(28f * unit, floorY - corner.y))
    }
    drawLine(floor, Offset(0f, floorY), Offset(size.width, floorY), 1.5f * unit)

    limb(joints.secondArm, far)
    limb(joints.secondLeg, if (figure.accent == Limb.SECOND_LEG) accent else far)

    val shoulder = joints.all[0].place()
    val spine = joints.all[5].place()
    val hip = joints.all[6].place()
    val control = spine * 2f - (shoulder + hip) / 2f
    val torso = Path().apply {
        moveTo(shoulder.x, shoulder.y)
        quadraticTo(control.x, control.y, hip.x, hip.y)
    }
    drawPath(torso, ink, style = Stroke(12f * unit, cap = StrokeCap.Round))

    limb(joints.leg, if (figure.accent == Limb.LEG) accent else ink)
    limb(joints.arm, if (figure.accent == Limb.ARM) accent else ink)
    val bandEnd = when (figure.band) {
        Limb.LEG -> joints.leg[3]
        Limb.ARM -> joints.secondArm[2]
        else -> null
    }
    bandEnd?.let { limb(listOf(joints.arm[2], it), accent, 3.5f) }
    joints.hand?.let { limb(it, accent, 7f) }
    drawCircle(ink, 10.5f * unit, joints.head.place())
}
