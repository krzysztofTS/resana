package com.example.resana.model

import java.util.UUID

data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val muscleGroup: MuscleGroup,
    val difficulty: Difficulty,
    val mediaType: MediaType,
    val mediaUrl: String,
    val durationSeconds: Int = 0,
    val defaultReps: Int = 10,
    val defaultSets: Int = 3
) {
    val isTimed: Boolean
        get() = durationSeconds > 0
}
