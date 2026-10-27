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

    @Transaction
    suspend fun insertCompletedWorkout(code: String, startedAt: Long, results: List<SetResultEntity>) {
        val sessionId = insertSession(
            WorkoutSessionEntity(
                workoutCode = code,
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = "COMPLETED"
            )
        )
        results.forEach { insertSet(it.copy(sessionId = sessionId)) }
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
