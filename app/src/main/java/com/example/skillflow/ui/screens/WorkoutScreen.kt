package com.example.skillflow.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillflow.data.SetResultEntity
import com.example.skillflow.model.ExerciseUnit
import com.example.skillflow.model.MainExercise
import com.example.skillflow.model.SideMode
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.MainViewModel
import com.example.skillflow.ui.components.TrainingSignal
import com.example.skillflow.ui.components.nowMs
import com.example.skillflow.ui.components.rememberTrainingSignals
import com.example.skillflow.ui.components.secondsUntil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import kotlin.math.round

private data class PlannedSet(val exercise: MainExercise, val setIndex: Int, val side: String?)

private fun buildPlan(workout: WorkoutTemplate): List<PlannedSet> = buildList {
    workout.exercises.forEach { e ->
        when (e.sideMode) {
            SideMode.BOTH_ALTERNATING -> repeat(e.setsPerSide) { i ->
                add(PlannedSet(e, i + 1, "R"))
                add(PlannedSet(e, i + 1, "L"))
            }
            SideMode.RIGHT_ONLY -> repeat(e.setsPerSide) { i ->
                add(PlannedSet(e, i + 1, "R"))
            }
            SideMode.LEFT_ONLY -> repeat(e.setsPerSide) { i ->
                add(PlannedSet(e, i + 1, "L"))
            }
            else -> repeat(e.setsPerSide) { i -> add(PlannedSet(e, i + 1, null)) }
        }
    }
}

private fun formatWorkoutTime(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}

@Composable
fun WorkoutScreen(
    workout: WorkoutTemplate,
    trainingStartedAt: Long,
    vm: MainViewModel,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    val plan = remember(workout.code) { buildPlan(workout) }
    // Saveable: a rotation or a restart of the process must not reset the set in progress.
    var loaded by rememberSaveable { mutableStateOf(false) }
    var position by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val signals = rememberTrainingSignals()
    var completing by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showExit by rememberSaveable { mutableStateOf(false) }
    // Timers keep a moment on the monotonic clock, 0 means "not running".
    var prepEndsAt by rememberSaveable { mutableLongStateOf(0L) }
    var timerStartedAt by rememberSaveable { mutableLongStateOf(0L) }
    var restEndsAt by rememberSaveable { mutableLongStateOf(0L) }
    val prepRunning = prepEndsAt > 0L
    val timerRunning = timerStartedAt > 0L
    val restRunning = restEndsAt > 0L
    var prepRemaining by rememberSaveable { mutableIntStateOf(3) }
    var rawTenths by rememberSaveable { mutableIntStateOf(0) }
    var showResult by rememberSaveable { mutableStateOf(false) }
    var actual by rememberSaveable { mutableDoubleStateOf(0.0) }
    var rest by rememberSaveable { mutableIntStateOf(0) }
    var savedCurrent by rememberSaveable { mutableStateOf(false) }
    var totalSeconds by remember { mutableLongStateOf(0L) }

    val effectiveStart = rememberSaveable(trainingStartedAt) {
        trainingStartedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
    }
    val item = plan.getOrNull(position)
    BackHandler { if (!completing && !saving) showExit = true }

    LaunchedEffect(effectiveStart) {
        if (!loaded) {
            // Continue from the first set that has no saved result.
            val saved = vm.savedSets(workout.code, effectiveStart)
                .map { Triple(it.exerciseId, it.setIndex, it.side) }
                .toSet()
            position = plan.indexOfFirst { Triple(it.exercise.id, it.setIndex, it.side) !in saved }
                .takeIf { it >= 0 } ?: plan.size
            loaded = true
        }
    }

    fun nextSet() {
        restEndsAt = 0L
        rest = 0
        position += 1
        rawTenths = 0
        prepRemaining = 3
        savedCurrent = false
    }

    LaunchedEffect(effectiveStart) {
        while (true) {
            totalSeconds = ((System.currentTimeMillis() - effectiveStart) / 1000L).coerceAtLeast(0L)
            delay(1000)
        }
    }

    LaunchedEffect(prepEndsAt) {
        if (prepEndsAt > 0L) {
            while (nowMs() < prepEndsAt) {
                prepRemaining = secondsUntil(prepEndsAt)
                delay(50)
            }
            signals.play(TrainingSignal.START)
            rawTenths = 0
            timerStartedAt = nowMs()
            prepEndsAt = 0L
        }
    }

    LaunchedEffect(timerStartedAt) {
        while (timerStartedAt > 0L) {
            rawTenths = ((nowMs() - timerStartedAt) / 100L).toInt()
            delay(50)
        }
    }

    LaunchedEffect(restEndsAt) {
        if (restEndsAt > 0L) {
            // rest is already 0 if the screen was recreated after the signal.
            val signalPending = rest > 0
            while (nowMs() < restEndsAt) {
                rest = secondsUntil(restEndsAt)
                delay(100)
            }
            rest = 0
            if (signalPending) signals.play(TrainingSignal.FINISH)
            // While the result is still being entered, the save button moves to the next set.
            if (savedCurrent) nextSet()
        }
    }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text("Выйти из тренировки?") },
            text = { Text("Сохранённые подходы останутся. Продолжить можно с главного экрана.") },
            confirmButton = { Button(onClick = { showExit = false }) { Text("Продолжить") } },
            dismissButton = {
                TextButton(onClick = {
                    showExit = false
                    onBack()
                }) { Text("Выйти") }
            }
        )
    }

    if (!loaded) return

    if (item == null) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Тренировка завершена", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Общее время", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatWorkoutTime(totalSeconds), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                }
            }
            Text("В это время входят разминка, подходы, ввод результатов и отдых между подходами.")
            Button(
                onClick = {
                    if (!completing) {
                        completing = true
                        scope.launch {
                            try {
                                vm.completeWorkout(workout.code, effectiveStart)
                                onComplete()
                            } finally {
                                completing = false
                            }
                        }
                    }
                },
                enabled = !completing,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Завершить тренировку") }
        }
        return
    }

    fun openResult() {
        // Read the clock once more: the text on the screen may be a tick behind.
        if (timerStartedAt > 0L) rawTenths = ((nowMs() - timerStartedAt) / 100L).toInt()
        prepEndsAt = 0L
        timerStartedAt = 0L
        val raw = rawTenths / 10.0
        actual = when (item.exercise.unit) {
            ExerciseUnit.SECONDS -> round(raw)
            ExerciseUnit.REPS -> item.exercise.targetMin
        }
        val hasNextSet = position < plan.lastIndex
        rest = if (hasNextSet) item.exercise.restSeconds else 0
        restEndsAt = if (rest > 0) nowMs() + rest * 1000L else 0L
        showResult = true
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
                Text("Тренировка ${workout.code}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(workout.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.End) {
                    Text("Общее время", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatWorkoutTime(totalSeconds), fontWeight = FontWeight.Bold)
                }
            }
        }

        val scroll = rememberScrollState()
        LaunchedEffect(position) { scroll.scrollTo(0) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(item.exercise.block, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("${position + 1} / ${plan.size}")
        }
        LinearProgressIndicator(
            progress = { (position.toFloat() / plan.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
        ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.exercise.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Подход ${item.setIndex} из ${item.exercise.setsPerSide}${item.side?.let { " · ${if (it == "R") "правая" else "левая"}" }.orEmpty()}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Цель: ${item.exercise.targetLabel}"
                )
                if (item.exercise.note.isNotBlank()) Text(item.exercise.note, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val next = plan.getOrNull(position + 1)
                Text(when {
                    next == null -> "Последний подход"
                    next.exercise.id != item.exercise.id -> "Далее: ${next.exercise.name}"
                    next.side != item.side -> if (next.side == "L") "Далее: левая сторона" else "Далее: правая сторона"
                    else -> "Далее: ещё один подход"
                }, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }

        }

        if (restRunning) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Отдых", style = MaterialTheme.typography.titleLarge)
                    Text(String.format("%02d:%02d", rest / 60, rest % 60), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                    Text("Общее время продолжает идти.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedButton(
                onClick = { if (savedCurrent) nextSet() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Пропустить отдых") }
        } else {
            if (item.exercise.unit == ExerciseUnit.SECONDS) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (prepRunning) {
                            Text(
                                "Приготовьтесь",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                prepRemaining.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                String.format("%.1f", rawTenths / 10.0),
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        when {
                            timerRunning -> openResult()
                            !prepRunning -> {
                                rawTenths = 0
                                prepRemaining = 3
                                prepEndsAt = nowMs() + 3_000L
                            }
                        }
                    },
                    enabled = !prepRunning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            prepRunning -> "Приготовьтесь…"
                            timerRunning -> "Завершить подход"
                            else -> "Запустить таймер"
                        }
                    )
                }
            } else {
                Button(onClick = { openResult() }, modifier = Modifier.fillMaxWidth()) { Text("Подход выполнен") }
            }
        }

        OutlinedButton(onClick = { showExit = true }, enabled = !completing, modifier = Modifier.fillMaxWidth()) { Text("Выйти из тренировки") }
    }

    if (showResult) {
        val swipeStepPx = with(LocalDensity.current) { 32.dp.toPx() }
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (item.exercise.unit == ExerciseUnit.SECONDS) "Фактический результат" else "Сколько повторений?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (item.exercise.unit == ExerciseUnit.SECONDS) {
                        Text("Таймер показал ${String.format("%.1f", rawTenths / 10.0)} сек. Запиши реальный результат.")
                    }
                    if (item.exercise.unit == ExerciseUnit.SECONDS) {
                        var dragDistance = 0f
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .pointerInput(position, swipeStepPx) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { dragDistance = 0f },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            dragDistance += dragAmount
                                            while (dragDistance >= swipeStepPx) {
                                                actual += 1.0
                                                dragDistance -= swipeStepPx
                                            }
                                            while (dragDistance <= -swipeStepPx) {
                                                actual = (actual - 1.0).coerceAtLeast(0.0)
                                                dragDistance += swipeStepPx
                                            }
                                        }
                                    )
                                }
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${actual.toInt()} сек", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("← −1 с", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text("+1 с →", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { actual = (actual - 1.0).coerceAtLeast(0.0) }) { Text("−") }
                            Text("${actual.toInt()} повт", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { actual += 1.0 }) { Text("+") }
                        }
                    }
                    if (position < plan.lastIndex) {
                        Text("Отдых уже идёт: ${String.format("%02d:%02d", rest / 60, rest % 60)}")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!saving) {
                            saving = true
                            val result = SetResultEntity(
                                sessionId = 0L,
                                exerciseId = item.exercise.id,
                                exerciseName = item.exercise.name,
                                setIndex = item.setIndex,
                                side = item.side,
                                unit = item.exercise.unit.name,
                                rawValue = if (item.exercise.unit == ExerciseUnit.SECONDS) rawTenths / 10.0 else null,
                                actualValue = actual
                            )
                            scope.launch {
                                try {
                                    vm.saveSet(workout.code, effectiveStart, result)
                                    showResult = false
                                    savedCurrent = true
                                    if (rest <= 0) nextSet()
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    },
                    enabled = !saving
                ) { Text("Сохранить") }
            }
        )
    }
}
