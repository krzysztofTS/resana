package com.example.resana.repository

object AppRepositories {
    val exerciseRepository: ExerciseRepository by lazy {
        InMemoryExerciseRepository()
    }

    val workoutPlanRepository: WorkoutPlanRepository by lazy {
        InMemoryWorkoutPlanRepository()
    }

    val workoutSessionRepository: WorkoutSessionRepository by lazy {
        InMemoryWorkoutSessionRepository()
    }
}
