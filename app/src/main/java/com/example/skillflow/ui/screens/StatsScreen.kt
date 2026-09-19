package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skillflow.ui.MainViewModel

@Composable
fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val sets by vm.allSets.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val grouped = sets.groupBy { it.exerciseName }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium)
        Text("Завершённых тренировок: ${sessions.count { it.status == "COMPLETED" }}")

        grouped.entries.take(10).forEach { (name, results) ->
            val best = results.maxOfOrNull { it.actualValue } ?: 0.0
            val avg = results.map { it.actualValue }.average()
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text("Лучший: ${String.format("%.1f", best)} · среднее: ${String.format("%.1f", avg)} · подходов: ${results.size}")
                }
            }
        }
        if (sets.isEmpty()) Text("После первой тренировки здесь появятся результаты.")
        OutlinedButton(onClick = onBack) { Text("Назад") }
    }
}
