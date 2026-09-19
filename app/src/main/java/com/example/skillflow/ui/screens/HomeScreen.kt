package com.example.skillflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skillflow.model.WorkoutCatalog
import com.example.skillflow.ui.MainViewModel

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onStart: (String) -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit
) {
    var code by remember { mutableStateOf<String?>(null) }
    var pausedReason by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        val state = vm.currentState()
        code = WorkoutCatalog.cycle[state.cycleIndex % WorkoutCatalog.cycle.size]
        pausedReason = state.pausedReason
    }

    LaunchedEffect(Unit) { refresh() }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("SkillFlow", style = MaterialTheme.typography.headlineMedium)
        Text("Rolling schedule: пропущенный календарный день не ломает очередь.")

        if (pausedReason != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Программа на паузе", style = MaterialTheme.typography.titleLarge)
                    Text("Причина: $pausedReason")
                    Button(onClick = { vm.resumeProgram(); pausedReason = null }) { Text("Готов вернуться") }
                }
            }
        } else {
            val current = code
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Следующая тренировка", style = MaterialTheme.typography.labelLarge)
                    if (current == "REST") {
                        Text("Отдых", style = MaterialTheme.typography.headlineSmall)
                        Text("После отдыха очередь продолжится со следующей тренировки.")
                        Button(onClick = { vm.markRestCycleDone(); code = null }) { Text("Отдых выполнен") }
                        LaunchedEffect(code) { if (code == null) refresh() }
                    } else {
                        val workout = current?.let(WorkoutCatalog::byCode)
                        Text(workout?.title ?: "Загрузка…", style = MaterialTheme.typography.headlineSmall)
                        Text(workout?.subtitle.orEmpty())
                        Button(
                            onClick = { current?.let(onStart) },
                            enabled = current != null,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Начать") }
                        Text("Если сегодня пропустишь — эта тренировка останется следующей.")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.pauseProgram("Болезнь"); pausedReason = "Болезнь" }) { Text("Болею") }
                OutlinedButton(onClick = { vm.pauseProgram("Травма"); pausedReason = "Травма" }) { Text("Травма") }
            }
        }

        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = onStats, modifier = Modifier.fillMaxWidth()) { Text("Статистика") }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("Настройки и backup") }
    }
}
