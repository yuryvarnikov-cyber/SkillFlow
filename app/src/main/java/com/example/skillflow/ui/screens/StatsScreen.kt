package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

@Composable
fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val sets by vm.allSets.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val grouped = sets.groupBy { it.exerciseName }
    val completed = sessions.filter { it.status == "COMPLETED" && it.completedAt != null }
    val durations = completed.mapNotNull { s -> s.completedAt?.let { ((it - s.startedAt) / 1000L).coerceAtLeast(0L) } }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard("Тренировок", completed.size.toString(), Modifier.weight(1f))
            SummaryCard("Последняя", durations.firstOrNull()?.let(::formatSessionTime) ?: "—", Modifier.weight(1f))
            SummaryCard("Среднее", if (durations.isNotEmpty()) formatSessionTime(durations.average().toLong()) else "—", Modifier.weight(1f))
        }

        Text("Навыки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        grouped.entries.take(12).forEach { (name, results) ->
            val best = results.maxOfOrNull { it.actualValue } ?: 0.0
            val avg = results.map { it.actualValue }.average()
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Лучший: ${String.format("%.1f", best)} · среднее: ${String.format("%.1f", avg)} · подходов: ${results.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (sets.isEmpty()) Text("После первой тренировки здесь появятся результаты.")
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
