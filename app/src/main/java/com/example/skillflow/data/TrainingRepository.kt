package com.example.skillflow.data

import kotlinx.coroutines.flow.Flow

class TrainingRepository(private val dao: WorkoutDao) {
    val sessions: Flow<List<WorkoutSessionEntity>> = dao.observeSessions()
    val allSets: Flow<List<SetResultEntity>> = dao.observeAllSets()

    suspend fun state(): ProgramStateEntity {
        val existing = dao.getProgramState()
        if (existing != null) return existing
        return ProgramStateEntity().also { dao.putProgramState(it) }
    }

    suspend fun updateState(state: ProgramStateEntity) = dao.putProgramState(state)

    suspend fun completeWorkout(code: String, startedAt: Long, results: List<SetResultEntity>) {
        dao.insertCompletedWorkout(code, startedAt, results)
    }
}
