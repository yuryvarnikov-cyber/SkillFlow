package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.components.ExerciseVideo
import kotlinx.coroutines.delay

private enum class WarmupPhase { READY, PREP, WORK, DONE }

@Composable
fun WarmupScreen(workout: WorkoutTemplate, onDone: () -> Unit, onBack: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(WarmupPhase.READY) }
    var remaining by remember { mutableIntStateOf(5) }
    var paused by remember { mutableStateOf(false) }

    val current = workout.warmup.getOrNull(index)

    LaunchedEffect(phase, index, paused) {
        if (paused || phase == WarmupPhase.READY || phase == WarmupPhase.DONE) return@LaunchedEffect
        while (!paused && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (paused) return@LaunchedEffect
        if (remaining <= 0) {
            if (phase == WarmupPhase.PREP) {
                phase = WarmupPhase.WORK
                remaining = current?.seconds ?: 0
            } else if (phase == WarmupPhase.WORK) {
                if (index >= workout.warmup.lastIndex) {
                    phase = WarmupPhase.DONE
                } else {
                    index += 1
                    phase = WarmupPhase.PREP
                    remaining = 5
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Разминка · ${workout.title}", style = MaterialTheme.typography.headlineSmall)
        Text("${(index + 1).coerceAtMost(workout.warmup.size)} из ${workout.warmup.size}")
        LinearProgressIndicator(
            progress = { if (workout.warmup.isEmpty()) 0f else (index.toFloat() / workout.warmup.size) },
            modifier = Modifier.fillMaxWidth()
        )

        when (phase) {
            WarmupPhase.DONE -> {
                Text("Разминка завершена", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Основная тренировка") }
            }
            else -> if (current != null) {
                ExerciseVideo(
                    videoAsset = current.videoAsset,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
                Text(current.name, style = MaterialTheme.typography.headlineSmall)
                Text(current.hint)
                Text(
                    when (phase) {
                        WarmupPhase.READY -> "Готовы?"
                        WarmupPhase.PREP -> "Приготовьтесь · $remaining"
                        WarmupPhase.WORK -> "$remaining сек"
                        else -> ""
                    },
                    style = MaterialTheme.typography.displaySmall
                )
                val next = workout.warmup.getOrNull(index + 1)
                Text("Следующее: ${next?.name ?: "основная тренировка"}")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (phase == WarmupPhase.READY) {
                        Button(onClick = { phase = WarmupPhase.PREP; remaining = 5 }) { Text("Старт") }
                    } else {
                        OutlinedButton(onClick = { paused = !paused }) { Text(if (paused) "Продолжить" else "Пауза") }
                        OutlinedButton(onClick = {
                            if (index >= workout.warmup.lastIndex) phase = WarmupPhase.DONE
                            else { index += 1; phase = WarmupPhase.PREP; remaining = 5 }
                        }) { Text("Следующее") }
                    }
                }
            }
        }
        OutlinedButton(onClick = onBack) { Text("Назад") }
    }
}
