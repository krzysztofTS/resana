package com.example.resana.ui.plandetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resana.model.PlanExerciseItem
import com.example.resana.model.WorkoutPlan
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.WorkoutPlanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkoutPlanDetailViewModel(
    private val workoutPlanRepository: WorkoutPlanRepository = AppRepositories.workoutPlanRepository
) : ViewModel() {

    private val _workoutPlan = MutableStateFlow<WorkoutPlan?>(null)
    val workoutPlan: StateFlow<WorkoutPlan?> = _workoutPlan.asStateFlow()

    private val _previewExerciseItem = MutableStateFlow<PlanExerciseItem?>(null)
    val previewExerciseItem: StateFlow<PlanExerciseItem?> = _previewExerciseItem.asStateFlow()

    fun loadPlan(planId: String) {
        viewModelScope.launch {
            workoutPlanRepository.observePlanById(planId).collect { plan ->
                _workoutPlan.value = plan
            }
        }
    }

    fun openExercisePreview(item: PlanExerciseItem) {
        _previewExerciseItem.value = item
    }

    fun closeExercisePreview() {
        _previewExerciseItem.value = null
    }
}
