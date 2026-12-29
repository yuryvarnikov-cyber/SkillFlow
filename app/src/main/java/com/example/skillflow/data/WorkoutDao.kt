package com.example.skillflow.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' ORDER BY id DESC LIMIT 1")
    suspend fun getActiveSession(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' AND workoutCode = :code AND startedAt = :startedAt LIMIT 1")
    suspend fun findActiveSession(code: String, startedAt: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM set_results WHERE sessionId = :sessionId ORDER BY id")
    suspend fun getSessionSets(sessionId: Long): List<SetResultEntity>

    @Query("DELETE FROM set_results WHERE sessionId = :sessionId")
    suspend fun deleteSessionSets(sessionId: Long)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId AND status = 'IN_PROGRESS'")
    suspend fun deleteActiveSession(sessionId: Long)

    /** Saves one set right away. The session row appears together with its first set. */
    @Transaction
    suspend fun saveSet(code: String, startedAt: Long, result: SetResultEntity) {
        val sessionId = findActiveSession(code, startedAt)?.id
            ?: insertSession(WorkoutSessionEntity(workoutCode = code, startedAt = startedAt))
        // A repeated tap or a restored screen must not store the same set twice.
        val alreadySaved = getSessionSets(sessionId).any {
            it.exerciseId == result.exerciseId && it.setIndex == result.setIndex && it.side == result.side
        }
        if (!alreadySaved) insertSet(result.copy(sessionId = sessionId))
    }

    /** Finishes the session and moves the cycle in one transaction. */
    @Transaction
    suspend fun completeSession(code: String, startedAt: Long, cycle: List<String>) {
        val session = findActiveSession(code, startedAt) ?: return
        updateSession(session.copy(completedAt = System.currentTimeMillis(), status = "COMPLETED"))
        val state = getProgramState() ?: ProgramStateEntity()
        val index = state.cycleIndex % cycle.size
        // If another day was selected while this workout was unfinished, keep that choice.
        if (cycle[index] == code) putProgramState(state.copy(cycleIndex = (index + 1) % cycle.size))
    }

    @Transaction
    suspend fun discardSession(sessionId: Long) {
        deleteSessionSets(sessionId)
        deleteActiveSession(sessionId)
    }

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert
    suspend fun insertSet(result: SetResultEntity)

    @Query("SELECT set_results.* FROM set_results INNER JOIN workout_sessions ON set_results.sessionId = workout_sessions.id WHERE workout_sessions.status = 'COMPLETED' ORDER BY set_results.createdAt DESC")
    fun observeAllSets(): Flow<List<SetResultEntity>>

    @Query("SELECT set_results.* FROM set_results INNER JOIN workout_sessions ON set_results.sessionId = workout_sessions.id WHERE workout_sessions.status = 'COMPLETED' AND set_results.exerciseId = :exerciseId ORDER BY set_results.createdAt DESC")
    fun observeSetsForExercise(exerciseId: String): Flow<List<SetResultEntity>>

    @Query("SELECT * FROM program_state WHERE id = 1 LIMIT 1")
    suspend fun getProgramState(): ProgramStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putProgramState(state: ProgramStateEntity)
}
