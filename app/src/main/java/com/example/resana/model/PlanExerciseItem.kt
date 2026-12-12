package com.example.resana.model

data class PlanExerciseItem(
    val exercise: Exercise,
    val customSets: Int = exercise.defaultSets,
    val customReps: Int = exercise.defaultReps,
    val customDurationSeconds: Int = exercise.durationSeconds,
    val restBetweenSetsSeconds: Int = 60,
    val order: Int = 0
)
