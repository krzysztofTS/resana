package com.example.resana.ui.catalog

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

enum class CatalogTab(val title: String) {
    WORKOUT_PLANS("Zestawy ćwiczeń"),
    EXERCISES("Baza ćwiczeń")
}

class CatalogViewModel(
    private val workoutPlanRepository: WorkoutPlanRepository = AppRepositories.workoutPlanRepository,
    private val exerciseRepository: ExerciseRepository = AppRepositories.exerciseRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(CatalogTab.WORKOUT_PLANS)
    val selectedTab: StateFlow<CatalogTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup: StateFlow<MuscleGroup?> = _selectedMuscleGroup.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    val selectedDifficulty: StateFlow<Difficulty?> = _selectedDifficulty.asStateFlow()

    val filteredWorkoutPlans: StateFlow<List<WorkoutPlan>> = combine(
        workoutPlanRepository.workoutPlans,
        _searchQuery,
        _selectedMuscleGroup,
        _selectedDifficulty
    ) { plans, query, muscleGroup, difficulty ->
        plans.filter { plan ->
            val matchesQuery = query.isBlank() ||
                    plan.title.contains(query, ignoreCase = true) ||
                    plan.description.contains(query, ignoreCase = true) ||
                    plan.category.contains(query, ignoreCase = true)

            val matchesMuscleGroup = muscleGroup == null || plan.exercises.any {
                it.exercise.muscleGroup == muscleGroup
            }

            val matchesDifficulty = difficulty == null || plan.level == difficulty

            matchesQuery && matchesMuscleGroup && matchesDifficulty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredExercises: StateFlow<List<Exercise>> = combine(
        exerciseRepository.exercises,
        _searchQuery,
        _selectedMuscleGroup,
        _selectedDifficulty
    ) { exercises, query, muscleGroup, difficulty ->
        exercises.filter { exercise ->
            val matchesQuery = query.isBlank() ||
                    exercise.title.contains(query, ignoreCase = true) ||
                    exercise.description.contains(query, ignoreCase = true)

            val matchesMuscleGroup = muscleGroup == null || exercise.muscleGroup == muscleGroup
            val matchesDifficulty = difficulty == null || exercise.difficulty == difficulty

            matchesQuery && matchesMuscleGroup && matchesDifficulty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedTab(tab: CatalogTab) {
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

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedMuscleGroup.value = null
        _selectedDifficulty.value = null
    }
}
