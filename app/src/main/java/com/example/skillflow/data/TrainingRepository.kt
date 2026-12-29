package com.example.skillflow.data

import kotlinx.coroutines.flow.Flow

/** A workout that was started but not finished yet, with the sets saved so far. */
data class ActiveWorkout(
    val session: WorkoutSessionEntity,
    val sets: List<SetResultEntity>
)

class TrainingRepository(private val dao: WorkoutDao) {
    val sessions: Flow<List<WorkoutSessionEntity>> = dao.observeSessions()
    val allSets: Flow<List<SetResultEntity>> = dao.observeAllSets()

    suspend fun state(): ProgramStateEntity {
        val existing = dao.getProgramState()
        if (existing != null) return existing
        return ProgramStateEntity().also { dao.putProgramState(it) }
    }

    suspend fun updateState(state: ProgramStateEntity) = dao.putProgramState(state)

    suspend fun activeWorkout(): ActiveWorkout? =
        dao.getActiveSession()?.let { ActiveWorkout(it, dao.getSessionSets(it.id)) }

    suspend fun savedSets(code: String, startedAt: Long): List<SetResultEntity> =
        dao.findActiveSession(code, startedAt)?.let { dao.getSessionSets(it.id) }.orEmpty()

    suspend fun saveSet(code: String, startedAt: Long, result: SetResultEntity) =
        dao.saveSet(code, startedAt, result)

    suspend fun completeWorkout(code: String, startedAt: Long, cycle: List<String>) =
        dao.completeSession(code, startedAt, cycle)

    /**
     * Moves the start forward by the time spent away, so that a workout continued
     * hours later does not get an hours-long duration in the statistics.
     */
    suspend fun resumeWorkout(active: ActiveWorkout): Long {
        val lastActivity = active.sets.maxOfOrNull { it.createdAt } ?: active.session.startedAt
        val away = (System.currentTimeMillis() - lastActivity).coerceAtLeast(0L)
        val startedAt = active.session.startedAt + away
        dao.updateSession(active.session.copy(startedAt = startedAt))
        return startedAt
    }

    suspend fun discardWorkout(active: ActiveWorkout) = dao.discardSession(active.session.id)
}
