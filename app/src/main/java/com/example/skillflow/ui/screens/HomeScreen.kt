package com.example.skillflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skillflow.data.ActiveWorkout
import com.example.skillflow.model.WorkoutCatalog
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.MainViewModel
import com.example.skillflow.ui.components.BigButton
import com.example.skillflow.ui.components.digits
import kotlinx.coroutines.launch

/** Exercises shown as personal records, with names that read without the catalogue. */
private val records = listOf(
    Triple("free_oahs_right", "Стойка на правой", "сек"),
    Triple("wall_finger_oahs_left", "Левая у стены", "сек"),
    Triple("advanced_tuck_planche", "Планш в группировке", "сек"),
    Triple("v_sit", "V-угол", "сек"),
    Triple("press_lean", "Подъём в упоре", "повт"),
    Triple("free_hspu", "Отжимания в стойке", "повт")
)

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
            text = { Text("Будет удалено подходов: ${unfinished.sets.count { it.setIndex > 0 }}. Вернуть их не получится. Остальная история не изменится.") },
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
            title = { Text("Какой день следующий?") },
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
                                    "LIGHT" -> "Лёгкий день"
                                    else -> "$item · ${WorkoutCatalog.mainFocus(item)}"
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
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(
                buildAnnotatedString {
                    append("Skill")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("Flow") }
                },
                fontSize = 21.sp,
                fontWeight = FontWeight.Black
            )
            Row {
                IconButton(onClick = onStats) { Icon(Icons.Outlined.BarChart, "Статистика") }
                IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, "Настройки") }
            }
        }

        if (unfinished != null) {
            val session = unfinished.session
            val workout = WorkoutCatalog.byCode(session.workoutCode)
            val total = workout?.exercises?.sumOf { it.totalSets }
            Panel(MaterialTheme.colorScheme.primaryContainer) {
                Text("Тренировка не закончена", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${workout?.title ?: session.workoutCode}. Пройдено подходов: ${unfinished.sets.count { it.setIndex > 0 }}" + (total?.let { " из $it" } ?: ""))
                BigButton("Продолжить", enabled = !resuming, onClick = {
                    resuming = true
                    scope.launch {
                        try {
                            onResume(session.workoutCode, vm.resumeWorkout(unfinished))
                        } finally {
                            resuming = false
                        }
                    }
                })
                TextButton(onClick = { showDiscard = true }, enabled = !resuming) { Text("Удалить") }
            }
        }

        val current = code
        val workout = current?.let(WorkoutCatalog::byCode)
        when {
            pausedReason != null -> Panel(MaterialTheme.colorScheme.surface) {
                Text("Программа на паузе", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Причина: ${pausedReason?.lowercase()}. Очередь тренировок ждёт тебя.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                BigButton("Вернуться к тренировкам", onClick = { vm.resumeProgram(); pausedReason = null })
            }

            current == "REST" -> Panel(MaterialTheme.colorScheme.surface) {
                Text("День отдыха", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Сегодня без тренировки. Отметь отдых, чтобы перейти к следующему дню.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                BigButton("Отдых выполнен", onClick = {
                    scope.launch {
                        vm.markRestCycleDone().join()
                        refresh()
                    }
                })
            }

            workout != null -> TodayCard(workout, canStart = unfinished == null, onStart = { onStart(workout.code) })
        }

        CycleTrack(cycleIndex)

        Column {
            Text("Рекорды", Modifier.padding(bottom = 8.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            records.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    pair.forEach { (id, name, unit) -> Record(name, bestValue(id), unit, Modifier.weight(1f)) }
                }
            }
        }

        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TextButton(onClick = { showDayPicker = true }) { Text("Выбрать другой день") }
            if (pausedReason == null) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Поставить на паузу:", Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf("Болезнь", "Травма").forEach { reason ->
                    TextButton(onClick = { vm.pauseProgram(reason); pausedReason = reason }) { Text(reason) }
                }
            }
        }
    }
}

@Composable
private fun Panel(color: Color, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = color, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(10.dp)) { content() }
    }
}

@Composable
private fun TodayCard(workout: WorkoutTemplate, canStart: Boolean, onStart: () -> Unit) {
    var expanded by remember(workout.code) { mutableStateOf(false) }
    Panel(MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
                Text(workout.title, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                Text(workout.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                workout.code.take(1),
                Modifier.padding(start = 12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                style = digits(84.sp)
            )
        }
        Column {
            workout.exercises.groupBy { it.block }.forEach { (block, exercises) ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween) {
                    Text(block, Modifier.weight(1f), fontWeight = if (expanded) FontWeight.Bold else FontWeight.Normal)
                    Text("${exercises.sumOf { it.totalSets }}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (expanded) exercises.forEach {
                    Text("${it.name}, ${it.dose}", Modifier.padding(bottom = 8.dp), MaterialTheme.colorScheme.onSurfaceVariant, 14.sp)
                }
            }
            if (expanded) Text(workout.focusCue, Modifier.padding(top = 4.dp), fontSize = 14.sp)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Свернуть" else "Показать упражнения") }
        }
        BigButton("Начать · подходов: ${workout.exercises.sumOf { it.totalSets }}", onStart, enabled = canStart)
    }
}

/** The rolling queue: a skipped day does not move it. */
@Composable
private fun CycleTrack(currentIndex: Int) {
    val colors = MaterialTheme.colorScheme
    Box {
        Box(Modifier.fillMaxWidth().padding(horizontal = 28.dp).padding(top = 18.dp).height(2.dp).background(colors.outlineVariant))
        Row(Modifier.fillMaxWidth()) {
            WorkoutCatalog.cycle.forEachIndexed { index, item ->
                val isCurrent = index == currentIndex
                val isDone = index < currentIndex
                Column(Modifier.weight(1f), Arrangement.spacedBy(5.dp), Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) colors.primary else if (isDone) colors.primaryContainer else colors.surface)
                            .border(2.dp, if (isCurrent || isDone) Color.Transparent else colors.outlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            when (item) { "LIGHT" -> "L"; "REST" -> "–"; else -> item },
                            color = if (isCurrent) colors.onPrimary else if (isDone) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        when (item) {
                            "A" -> "Горизонт"
                            "B" -> "Угол"
                            "C" -> "Жим"
                            "D" -> "Шпагаты"
                            "LIGHT" -> "Лёгкий"
                            else -> "Отдых"
                        },
                        color = if (isCurrent) colors.onBackground else colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun Record(name: String, value: String, unit: String, modifier: Modifier) {
    Column(modifier) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(name, Modifier.padding(top = 8.dp), MaterialTheme.colorScheme.onSurfaceVariant, 13.sp, maxLines = 1)
        Row(Modifier.padding(bottom = 8.dp)) {
            Text(value, Modifier.alignByBaseline(), fontSize = 23.sp, fontWeight = FontWeight.Bold)
            if (value != "—") Text(" $unit", Modifier.alignByBaseline(), MaterialTheme.colorScheme.onSurfaceVariant, 13.sp)
        }
    }
}
