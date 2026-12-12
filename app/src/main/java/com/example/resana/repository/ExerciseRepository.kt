package com.example.resana.repository

import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MuscleGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ExerciseRepository {
    val exercises: StateFlow<List<Exercise>>

    fun getExerciseById(id: String): Exercise?
    fun observeExerciseById(id: String): Flow<Exercise?>
    fun addExercise(exercise: Exercise)
    fun updateExercise(exercise: Exercise)
    fun deleteExercise(id: String)
    fun searchExercises(
        query: String = "",
        muscleGroup: MuscleGroup? = null,
        difficulty: Difficulty? = null
    ): List<Exercise>
}
