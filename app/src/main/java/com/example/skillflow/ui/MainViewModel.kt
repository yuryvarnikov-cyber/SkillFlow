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
import kotlinx.coroutines.flow.StateFlow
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

    suspend fun startSession(code: String): Pair<Long, Long> {
        val startedAt = System.currentTimeMillis()
        val id = repo.startSession(code)
        return id to startedAt
    }

    suspend fun saveSet(result: SetResultEntity) = repo.saveSet(result)

    fun saveSetLater(result: SetResultEntity) {
        viewModelScope.launch { repo.saveSet(result) }
    }

    fun completeSession(sessionId: Long, code: String, startedAt: Long) {
        viewModelScope.launch {
            repo.completeSession(sessionId, code, startedAt)
            val state = repo.state()
            repo.updateState(state.copy(cycleIndex = (state.cycleIndex + 1) % WorkoutCatalog.cycle.size))
        }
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
