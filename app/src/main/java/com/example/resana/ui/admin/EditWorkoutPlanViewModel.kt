package com.example.resana.ui.admin

import androidx.lifecycle.ViewModel
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.PlanExerciseItem
import com.example.resana.model.WorkoutPlan
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.ExerciseRepository
import com.example.resana.repository.WorkoutPlanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class EditWorkoutPlanViewModel(
    private val workoutPlanRepository: WorkoutPlanRepository = AppRepositories.workoutPlanRepository,
    private val exerciseRepository: ExerciseRepository = AppRepositories.exerciseRepository
) : ViewModel() {

    private val _planId = MutableStateFlow<String?>(null)
    val planId: StateFlow<String?> = _planId.asStateFlow()

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _category = MutableStateFlow("Siłowy")
    val category: StateFlow<String> = _category.asStateFlow()

    private val _level = MutableStateFlow(Difficulty.MEDIUM)
    val level: StateFlow<Difficulty> = _level.asStateFlow()

    private val _coverImageUrl = MutableStateFlow("")
    val coverImageUrl: StateFlow<String> = _coverImageUrl.asStateFlow()

    private val _exercises = MutableStateFlow<List<PlanExerciseItem>>(emptyList())
    val exercises: StateFlow<List<PlanExerciseItem>> = _exercises.asStateFlow()

    private val _availableExercises = MutableStateFlow<List<Exercise>>(emptyList())
    val availableExercises: StateFlow<List<Exercise>> = _availableExercises.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadPlan(id: String?) {
        _availableExercises.value = exerciseRepository.exercises.value
        if (id == null) {
            _planId.value = null
            _title.value = ""
            _description.value = ""
            _category.value = "Siłowy"
            _level.value = Difficulty.MEDIUM
            _coverImageUrl.value = ""
            _exercises.value = emptyList()
            return
        }

        val existing = workoutPlanRepository.getPlanById(id)
        if (existing != null) {
            _planId.value = existing.id
            _title.value = existing.title
            _description.value = existing.description
            _category.value = existing.category
            _level.value = existing.level
            _coverImageUrl.value = existing.coverImageUrl
            _exercises.value = existing.exercises
        }
    }

    fun setTitle(value: String) {
        _title.value = value
        _errorMessage.value = null
    }

    fun setDescription(value: String) {
        _description.value = value
    }

    fun setCategory(value: String) {
        _category.value = value
    }

    fun setLevel(value: Difficulty) {
        _level.value = value
    }

    fun setCoverImageUrl(value: String) {
        _coverImageUrl.value = value
    }

    fun addExerciseToPlan(
        exercise: Exercise,
        customSets: Int,
        customReps: Int,
        customDurationSeconds: Int,
        restBetweenSetsSeconds: Int
    ) {
        val currentList = _exercises.value.toMutableList()
        val nextOrder = (currentList.maxOfOrNull { it.order } ?: 0) + 1
        val item = PlanExerciseItem(
            exercise = exercise,
            customSets = customSets,
            customReps = customReps,
            customDurationSeconds = customDurationSeconds,
            restBetweenSetsSeconds = restBetweenSetsSeconds,
            order = nextOrder
        )
        currentList.add(item)
        _exercises.value = currentList.toList()
    }

    fun updateExerciseInPlan(index: Int, updatedItem: PlanExerciseItem) {
        val currentList = _exercises.value.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = updatedItem
            _exercises.value = currentList.toList()
        }
    }

    fun removeExerciseFromPlan(index: Int) {
        val currentList = _exercises.value.toMutableList()
        if (index in currentList.indices) {
            currentList.removeAt(index)
            _exercises.value = currentList.toList()
        }
    }

    fun moveExercise(fromIndex: Int, toIndex: Int) {
        val currentList = _exercises.value.toMutableList()
        if (fromIndex in currentList.indices && toIndex in currentList.indices) {
            val item = currentList.removeAt(fromIndex)
            currentList.add(toIndex, item)
            // update orders
            val reordered = currentList.mapIndexed { idx, itm -> itm.copy(order = idx + 1) }
            _exercises.value = reordered
        }
    }

    fun savePlan(): Boolean {
        if (_title.value.isBlank()) {
            _errorMessage.value = "Nazwa planu nie może być pusta!"
            return false
        }

        if (_exercises.value.isEmpty()) {
            _errorMessage.value = "Dodaj co najmniej jedno ćwiczenie do zestawu!"
            return false
        }

        val idToSave = _planId.value ?: UUID.randomUUID().toString()
        val plan = WorkoutPlan(
            id = idToSave,
            title = _title.value.trim(),
            description = _description.value.trim(),
            category = _category.value.trim().ifBlank { "Ogólny" },
            level = _level.value,
            exercises = _exercises.value,
            coverImageUrl = _coverImageUrl.value.trim()
        )

        if (_planId.value == null) {
            workoutPlanRepository.addPlan(plan)
        } else {
            workoutPlanRepository.updatePlan(plan)
        }

        return true
    }
}
