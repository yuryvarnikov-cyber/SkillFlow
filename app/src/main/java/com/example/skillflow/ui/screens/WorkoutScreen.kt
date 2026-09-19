package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skillflow.data.SetResultEntity
import com.example.skillflow.model.ExerciseUnit
import com.example.skillflow.model.MainExercise
import com.example.skillflow.model.SideMode
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.MainViewModel
import kotlinx.coroutines.delay
import kotlin.math.round

private data class PlannedSet(val exercise: MainExercise, val setIndex: Int, val side: String?)

private fun buildPlan(workout: WorkoutTemplate): List<PlannedSet> = buildList {
    workout.exercises.forEach { e ->
        if (e.sideMode == SideMode.BOTH_ALTERNATING) {
            repeat(e.setsPerSide) { i ->
                add(PlannedSet(e, i + 1, "R"))
                add(PlannedSet(e, i + 1, "L"))
            }
        } else {
            repeat(e.setsPerSide) { i -> add(PlannedSet(e, i + 1, null)) }
        }
    }
}

@Composable
fun WorkoutScreen(
    workout: WorkoutTemplate,
    vm: MainViewModel,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    val plan = remember(workout.code) { buildPlan(workout) }
    var position by remember { mutableIntStateOf(0) }
    var sessionId by remember { mutableLongStateOf(0L) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var timerRunning by remember { mutableStateOf(false) }
    var rawTenths by remember { mutableIntStateOf(0) }
    var showResult by remember { mutableStateOf(false) }
    var actual by remember { mutableDoubleStateOf(0.0) }
    var rest by remember { mutableIntStateOf(0) }
    var restRunning by remember { mutableStateOf(false) }
    var savedCurrent by remember { mutableStateOf(false) }

    val item = plan.getOrNull(position)

    LaunchedEffect(Unit) {
        val result = vm.startSession(workout.code)
        sessionId = result.first
        startedAt = result.second
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(100)
            rawTenths += 1
        }
    }

    LaunchedEffect(restRunning, rest) {
        if (restRunning && rest > 0) {
            delay(1000)
            rest -= 1
        }
        if (restRunning && rest <= 0 && savedCurrent) {
            restRunning = false
            position += 1
            rawTenths = 0
            savedCurrent = false
        }
    }

    if (item == null) {
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Тренировка завершена", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = {
                vm.completeSession(sessionId, workout.code, startedAt)
                onComplete()
            }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить и завершить") }
        }
        return
    }

    fun openResult() {
        timerRunning = false
        val raw = rawTenths / 10.0
        actual = when (item.exercise.unit) {
            ExerciseUnit.SECONDS -> round(raw * 2.0) / 2.0
            ExerciseUnit.REPS -> item.exercise.targetMin
        }
        rest = item.exercise.restSeconds
        restRunning = true
        showResult = true
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(workout.title, style = MaterialTheme.typography.titleMedium)
        Text("${position + 1} / ${plan.size}")

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.exercise.name, style = MaterialTheme.typography.headlineSmall)
                Text("Подход ${item.setIndex}${item.side?.let { " · ${if (it == "R") "правая" else "левая"}" }.orEmpty()}")
                Text(
                    "Цель: ${item.exercise.targetMin.toInt()}–${item.exercise.targetMax.toInt()} ${if (item.exercise.unit == ExerciseUnit.SECONDS) "сек" else "повт"}"
                )
                if (item.exercise.note.isNotBlank()) Text(item.exercise.note)
            }
        }

        if (restRunning) {
            Text("Отдых", style = MaterialTheme.typography.titleLarge)
            Text("$rest", style = MaterialTheme.typography.displayLarge)
            Text("Следующий подход запустится после отдыха. Результат можно внести во время отдыха.")
            OutlinedButton(onClick = {
                rest = 0
                if (savedCurrent) {
                    restRunning = false
                    position += 1
                    rawTenths = 0
                    savedCurrent = false
                }
            }) { Text("Пропустить отдых") }
        } else {
            if (item.exercise.unit == ExerciseUnit.SECONDS) {
                Text(String.format("%.1f", rawTenths / 10.0), style = MaterialTheme.typography.displayLarge)
                Button(
                    onClick = {
                        if (!timerRunning) { rawTenths = 0; timerRunning = true }
                        else openResult()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (timerRunning) "Завершить подход" else "Запустить таймер") }
            } else {
                Button(onClick = { openResult() }, modifier = Modifier.fillMaxWidth()) { Text("Подход выполнен") }
            }
        }

        OutlinedButton(onClick = onBack) { Text("Выйти") }
    }

    if (showResult) {
        val step = if (item.exercise.unit == ExerciseUnit.SECONDS) 0.5 else 1.0
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (item.exercise.unit == ExerciseUnit.SECONDS) "Сколько реально держал?" else "Сколько повторений?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (item.exercise.unit == ExerciseUnit.SECONDS) {
                        Text("Таймер: ${String.format("%.1f", rawTenths / 10.0)} сек. Он только ориентир.")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedButton(onClick = { actual = (actual - step).coerceAtLeast(0.0) }) { Text("−") }
                        Text(
                            if (item.exercise.unit == ExerciseUnit.SECONDS) String.format("%.1f сек", actual) else "${actual.toInt()} повт",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        OutlinedButton(onClick = { actual += step }) { Text("+") }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.saveSetLater(
                        SetResultEntity(
                            sessionId = sessionId,
                            exerciseId = item.exercise.id,
                            exerciseName = item.exercise.name,
                            setIndex = item.setIndex,
                            side = item.side,
                            unit = item.exercise.unit.name,
                            rawValue = if (item.exercise.unit == ExerciseUnit.SECONDS) rawTenths / 10.0 else null,
                            actualValue = actual
                        )
                    )
                    savedCurrent = true
                    showResult = false
                    if (rest <= 0) {
                        restRunning = false
                        position += 1
                        rawTenths = 0
                        savedCurrent = false
                    }
                }) { Text("Сохранить") }
            }
        )
    }
}
