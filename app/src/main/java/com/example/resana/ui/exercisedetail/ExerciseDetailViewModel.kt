package com.example.resana.ui.exercisedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resana.model.Exercise
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExerciseDetailViewModel(
    private val exerciseRepository: ExerciseRepository = AppRepositories.exerciseRepository
) : ViewModel() {

    private val _exercise = MutableStateFlow<Exercise?>(null)
    val exercise: StateFlow<Exercise?> = _exercise.asStateFlow()

    fun loadExercise(exerciseId: String) {
        viewModelScope.launch {
            exerciseRepository.observeExerciseById(exerciseId).collect { found ->
                _exercise.value = found
            }
        }
    }
}
