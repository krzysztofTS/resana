package com.example.resana.ui.admin

import androidx.lifecycle.ViewModel
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MediaType
import com.example.resana.model.MuscleGroup
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class EditExerciseViewModel(
    private val exerciseRepository: ExerciseRepository = AppRepositories.exerciseRepository
) : ViewModel() {

    private val _exerciseId = MutableStateFlow<String?>(null)
    val exerciseId: StateFlow<String?> = _exerciseId.asStateFlow()

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _muscleGroup = MutableStateFlow(MuscleGroup.CHEST)
    val muscleGroup: StateFlow<MuscleGroup> = _muscleGroup.asStateFlow()

    private val _difficulty = MutableStateFlow(Difficulty.EASY)
    val difficulty: StateFlow<Difficulty> = _difficulty.asStateFlow()

    private val _mediaType = MutableStateFlow(MediaType.IMAGE)
    val mediaType: StateFlow<MediaType> = _mediaType.asStateFlow()

    private val _mediaUrl = MutableStateFlow("")
    val mediaUrl: StateFlow<String> = _mediaUrl.asStateFlow()

    private val _defaultSets = MutableStateFlow(3)
    val defaultSets: StateFlow<Int> = _defaultSets.asStateFlow()

    private val _defaultReps = MutableStateFlow(10)
    val defaultReps: StateFlow<Int> = _defaultReps.asStateFlow()

    private val _durationSeconds = MutableStateFlow(0)
    val durationSeconds: StateFlow<Int> = _durationSeconds.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadExercise(id: String?) {
        if (id == null) {
            _exerciseId.value = null
            _title.value = ""
            _description.value = ""
            _muscleGroup.value = MuscleGroup.CHEST
            _difficulty.value = Difficulty.EASY
            _mediaType.value = MediaType.IMAGE
            _mediaUrl.value = ""
            _defaultSets.value = 3
            _defaultReps.value = 10
            _durationSeconds.value = 0
            return
        }

        val existing = exerciseRepository.getExerciseById(id)
        if (existing != null) {
            _exerciseId.value = existing.id
            _title.value = existing.title
            _description.value = existing.description
            _muscleGroup.value = existing.muscleGroup
            _difficulty.value = existing.difficulty
            _mediaType.value = existing.mediaType
            _mediaUrl.value = existing.mediaUrl
            _defaultSets.value = existing.defaultSets
            _defaultReps.value = existing.defaultReps
            _durationSeconds.value = existing.durationSeconds
        }
    }

    fun setTitle(value: String) {
        _title.value = value
        _errorMessage.value = null
    }

    fun setDescription(value: String) {
        _description.value = value
    }

    fun setMuscleGroup(value: MuscleGroup) {
        _muscleGroup.value = value
    }

    fun setDifficulty(value: Difficulty) {
        _difficulty.value = value
    }

    fun setMediaType(value: MediaType) {
        _mediaType.value = value
    }

    fun setMediaUrl(value: String) {
        _mediaUrl.value = value
    }

    fun setDefaultSets(value: Int) {
        _defaultSets.value = value.coerceAtLeast(1)
    }

    fun setDefaultReps(value: Int) {
        _defaultReps.value = value.coerceAtLeast(0)
    }

    fun setDurationSeconds(value: Int) {
        _durationSeconds.value = value.coerceAtLeast(0)
    }

    fun saveExercise(): Boolean {
        if (_title.value.isBlank()) {
            _errorMessage.value = "Tytuł ćwiczenia nie może być pusty!"
            return false
        }

        val idToSave = _exerciseId.value ?: UUID.randomUUID().toString()
        val exercise = Exercise(
            id = idToSave,
            title = _title.value.trim(),
            description = _description.value.trim(),
            muscleGroup = _muscleGroup.value,
            difficulty = _difficulty.value,
            mediaType = _mediaType.value,
            mediaUrl = _mediaUrl.value.trim(),
            defaultSets = _defaultSets.value,
            defaultReps = _defaultReps.value,
            durationSeconds = _durationSeconds.value
        )

        if (_exerciseId.value == null) {
            exerciseRepository.addExercise(exercise)
        } else {
            exerciseRepository.updateExercise(exercise)
        }

        return true
    }
}
