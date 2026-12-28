package com.example.skillflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillflow.model.SideMode
import com.example.skillflow.model.WarmupExercise
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.components.ExerciseVideo
import com.example.skillflow.ui.components.TrainingSignal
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

private fun formatTotalTime(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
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

    fun finishWarmup() {
        phase = WarmupPhase.DONE
        phaseEndsAt = 0L
        paused = false
    }

    val current = plan.getOrNull(index)
    val previous = plan.getOrNull(index - 1)
    val isSideSwitch = phase == WarmupPhase.PREP &&
        previous != null &&
        current != null &&
        previous.exercise.id == current.exercise.id &&
        previous.side != current.side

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
                val next = plan.getOrNull(index + 1)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Разминка", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(workout.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.End) {
                    Text("Общее время", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatTotalTime(totalSeconds), fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("${(index + 1).coerceAtMost(plan.size)} из ${plan.size}")
        LinearProgressIndicator(
            progress = {
                if (plan.isEmpty()) 1f
                else ((index + if (phase == WarmupPhase.WORK || phase == WarmupPhase.DONE) 1f else 0f) / plan.size)
                    .coerceIn(0f, 1f)
            },
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (phase) {
            WarmupPhase.DONE -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Разминка завершена", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Общее время продолжает идти и не сбросится при переходе к основной части.")
                        Button(
                            onClick = {
                                onDone(trainingStartedAt.takeIf { it > 0L } ?: System.currentTimeMillis())
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Основная тренировка")
                        }
                    }
                }
            }

            else -> if (current != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .padding(8.dp)
                ) {
                    ExerciseVideo(
                        videoAsset = current.exercise.videoAsset,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Text(
                    buildString {
                        append(current.exercise.name)
                        current.side?.let {
                            append(when (it) { "R" -> " · правая"; "L" -> " · левая"; "CW" -> " · по часовой стрелке"; else -> " · против часовой стрелки" })
                        }
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(current.exercise.hint, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        }

        if (phase != WarmupPhase.DONE && current != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            when (phase) {
                                WarmupPhase.READY -> "Готовы?"
                                WarmupPhase.PREP -> if (isSideSwitch) "Смена стороны / направления" else "Приготовьтесь"
                                WarmupPhase.WORK -> "Работа"
                                else -> ""
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            when (phase) {
                                WarmupPhase.READY -> "05"
                                WarmupPhase.PREP -> String.format("%02d", remaining)
                                WarmupPhase.WORK -> String.format("%02d", remaining)
                                else -> ""
                            },
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val next = plan.getOrNull(index + 1)
                val nextLabel = next?.let {
                    buildString {
                        append(it.exercise.name)
                        it.side?.let { side -> append(when (side) { "R" -> " · правая"; "L" -> " · левая"; "CW" -> " · по часовой стрелке"; else -> " · против часовой стрелки" }) }
                    }
                } ?: "основная тренировка"

                Text("Следующее: $nextLabel", color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (phase == WarmupPhase.READY) {
                        Button(
                            onClick = {
                                trainingStartedAt = System.currentTimeMillis()
                                totalSeconds = 0L
                                startPhase(WarmupPhase.PREP, 5)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Начать разминку")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                if (paused) {
                                    phaseEndsAt = nowMs() + pausedLeftMs
                                    paused = false
                                } else {
                                    pausedLeftMs = (phaseEndsAt - nowMs()).coerceAtLeast(0L)
                                    paused = true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (paused) "Продолжить" else "Пауза")
                        }
                        OutlinedButton(
                            onClick = {
                                if (index >= plan.lastIndex) {
                                    finishWarmup()
                                } else {
                                    index += 1
                                    startPhase(WarmupPhase.PREP, 5)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Следующее")
                        }
                    }
                }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}
