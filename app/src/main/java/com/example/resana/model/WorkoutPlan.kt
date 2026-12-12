package com.example.resana.model

import java.util.UUID

data class WorkoutPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String,
    val level: Difficulty,
    val exercises: List<PlanExerciseItem> = emptyList(),
    val coverImageUrl: String = ""
) {
    val exerciseCount: Int
        get() = exercises.size

    val totalSets: Int
        get() = exercises.sumOf { it.customSets }
}
