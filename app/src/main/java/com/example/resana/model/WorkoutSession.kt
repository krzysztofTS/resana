package com.example.resana.model

import java.util.UUID

data class SetLog(
    val setNumber: Int,
    val repsDone: Int = 0,
    val weightKg: Double = 0.0,
    val durationSeconds: Int = 0,
    val isCompleted: Boolean = false
)

data class ExerciseLog(
    val exerciseId: String,
    val exerciseTitle: String,
    val sets: List<SetLog> = emptyList(),
    val isCompleted: Boolean = false
)

data class WorkoutSession(
    val id: String = UUID.randomUUID().toString(),
    val planId: String? = null,
    val planTitle: String,
    val startTimeMillis: Long = System.currentTimeMillis(),
    val endTimeMillis: Long? = null,
    val totalDurationSeconds: Int = 0,
    val exerciseLogs: List<ExerciseLog> = emptyList(),
    val notes: String = "",
    val isFinished: Boolean = false
)
