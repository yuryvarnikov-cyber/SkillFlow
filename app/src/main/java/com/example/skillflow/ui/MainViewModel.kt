package com.example.skillflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillflow.data.AppDatabase
import com.example.skillflow.data.ProgramStateEntity
import com.example.skillflow.data.SetResultEntity
import com.example.skillflow.data.TrainingRepository
import com.example.skillflow.model.WorkoutCatalog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = TrainingRepository(AppDatabase.get(application).workoutDao())

    val sessions = repo.sessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allSets = repo.allSets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun currentState(): ProgramStateEntity = repo.state()

    suspend fun nextWorkoutCode(): String {
        val state = repo.state()
        return WorkoutCatalog.cycle[state.cycleIndex % WorkoutCatalog.cycle.size]
    }

    suspend fun completeWorkout(code: String, startedAt: Long, results: List<SetResultEntity>) {
        repo.completeWorkout(code, startedAt, results)
        val state = repo.state()
        repo.updateState(state.copy(cycleIndex = (state.cycleIndex + 1) % WorkoutCatalog.cycle.size))
    }

    suspend fun selectNextWorkout(code: String) {
        val index = WorkoutCatalog.cycle.indexOf(code)
        require(index >= 0) { "Unknown workout code: $code" }
        val state = repo.state()
        repo.updateState(state.copy(cycleIndex = index))
    }

    fun markRestCycleDone() {
        viewModelScope.launch {
            val state = repo.state()
            repo.updateState(state.copy(cycleIndex = (state.cycleIndex + 1) % WorkoutCatalog.cycle.size))
        }
    }

    fun pauseProgram(reason: String) {
        viewModelScope.launch {
            val state = repo.state()
            repo.updateState(state.copy(pausedReason = reason, pausedAt = System.currentTimeMillis()))
        }
    }

    fun resumeProgram() {
        viewModelScope.launch {
            val state = repo.state()
            repo.updateState(state.copy(pausedReason = null, pausedAt = null))
        }
    }
}
