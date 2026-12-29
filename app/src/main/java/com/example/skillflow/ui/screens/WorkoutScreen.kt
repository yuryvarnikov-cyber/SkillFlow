package com.example.skillflow.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.skillflow.data.SetResultEntity
import com.example.skillflow.model.ExerciseUnit
import com.example.skillflow.model.MainExercise
import com.example.skillflow.model.Progress
import com.example.skillflow.model.ProgressHint
import com.example.skillflow.model.SideMode
import com.example.skillflow.model.WorkoutTemplate
import com.example.skillflow.ui.MainViewModel
import com.example.skillflow.ui.components.BigButton
import com.example.skillflow.ui.components.ExerciseIllustration
import com.example.skillflow.ui.components.StepProgress
import com.example.skillflow.ui.components.TrainingHeader
import com.example.skillflow.ui.components.TrainingSignal
import com.example.skillflow.ui.components.WhiteBar
import com.example.skillflow.ui.components.digits
import com.example.skillflow.ui.components.formatTime
import com.example.skillflow.ui.components.nowMs
import com.example.skillflow.ui.components.rememberTrainingSignals
import com.example.skillflow.ui.components.secondsUntil
import com.example.skillflow.ui.theme.LightSystemBarIcons
import com.example.skillflow.ui.theme.PhaseColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    var showSkip by rememberSaveable { mutableStateOf(false) }
    // Marked on the result card, stored together with the set.
    var hurts by rememberSaveable { mutableStateOf(false) }
    var painToday by remember { mutableStateOf(emptySet<String>()) }
    var doneSets by remember { mutableIntStateOf(0) }
    val history by vm.history.collectAsState()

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

    LaunchedEffect(effectiveStart, item == null) {
        val saved = vm.savedSets(workout.code, effectiveStart)
        painToday = painToday + saved.filter { it.unit == Progress.PAIN }.map { it.exerciseId }
        doneSets = saved.count { !Progress.isMark(it.unit) }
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
            Modifier.fillMaxSize().systemBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.weight(1f))
            Text("Тренировка завершена", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(workout.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatTime(totalSeconds), style = digits(76.sp), color = MaterialTheme.colorScheme.primary)
            Text("Вместе с разминкой и отдыхом. Подходов: $doneSets.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            BigButton(
                "Завершить тренировку",
                tall = true,
                enabled = !completing,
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
                }
            )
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
        hurts = false
        showResult = true
    }

    // A mark is stored like a set, so an unfinished workout continues from the right place.
    fun mark(set: PlannedSet, unit: String, index: Int = set.setIndex) = SetResultEntity(
        sessionId = 0L,
        exerciseId = set.exercise.id,
        exerciseName = set.exercise.name,
        setIndex = index,
        side = set.side,
        unit = unit,
        actualValue = 0.0
    )

    fun skipExercise(pain: Boolean) {
        if (saving) return
        saving = true
        val skipped = plan.drop(position).takeWhile { it.exercise.id == item.exercise.id }
        scope.launch {
            try {
                if (pain) vm.saveSet(workout.code, effectiveStart, mark(item, Progress.PAIN, 0))
                skipped.forEach { vm.saveSet(workout.code, effectiveStart, mark(it, Progress.SKIPPED)) }
                position += skipped.size - 1
                nextSet()
            } finally {
                saving = false
            }
        }
    }

    if (showSkip) {
        AlertDialog(
            onDismissRequest = { showSkip = false },
            title = { Text("Пропустить упражнение?") },
            text = { Text("На статистику это не повлияет. Если больно, отметь это: в следующий раз приложение напомнит.") },
            confirmButton = {
                Button(onClick = { showSkip = false; skipExercise(pain = false) }) { Text("Пропустить") }
            },
            dismissButton = {
                TextButton(onClick = { showSkip = false; skipExercise(pain = true) }) { Text("Больно, пропустить") }
                TextButton(onClick = { showSkip = false }) { Text("Отмена") }
            }
        )
    }

    fun saveResult() {
        if (saving) return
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
                if (hurts) {
                    vm.saveSet(workout.code, effectiveStart, mark(item, Progress.PAIN, 0))
                    painToday = painToday + item.exercise.id
                }
                showResult = false
                savedCurrent = true
                if (rest <= 0) nextSet()
            } finally {
                saving = false
            }
        }
    }

    val next = plan.getOrNull(position + 1)
    when {
        prepRunning -> PhaseScreen(PhaseColors.Prepare) { digitSize ->
            Caption("Приготовься", item.exercise.name)
            Spacer(Modifier.weight(1f))
            PhaseDigits(prepRemaining.toString(), digitSize)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { prepEndsAt = 0L }) { Text("Отменить", color = Color.White, fontSize = 17.sp) }
        }

        timerRunning -> PhaseScreen(PhaseColors.Work, Modifier.clickable(onClickLabel = "Закончить подход") { openResult() }) { digitSize ->
            Caption(item.exercise.name, item.sideLabel)
            Spacer(Modifier.weight(1f))
            PhaseDigits((rawTenths / 10).toString(), digitSize, ",${rawTenths % 10}")
            Spacer(Modifier.height(24.dp))
            WhiteBar((rawTenths / 10f / item.exercise.targetMax.toFloat()))
            Text("Цель ${item.exercise.goal} сек", Modifier.padding(top = 8.dp), color = Color.White, fontSize = 17.sp)
            Spacer(Modifier.weight(1f))
            Text("Коснись экрана, чтобы закончить", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }

        showResult || savedCurrent -> PhaseScreen(PhaseColors.Rest) { digitSize ->
            if (next != null) {
                Caption(if (rest > 0) "Отдых" else "Отдых окончен", null)
                PhaseDigits(formatTime(rest.toLong()), digitSize * 0.72f)
                WhiteBar(rest / item.exercise.restSeconds.coerceAtLeast(1).toFloat(), Modifier.padding(top = 12.dp))
            } else {
                Caption("Последний подход выполнен", null)
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 20.dp).verticalScroll(rememberScrollState()),
                Arrangement.Center,
                Alignment.CenterHorizontally
            ) {
                if (showResult) {
                    ResultCard(
                        unit = item.exercise.unit,
                        timerTenths = rawTenths,
                        value = actual.toInt(),
                        enabled = !saving,
                        hurts = hurts,
                        onHurts = { hurts = !hurts },
                        onChange = { actual = (actual + it).coerceAtLeast(0.0) },
                        onSave = ::saveResult
                    )
                } else {
                    BigButton("Начать раньше", onClick = { nextSet() })
                }
            }
            if (next != null) Text(
                "Дальше: ${next.exercise.name}" + (next.sideLabel?.let { ", ${it.lowercase()}" } ?: "") +
                    if (next.exercise.setsPerSide > 1) ", подход ${next.setIndex}" else "",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        else -> Column(Modifier.fillMaxSize().systemBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
            TrainingHeader("${position + 1} из ${plan.size}", totalSeconds, onClose = { showExit = true })
            StepProgress(plan.size, position, Modifier.padding(top = 8.dp, bottom = 20.dp))
            val scroll = rememberScrollState()
            LaunchedEffect(position) { scroll.scrollTo(0) }
            Column(Modifier.weight(1f).verticalScroll(scroll), Arrangement.spacedBy(14.dp)) {
                Text(item.exercise.name, fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.sideLabel?.let { Tag(it) }
                    if (item.exercise.setsPerSide > 1) Tag("Подход ${item.setIndex} из ${item.exercise.setsPerSide}")
                    if (item.sideLabel == null && item.exercise.setsPerSide == 1) Tag(item.exercise.block)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Цель", Modifier.alignByBaseline(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.exercise.goal, Modifier.alignByBaseline(), style = digits(54.sp))
                    Text(item.exercise.unitLabel, Modifier.alignByBaseline(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val hint = remember(history, item) {
                    Progress.hint(item.exercise, history.resultsOf(item.exercise.id, item.side))
                }
                val hurtBefore = remember(history, item) { history.hurtLastTime(item.exercise.id) }
                HintCard(hint, item.exercise.id in painToday, hurtBefore)
                ExerciseIllustration(
                    item.exercise.id, item.side, item.exercise.videoAsset, Modifier.fillMaxWidth().height(190.dp)
                )
                if (item.exercise.note.isNotBlank()) {
                    Text(item.exercise.note, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
                }
            }
            Text(
                when {
                    next == null -> "Последний подход"
                    next.exercise.id != item.exercise.id -> "Дальше: ${next.exercise.name}"
                    next.side != item.side -> if (next.side == "L") "Дальше: левая сторона" else "Дальше: правая сторона"
                    else -> "Дальше: ещё один подход"
                },
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (item.exercise.unit == ExerciseUnit.SECONDS) {
                BigButton("Старт", tall = true, onClick = {
                    rawTenths = 0
                    prepRemaining = 3
                    prepEndsAt = nowMs() + 3_000L
                })
            } else {
                BigButton("Готово", tall = true, onClick = { openResult() })
            }
            TextButton(
                onClick = { showSkip = true },
                enabled = !saving,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) { Text("Пропустить упражнение") }
        }
    }
}

/** Results of one exercise and side by workout, the newest workout first, sets in their order. */
private fun List<SetResultEntity>.resultsOf(exerciseId: String, side: String?): List<List<Double>> =
    filter { it.exerciseId == exerciseId && it.side == side && !Progress.isMark(it.unit) }
        .groupBy { it.sessionId }.values
        .sortedByDescending { sets -> sets.maxOf { it.createdAt } }
        .map { sets -> sets.sortedBy { it.setIndex }.map { it.actualValue } }

private fun List<SetResultEntity>.hurtLastTime(exerciseId: String): Boolean {
    val own = filter { it.exerciseId == exerciseId }
    val lastSession = own.maxByOrNull { it.createdAt }?.sessionId ?: return false
    return own.any { it.sessionId == lastSession && it.unit == Progress.PAIN }
}

@Composable
private fun HintCard(hint: ProgressHint?, painToday: Boolean, painLastTime: Boolean) {
    val colors = MaterialTheme.colorScheme
    val pain = painToday || painLastTime
    if (hint == null && !pain) return
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (pain) colors.errorContainer else colors.surface,
        contentColor = if (pain) colors.onErrorContainer else colors.onSurface
    ) {
        Column(Modifier.padding(14.dp), Arrangement.spacedBy(4.dp)) {
            if (hint != null) Text("В прошлый раз: ${hint.lastTime}", fontWeight = FontWeight.Bold)
            if (pain) Text(
                if (painToday) "Сегодня здесь было больно. Лучше пропусти остальное."
                else "В прошлый раз здесь было больно. Начни вполсилы, а если боль вернётся, пропусти."
            ) else hint?.advice?.let { Text(it) }
        }
    }
}

private val PlannedSet.sideLabel: String?
    get() = when (side) { "R" -> "Правая"; "L" -> "Левая"; else -> null }

private val MainExercise.goal: String
    get() = when {
        targetMin == targetMax -> targetMax.toInt().toString()
        targetMin == 0.0 -> "до ${targetMax.toInt()}"
        else -> "${targetMin.toInt()}–${targetMax.toInt()}"
    }

private val MainExercise.unitLabel: String
    get() = if (unit == ExerciseUnit.SECONDS) "сек" else "повт"

/** The whole screen in the phase colour; the digits are as large as the screen allows. */
@Composable
private fun PhaseScreen(color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.(Dp) -> Unit) {
    LightSystemBarIcons()
    BoxWithConstraints(Modifier.fillMaxSize().background(color).then(modifier).systemBarsPadding().padding(20.dp)) {
        val digitSize = min(maxWidth * 0.52f, maxHeight * 0.3f)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) { content(digitSize) }
    }
}

@Composable
private fun Caption(title: String, subtitle: String?) {
    Text(title, Modifier.padding(top = 12.dp), Color.White, 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    if (subtitle != null) Text(subtitle, color = Color.White, fontSize = 17.sp, textAlign = TextAlign.Center)
}

@Composable
private fun PhaseDigits(main: String, size: Dp, fraction: String = "") {
    // Sized in dp: a large system font must not push the timer off the screen.
    val fitted = if (main.length > 2 && fraction.isNotEmpty()) size * 0.7f else size
    val big = with(LocalDensity.current) { fitted.toSp() }
    Row {
        Text(main, Modifier.alignByBaseline(), Color.White, style = digits(big), maxLines = 1)
        if (fraction.isNotEmpty()) {
            Text(fraction, Modifier.alignByBaseline(), Color.White, style = digits(big * 0.46f), maxLines = 1)
        }
    }
}

@Composable
private fun Tag(text: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
        Text(
            text,
            Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ResultCard(
    unit: ExerciseUnit,
    timerTenths: Int,
    value: Int,
    enabled: Boolean,
    hurts: Boolean,
    onHurts: () -> Unit,
    onChange: (Double) -> Unit,
    onSave: () -> Unit
) {
    val seconds = unit == ExerciseUnit.SECONDS
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
            Text(if (seconds) "Сколько продержался?" else "Сколько повторений?", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                StepButton("−", "Меньше", enabled) { onChange(-1.0) }
                Row {
                    Text(value.toString(), Modifier.alignByBaseline(), style = digits(60.sp))
                    Text(if (seconds) " сек" else " повт", Modifier.alignByBaseline(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StepButton("+", "Больше", enabled) { onChange(1.0) }
            }
            if (seconds) Text(
                "Таймер показал ${timerTenths / 10},${timerTenths % 10}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilterChip(hurts, onHurts, label = { Text("Было больно") }, enabled = enabled)
            BigButton("Сохранить", onSave, enabled = enabled)
        }
    }
}

@Composable
private fun StepButton(sign: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.size(68.dp).semantics { contentDescription = label }
    ) { Text(sign, fontSize = 32.sp, fontWeight = FontWeight.Medium) }
}
