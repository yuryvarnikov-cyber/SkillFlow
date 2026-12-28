package com.example.skillflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skillflow.data.ActiveWorkout
import com.example.skillflow.model.WorkoutCatalog
import com.example.skillflow.ui.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onStart: (String) -> Unit,
    onResume: (String, Long) -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit
) {
    var code by remember { mutableStateOf<String?>(null) }
    var pausedReason by remember { mutableStateOf<String?>(null) }
    var cycleIndex by remember { mutableIntStateOf(0) }
    var showDayPicker by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf<ActiveWorkout?>(null) }
    var showDiscard by remember { mutableStateOf(false) }
    var resuming by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sets by vm.allSets.collectAsState()

    suspend fun refresh() {
        val state = vm.currentState()
        cycleIndex = state.cycleIndex % WorkoutCatalog.cycle.size
        code = WorkoutCatalog.cycle[cycleIndex]
        pausedReason = state.pausedReason
        active = vm.activeWorkout()
    }

    LaunchedEffect(Unit) { refresh() }

    fun bestValue(exerciseId: String): String {
        val value = sets.filter { it.exerciseId == exerciseId }.maxOfOrNull { it.actualValue } ?: return "—"
        return if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
    }

    val unfinished = active
    if (showDiscard && unfinished != null) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text("Удалить незавершённую тренировку?") },
            text = { Text("Будет удалено подходов: ${unfinished.sets.size}. Вернуть их не получится. Остальная история не изменится.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscard = false
                    scope.launch {
                        vm.discardWorkout(unfinished)
                        refresh()
                    }
                }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Отмена") } }
        )
    }

    if (showDayPicker) {
        AlertDialog(
            onDismissRequest = { showDayPicker = false },
            title = { Text("Выбрать следующий день") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    WorkoutCatalog.cycle.forEach { item ->
                        TextButton(
                            onClick = {
                                showDayPicker = false
                                scope.launch {
                                    vm.selectNextWorkout(item)
                                    refresh()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                when (item) {
                                    "REST" -> "Отдых"
                                    "LIGHT" -> "Лёгкий день · Восстановление"
                                    else -> "$item · ${WorkoutCatalog.description(item)}"
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDayPicker = false }) { Text("Отмена") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Skill", fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                Text("Flow", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            }
            OutlinedButton(onClick = onSettings) { Text("Настройки") }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Доброе утро!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Маленькие шаги — большие навыки.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (unfinished != null) {
            val session = unfinished.session
            val total = WorkoutCatalog.byCode(session.workoutCode)?.exercises?.sumOf { it.totalSets }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Незавершённая тренировка ${session.workoutCode}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Сохранено подходов: ${unfinished.sets.size}" + (total?.let { " из $it" } ?: ""))
                    Button(
                        onClick = {
                            resuming = true
                            scope.launch {
                                try {
                                    onResume(session.workoutCode, vm.resumeWorkout(unfinished))
                                } finally {
                                    resuming = false
                                }
                            }
                        },
                        enabled = !resuming,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Продолжить тренировку") }
                    TextButton(onClick = { showDiscard = true }, enabled = !resuming) { Text("Удалить") }
                }
            }
        }

        if (pausedReason != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Программа на паузе", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Причина: $pausedReason")
                    Button(onClick = { vm.resumeProgram(); pausedReason = null }) { Text("Готов вернуться") }
                }
            }
        } else {
            val current = code
            val workout = current?.let(WorkoutCatalog::byCode)
            var expanded by remember(current) { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Следующая тренировка", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (current == "REST") "Отдых" else "Тренировка ${workout?.code ?: ""}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(workout?.title ?: "Восстановление", style = MaterialTheme.typography.titleMedium)
                            if (workout != null) Text(workout.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (workout != null && workout.exercises.isNotEmpty()) {
                            Text(workout.focusCue, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            val blocks = workout.exercises.groupBy { it.block }
                            Text("Основная часть · подходов: ${workout.exercises.sumOf { it.totalSets }}",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            blocks.entries.forEachIndexed { index, (name, exercises) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${index + 1}. $name", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    Text("${exercises.sumOf { it.totalSets }}", color = MaterialTheme.colorScheme.primary)
                                }
                                if (expanded) exercises.forEach { exercise ->
                                    Text("${exercise.name} · ${exercise.dose}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            TextButton(onClick = { expanded = !expanded }) {
                                Text(if (expanded) "Свернуть план" else "Показать упражнения")
                            }
                        }
                        if (current == "REST") {
                            Text("Сегодня лёгкий день без основной тренировки.")
                            Button(
                                onClick = { vm.markRestCycleDone(); code = null },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Отдых выполнен") }
                            LaunchedEffect(code) { if (code == null) refresh() }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                InfoPill("до 30 мин")
                                InfoPill("Skill training")
                            }
                            Button(
                                onClick = { current?.let(onStart) },
                                enabled = current != null && unfinished == null,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) { Text("Начать тренировку") }
                            Text(
                                "Если пропустишь день, очередь не сдвинется.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Мои навыки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Личные рекорды", color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkillCard("Правая", bestValue("free_oahs_right"), "сек", Modifier.weight(1f))
                    SkillCard("Tuck", bestValue("advanced_tuck_planche"), "сек", Modifier.weight(1f))
                    SkillCard("У стены · Л", bestValue("wall_finger_oahs_left"), "сек", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkillCard("V-угол", bestValue("v_sit"), "сек", Modifier.weight(1f))
                    SkillCard("Отрыв", bestValue("press_lean"), "повт", Modifier.weight(1f))
                    SkillCard("Без стены", bestValue("free_hspu"), "повт", Modifier.weight(1f))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("План цикла", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Шаг ${cycleIndex + 1} из ${WorkoutCatalog.cycle.size}", color = MaterialTheme.colorScheme.primary)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    WorkoutCatalog.cycle.forEachIndexed { index, item ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                when (item) {
                                    "A" -> "Сила"
                                    "B" -> "Угол"
                                    "C" -> "Жим"
                                    "D" -> "Таз"
                                    "LIGHT" -> "Легко"
                                    else -> "Отдых"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .background(if (index == cycleIndex) MaterialTheme.colorScheme.primary else Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    when (item) { "LIGHT" -> "L"; "REST" -> "○"; else -> item },
                                    color = if (index == cycleIndex) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { vm.pauseProgram("Болезнь"); pausedReason = "Болезнь" },
                    modifier = Modifier.weight(1f)
                ) { Text("Болею") }
                OutlinedButton(
                    onClick = { vm.pauseProgram("Травма"); pausedReason = "Травма" },
                    modifier = Modifier.weight(1f)
                ) { Text("Травма") }
            }
        }

        OutlinedButton(
            onClick = { showDayPicker = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Выбрать следующий день") }
        Text(
            "Выбор меняет очередь тренировок. Статистика от этого не изменится.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        OutlinedButton(onClick = onStats, modifier = Modifier.fillMaxWidth()) { Text("Статистика") }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun InfoPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
private fun SkillCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(unit, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
        }
    }
}
