package com.example.skillflow.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skillflow.model.SideMode
import com.example.skillflow.model.WarmupExercise
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.components.BigButton
import com.example.skillflow.ui.components.ExerciseIllustration
import com.example.skillflow.ui.components.StepProgress
import com.example.skillflow.ui.components.TrainingHeader
import com.example.skillflow.ui.components.TrainingSignal
import com.example.skillflow.ui.components.digits
import com.example.skillflow.ui.components.nowMs
import com.example.skillflow.ui.components.rememberTrainingSignals
import com.example.skillflow.ui.components.secondsUntil
import kotlinx.coroutines.delay

private enum class WarmupPhase { READY, PREP, WORK, DONE }

private data class WarmupStep(
    val exercise: WarmupExercise,
    val side: String? = null
)

private fun buildWarmupPlan(workout: WorkoutTemplate): List<WarmupStep> = buildList {
    workout.warmup.forEach { exercise ->
        when (exercise.sideMode) {
            SideMode.BOTH_ALTERNATING -> {
                add(WarmupStep(exercise, "R"))
                add(WarmupStep(exercise, "L"))
            }
            SideMode.BOTH_DIRECTIONS -> {
                add(WarmupStep(exercise.copy(seconds = exercise.seconds / 2), "CW"))
                add(WarmupStep(exercise.copy(seconds = exercise.seconds - exercise.seconds / 2), "CCW"))
            }
            SideMode.RIGHT_ONLY -> add(WarmupStep(exercise, "R"))
            SideMode.LEFT_ONLY -> add(WarmupStep(exercise, "L"))
            SideMode.NONE -> add(WarmupStep(exercise))
        }
    }
}

@Composable
fun WarmupScreen(workout: WorkoutTemplate, onDone: (Long) -> Unit, onBack: () -> Unit) {
    val plan = remember(workout.code) { buildWarmupPlan(workout) }

    var index by rememberSaveable { mutableIntStateOf(0) }
    var phase by rememberSaveable { mutableStateOf(if (plan.isEmpty()) WarmupPhase.DONE else WarmupPhase.READY) }
    var remaining by rememberSaveable { mutableIntStateOf(5) }
    var paused by rememberSaveable { mutableStateOf(false) }
    // Moment on the monotonic clock when the current phase ends, 0 while nothing is counting.
    var phaseEndsAt by rememberSaveable { mutableLongStateOf(0L) }
    var pausedLeftMs by rememberSaveable { mutableLongStateOf(0L) }
    var trainingStartedAt by rememberSaveable { mutableLongStateOf(0L) }
    var totalSeconds by remember { mutableLongStateOf(0L) }
    val signals = rememberTrainingSignals()

    fun startPhase(newPhase: WarmupPhase, seconds: Int) {
        phase = newPhase
        remaining = seconds
        phaseEndsAt = nowMs() + seconds * 1000L
        // "Next" on pause keeps the pause: the new phase then waits with its full time.
        pausedLeftMs = seconds * 1000L
    }

    // One more round of the warming-up block, if the body still feels cold.
    var extraRound by rememberSaveable { mutableStateOf(false) }
    val pulseSteps = plan.count { it.exercise.raisesPulse }
    fun nextStep(): WarmupStep? = plan.getOrNull(index + 1).takeUnless { extraRound && index + 1 >= pulseSteps }

    fun finishWarmup() {
        phase = WarmupPhase.DONE
        phaseEndsAt = 0L
        paused = false
    }

    val current = plan.getOrNull(index)
    val isSideSwitch = phase == WarmupPhase.PREP && current != null &&
        plan.getOrNull(index - 1)?.exercise?.id == current.exercise.id

    LaunchedEffect(trainingStartedAt) {
        while (trainingStartedAt > 0L) {
            totalSeconds = ((System.currentTimeMillis() - trainingStartedAt) / 1000L).coerceAtLeast(0L)
            delay(1000)
        }
    }

    LaunchedEffect(phaseEndsAt, paused) {
        if (paused || phaseEndsAt <= 0L) return@LaunchedEffect

        while (nowMs() < phaseEndsAt) {
            remaining = secondsUntil(phaseEndsAt)
            delay(100)
        }
        remaining = 0

        when (phase) {
            WarmupPhase.PREP -> {
                signals.play(TrainingSignal.START)
                startPhase(WarmupPhase.WORK, current?.exercise?.seconds ?: 0)
            }

            WarmupPhase.WORK -> {
                val next = nextStep()
                val sameExercise = next != null && next.exercise.id == current?.exercise?.id
                signals.play(if (sameExercise) TrainingSignal.SWITCH else TrainingSignal.FINISH)
                if (next == null) {
                    finishWarmup()
                } else {
                    index += 1
                    startPhase(WarmupPhase.PREP, 5)
                }
            }

            else -> Unit
        }
    }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
        TrainingHeader("Разминка", totalSeconds, onClose = onBack)
        StepProgress(plan.size, if (phase == WarmupPhase.DONE) plan.size else index, Modifier.padding(top = 8.dp, bottom = 16.dp))

        if (phase == WarmupPhase.DONE || current == null) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                Text("Тебе уже тепло?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Дыхание должно участиться, а ладони и плечи согреться. Если нет, сделай ещё круг прогрева.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 17.sp
                )
            }
            if (pulseSteps > 0) {
                PlainButton("Ещё круг прогрева", Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    extraRound = true
                    index = 0
                    startPhase(WarmupPhase.PREP, 5)
                }
            }
            BigButton("Тепло, начинаем", tall = true, onClick = {
                onDone(trainingStartedAt.takeIf { it > 0L } ?: System.currentTimeMillis())
            })
            return@Column
        }

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(10.dp),
            Alignment.CenterHorizontally
        ) {
            val full = if (phase == WarmupPhase.WORK) current.exercise.seconds else 5
            CountdownRing(
                seconds = if (phase == WarmupPhase.READY) current.exercise.seconds else remaining,
                progress = if (phase == WarmupPhase.READY) 1f else remaining / full.coerceAtLeast(1).toFloat(),
                color = if (phase == WarmupPhase.PREP) PrepRing else WorkRing
            )
            Text(
                when {
                    paused -> "Пауза"
                    phase == WarmupPhase.READY -> "Около ${((plan.sumOf { it.exercise.seconds + 5 }) + 30) / 60} минут, начинаем с прогрева"
                    isSideSwitch -> if (current.side == "CCW") "Смени направление" else "Смени сторону"
                    phase == WarmupPhase.PREP -> "Приготовься"
                    current.exercise.raisesPulse -> "Прогрев"
                    else -> "Подготовка"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(current.label, fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            ExerciseIllustration(
                current.exercise.id, current.side, current.exercise.videoAsset, Modifier.fillMaxWidth().height(180.dp)
            )
            Text(current.exercise.hint, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp, textAlign = TextAlign.Center)
        }

        Text(
            "Дальше: ${nextStep()?.label?.replaceFirstChar { it.lowercase() } ?: "основная часть"}",
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (phase == WarmupPhase.READY) {
            BigButton("Начать разминку", tall = true, onClick = {
                trainingStartedAt = System.currentTimeMillis()
                totalSeconds = 0L
                startPhase(WarmupPhase.PREP, 5)
            })
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlainButton(if (paused) "Продолжить" else "Пауза", Modifier.weight(1f)) {
                    if (paused) {
                        phaseEndsAt = nowMs() + pausedLeftMs
                        paused = false
                    } else {
                        pausedLeftMs = (phaseEndsAt - nowMs()).coerceAtLeast(0L)
                        paused = true
                    }
                }
                PlainButton("Пропустить", Modifier.weight(1f)) {
                    if (nextStep() == null) {
                        finishWarmup()
                    } else {
                        index += 1
                        startPhase(WarmupPhase.PREP, 5)
                    }
                }
            }
        }
    }
}

private val PrepRing = Color(0xFFE08A1E)
private val WorkRing = Color(0xFF17A063)

private val WarmupStep.label: String
    get() = exercise.name + when (side) {
        "R" -> ", правая"
        "L" -> ", левая"
        "CW" -> ", по часовой"
        "CCW" -> ", против часовой"
        else -> ""
    }

@Composable
private fun CountdownRing(seconds: Int, progress: Float, color: Color) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), tween(300, easing = LinearEasing), label = "ring")
    val track = MaterialTheme.colorScheme.outlineVariant
    Box(Modifier.size(172.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 13.dp.toPx()
            val corner = Offset(stroke / 2, stroke / 2)
            val area = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, false, corner, area, style = Stroke(stroke))
            drawArc(color, -90f, 360f * shown, false, corner, area, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text(seconds.toString(), style = digits(with(LocalDensity.current) { 76.dp.toSp() }))
    }
}

@Composable
private fun PlainButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier.heightIn(min = 60.dp)
    ) { Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}
