package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillflow.data.SetResultEntity
import com.example.skillflow.data.WorkoutSessionEntity
import com.example.skillflow.model.WorkoutCatalog
import com.example.skillflow.ui.MainViewModel

private data class StatsSection(
    val code: String?,
    val label: String
)

private val statsSections = listOf(
    StatsSection(null, "Общая"),
    StatsSection("A", "A · OAHS"),
    StatsSection("B", "B · PRESS"),
    StatsSection("C", "C · HSPU"),
    StatsSection("D", "D · STRETCH"),
    StatsSection("LIGHT", "LIGHT")
)

private fun formatSessionTime(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}

private fun sessionDuration(session: WorkoutSessionEntity): Long? {
    val completedAt = session.completedAt ?: return null
    return ((completedAt - session.startedAt) / 1000L).coerceAtLeast(0L)
}

private fun formatResult(value: Double, unit: String): String {
    val number = if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format("%.1f", value)
    }
    return if (unit == "SECONDS") "$number с" else "$number повт."
}

@Composable
fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val sets by vm.allSets.collectAsState()
    val sessions by vm.sessions.collectAsState()
    var selectedCode by remember { mutableStateOf<String?>(null) }

    val completedAll = sessions.filter {
        it.status == "COMPLETED" && it.completedAt != null
    }

    val selectedSessions = if (selectedCode == null) {
        completedAll
    } else {
        completedAll.filter { it.workoutCode == selectedCode }
    }

    val selectedSessionIds = sessions
        .filter { selectedCode == null || it.workoutCode == selectedCode }
        .map { it.id }
        .toSet()

    val selectedSets = sets.filter { it.sessionId in selectedSessionIds }
    val durations = selectedSessions.mapNotNull(::sessionDuration)

    val lastDuration = selectedSessions
        .maxByOrNull { it.completedAt ?: Long.MIN_VALUE }
        ?.let(::sessionDuration)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Статистика",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(statsSections) { section ->
                FilterChip(
                    selected = selectedCode == section.code,
                    onClick = { selectedCode = section.code },
                    label = { Text(section.label) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard(
                "Тренировок",
                selectedSessions.size.toString(),
                Modifier.weight(1f)
            )
            SummaryCard(
                "Последняя",
                lastDuration?.let(::formatSessionTime) ?: "—",
                Modifier.weight(1f)
            )
            SummaryCard(
                "Среднее",
                if (durations.isNotEmpty()) {
                    formatSessionTime(durations.average().toLong())
                } else {
                    "—"
                },
                Modifier.weight(1f)
            )
        }

        if (selectedCode == null) {
            OverviewSection(sessions = completedAll)
        } else {
            val workout = WorkoutCatalog.byCode(selectedCode!!)
            Text(
                buildString {
                    append(selectedCode)
                    workout?.let {
                        append(" · ")
                        append(it.title)
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            workout?.subtitle?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ExerciseStatsSection(selectedSets)
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад")
        }
    }
}

@Composable
private fun OverviewSection(
    sessions: List<WorkoutSessionEntity>
) {
    Text(
        "По разделам",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )

    val orderedCodes = listOf("A", "B", "C", "D", "LIGHT")

    orderedCodes.forEach { code ->
        val workoutSessions = sessions.filter { it.workoutCode == code }
        val durations = workoutSessions.mapNotNull(::sessionDuration)
        val lastDuration = workoutSessions
            .maxByOrNull { it.completedAt ?: Long.MIN_VALUE }
            ?.let(::sessionDuration)

        val title = when (code) {
            "A" -> "A · OAHS"
            "B" -> "B · PRESS"
            "C" -> "C · HSPU"
            "D" -> "D · STRETCH"
            "LIGHT" -> "LIGHT · Восстановление"
            else -> code
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Тренировок: ${workoutSessions.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Последняя: ${lastDuration?.let(::formatSessionTime) ?: "—"} · среднее: ${if (durations.isNotEmpty()) formatSessionTime(durations.average().toLong()) else "—"}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ExerciseStatsSection(
    results: List<SetResultEntity>
) {
    if (results.isEmpty()) {
        Text("В этом разделе пока нет результатов.")
        return
    }

    val grouped = results.groupBy { it.exerciseId }

    grouped.entries
        .sortedBy { (_, values) -> values.minOfOrNull { it.createdAt } ?: Long.MAX_VALUE }
        .forEach { (_, exerciseResults) ->
            val latest = exerciseResults.maxByOrNull { it.createdAt }
            val name = latest?.exerciseName ?: "Упражнение"
            val unit = latest?.unit ?: "REPS"

            val best = exerciseResults.maxOfOrNull { it.actualValue } ?: 0.0
            val avg = exerciseResults.map { it.actualValue }.average()
            val last = latest?.actualValue ?: 0.0

            val right = exerciseResults.filter { it.side == "R" }
            val left = exerciseResults.filter { it.side == "L" }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Лучший: ${formatResult(best, unit)} · среднее: ${formatResult(avg, unit)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "Последний: ${formatResult(last, unit)} · подходов: ${exerciseResults.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (right.isNotEmpty() && left.isNotEmpty()) {
                        val rightBest = right.maxOf { it.actualValue }
                        val rightAvg = right.map { it.actualValue }.average()
                        val leftBest = left.maxOf { it.actualValue }
                        val leftAvg = left.map { it.actualValue }.average()

                        Text(
                            "Правая — лучший: ${formatResult(rightBest, unit)} · среднее: ${formatResult(rightAvg, unit)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Левая — лучший: ${formatResult(leftBest, unit)} · среднее: ${formatResult(leftAvg, unit)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
