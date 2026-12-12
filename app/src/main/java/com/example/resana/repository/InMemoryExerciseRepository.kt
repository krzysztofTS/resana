package com.example.resana.repository

import com.example.resana.data.SampleData
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MuscleGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryExerciseRepository(
    initialExercises: List<Exercise> = SampleData.sampleExercises
) : ExerciseRepository {

    private val _exercises = MutableStateFlow<List<Exercise>>(initialExercises)
    override val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    override fun getExerciseById(id: String): Exercise? {
        return _exercises.value.find { it.id == id }
    }

    override fun observeExerciseById(id: String): Flow<Exercise?> {
        return _exercises.map { list -> list.find { it.id == id } }
    }

    override fun addExercise(exercise: Exercise) {
        val currentList = _exercises.value.toMutableList()
        currentList.removeAll { it.id == exercise.id }
        currentList.add(0, exercise)
        _exercises.value = currentList.toList()
    }

    override fun updateExercise(exercise: Exercise) {
        val currentList = _exercises.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == exercise.id }
        if (index != -1) {
            currentList[index] = exercise
            _exercises.value = currentList.toList()
        } else {
            addExercise(exercise)
        }
    }

    override fun deleteExercise(id: String) {
        val currentList = _exercises.value.toMutableList()
        val removed = currentList.removeAll { it.id == id }
        if (removed) {
            _exercises.value = currentList.toList()
        }
    }

    override fun searchExercises(
        query: String,
        muscleGroup: MuscleGroup?,
        difficulty: Difficulty?
    ): List<Exercise> {
        return _exercises.value.filter { exercise ->
            val matchesQuery = query.isBlank() ||
                    exercise.title.contains(query, ignoreCase = true) ||
                    exercise.description.contains(query, ignoreCase = true)
            val matchesMuscleGroup = muscleGroup == null || exercise.muscleGroup == muscleGroup
            val matchesDifficulty = difficulty == null || exercise.difficulty == difficulty
            matchesQuery && matchesMuscleGroup && matchesDifficulty
        }
    }
}
