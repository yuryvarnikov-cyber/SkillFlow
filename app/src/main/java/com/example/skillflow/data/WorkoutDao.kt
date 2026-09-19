package com.example.skillflow.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert
    suspend fun insertSet(result: SetResultEntity)

    @Query("SELECT * FROM set_results ORDER BY createdAt DESC")
    fun observeAllSets(): Flow<List<SetResultEntity>>

    @Query("SELECT * FROM set_results WHERE exerciseId = :exerciseId ORDER BY createdAt DESC")
    fun observeSetsForExercise(exerciseId: String): Flow<List<SetResultEntity>>

    @Query("SELECT * FROM program_state WHERE id = 1 LIMIT 1")
    suspend fun getProgramState(): ProgramStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putProgramState(state: ProgramStateEntity)
}
