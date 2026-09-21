package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillflow.ui.MainViewModel

private fun formatSessionTime(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}

private fun formatResult(value: Double, unit: String): String {
    val number = if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
    return if (unit == "SECONDS") "$number с" else "$number повт."
}

@Composable
fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val sets by vm.allSets.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val grouped = sets.groupBy { it.exerciseId }
    val completed = sessions.filter { it.status == "COMPLETED" && it.completedAt != null }
    val durations = completed.mapNotNull { s ->
        s.completedAt?.let { ((it - s.startedAt) / 1000L).coerceAtLeast(0L) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard("Тренировок", completed.size.toString(), Modifier.weight(1f))
            SummaryCard("Последняя", durations.firstOrNull()?.let(::formatSessionTime) ?: "—", Modifier.weight(1f))
            SummaryCard(
                "Среднее",
                if (durations.isNotEmpty()) formatSessionTime(durations.average().toLong()) else "—",
                Modifier.weight(1f)
            )
        }

        Text("Навыки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        grouped.entries.take(20).forEach { (_, results) ->
            val name = results.lastOrNull()?.exerciseName ?: "Упражнение"
            val unit = results.lastOrNull()?.unit ?: "REPS"
            val best = results.maxOfOrNull { it.actualValue } ?: 0.0
            val avg = results.map { it.actualValue }.average()
            val right = results.filter { it.side == "R" }
            val left = results.filter { it.side == "L" }

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Лучший: ${formatResult(best, unit)} · среднее: ${formatResult(avg, unit)} · подходов: ${results.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (right.isNotEmpty() && left.isNotEmpty()) {
                        val rightBest = right.maxOf { it.actualValue }
                        val rightAvg = right.map { it.actualValue }.average()
                        val leftBest = left.maxOf { it.actualValue }
                        val leftAvg = left.map { it.actualValue }.average()

                        Text(
                            "Правая: ${formatResult(rightBest, unit)} лучший · ${formatResult(rightAvg, unit)} среднее",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Левая: ${formatResult(leftBest, unit)} лучший · ${formatResult(leftAvg, unit)} среднее",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (sets.isEmpty()) {
            Text("После первой тренировки здесь появятся результаты.")
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
