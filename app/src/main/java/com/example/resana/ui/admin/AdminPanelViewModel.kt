package com.example.resana.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MuscleGroup
import com.example.resana.model.WorkoutPlan
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.ExerciseRepository
import com.example.resana.repository.WorkoutPlanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class AdminTab(val title: String) {
    EXERCISES("Zarządzaj ćwiczeniami"),
    WORKOUT_PLANS("Zarządzaj zestawami")
}

class AdminPanelViewModel(
    private val exerciseRepository: ExerciseRepository = AppRepositories.exerciseRepository,
    private val workoutPlanRepository: WorkoutPlanRepository = AppRepositories.workoutPlanRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AdminTab.EXERCISES)
    val selectedTab: StateFlow<AdminTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup: StateFlow<MuscleGroup?> = _selectedMuscleGroup.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    val selectedDifficulty: StateFlow<Difficulty?> = _selectedDifficulty.asStateFlow()

    val exercises: StateFlow<List<Exercise>> = combine(
        exerciseRepository.exercises,
        _searchQuery,
        _selectedMuscleGroup,
        _selectedDifficulty
    ) { list, query, muscle, diff ->
        list.filter { exercise ->
            val matchesQuery = query.isBlank() ||
                    exercise.title.contains(query, ignoreCase = true) ||
                    exercise.description.contains(query, ignoreCase = true)
            val matchesMuscle = muscle == null || exercise.muscleGroup == muscle
            val matchesDiff = diff == null || exercise.difficulty == diff
            matchesQuery && matchesMuscle && matchesDiff
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutPlans: StateFlow<List<WorkoutPlan>> = combine(
        workoutPlanRepository.workoutPlans,
        _searchQuery,
        _selectedDifficulty
    ) { list, query, diff ->
        list.filter { plan ->
            val matchesQuery = query.isBlank() ||
                    plan.title.contains(query, ignoreCase = true) ||
                    plan.description.contains(query, ignoreCase = true) ||
                    plan.category.contains(query, ignoreCase = true)
            val matchesDiff = diff == null || plan.level == diff
            matchesQuery && matchesDiff
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedTab(tab: AdminTab) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedMuscleGroup(muscleGroup: MuscleGroup?) {
        _selectedMuscleGroup.value = muscleGroup
    }

    fun setSelectedDifficulty(difficulty: Difficulty?) {
        _selectedDifficulty.value = difficulty
    }

    fun deleteExercise(exerciseId: String) {
        exerciseRepository.deleteExercise(exerciseId)
    }

    fun deleteWorkoutPlan(planId: String) {
        workoutPlanRepository.deletePlan(planId)
    }
}
