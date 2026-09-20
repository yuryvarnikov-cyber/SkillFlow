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

    suspend fun startSession(code: String, startedAt: Long = System.currentTimeMillis()): Long = dao.insertSession(
        WorkoutSessionEntity(workoutCode = code, startedAt = startedAt)
    )

    suspend fun saveSet(result: SetResultEntity) = dao.insertSet(result)

    suspend fun completeSession(sessionId: Long, code: String, startedAt: Long) {
        dao.updateSession(
            WorkoutSessionEntity(
                id = sessionId,
                workoutCode = code,
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = "COMPLETED"
            )
        )
    }
}
