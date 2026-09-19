package com.example.skillflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutCode: String,
    val startedAt: Long,
    val completedAt: Long? = null,
    val status: String = "IN_PROGRESS"
)

@Entity(tableName = "set_results")
data class SetResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val setIndex: Int,
    val side: String? = null,
    val unit: String,
    val rawValue: Double? = null,
    val actualValue: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "program_state")
data class ProgramStateEntity(
    @PrimaryKey val id: Int = 1,
    val cycleIndex: Int = 0,
    val pausedReason: String? = null,
    val pausedAt: Long? = null
)
