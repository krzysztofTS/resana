package com.example.resana.repository

import com.example.resana.data.SampleData
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.PlanExerciseItem
import com.example.resana.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryWorkoutPlanRepository(
    initialPlans: List<WorkoutPlan> = SampleData.samplePlans
) : WorkoutPlanRepository {

    private val _workoutPlans = MutableStateFlow<List<WorkoutPlan>>(initialPlans)
    override val workoutPlans: StateFlow<List<WorkoutPlan>> = _workoutPlans.asStateFlow()

    override fun getPlanById(id: String): WorkoutPlan? {
        return _workoutPlans.value.find { it.id == id }
    }

    override fun observePlanById(id: String): Flow<WorkoutPlan?> {
        return _workoutPlans.map { plans -> plans.find { it.id == id } }
    }

    override fun addPlan(plan: WorkoutPlan) {
        val currentList = _workoutPlans.value.toMutableList()
        currentList.removeAll { it.id == plan.id }
        currentList.add(0, plan)
        _workoutPlans.value = currentList.toList()
    }

    override fun updatePlan(plan: WorkoutPlan) {
        val currentList = _workoutPlans.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == plan.id }
        if (index != -1) {
            currentList[index] = plan
            _workoutPlans.value = currentList.toList()
        } else {
            addPlan(plan)
        }
    }

    override fun deletePlan(id: String) {
        val currentList = _workoutPlans.value.toMutableList()
        val removed = currentList.removeAll { it.id == id }
        if (removed) {
            _workoutPlans.value = currentList.toList()
        }
    }

    override fun addExerciseToPlan(
        planId: String,
        exercise: Exercise,
        customSets: Int,
        customReps: Int,
        customDurationSeconds: Int,
        restBetweenSetsSeconds: Int
    ) {
        val plan = getPlanById(planId) ?: return
        val existingItems = plan.exercises.toMutableList()
        val nextOrder = (existingItems.maxOfOrNull { it.order } ?: 0) + 1
        val newItem = PlanExerciseItem(
            exercise = exercise,
            customSets = customSets,
            customReps = customReps,
            customDurationSeconds = customDurationSeconds,
            restBetweenSetsSeconds = restBetweenSetsSeconds,
            order = nextOrder
        )
        existingItems.add(newItem)
        val updatedPlan = plan.copy(exercises = existingItems.toList())
        updatePlan(updatedPlan)
    }

    override fun removeExerciseFromPlan(planId: String, exerciseId: String) {
        val plan = getPlanById(planId) ?: return
        val updatedItems = plan.exercises.filterNot { it.exercise.id == exerciseId }
        val updatedPlan = plan.copy(exercises = updatedItems)
        updatePlan(updatedPlan)
    }

    override fun updateExerciseInPlan(planId: String, item: PlanExerciseItem) {
        val plan = getPlanById(planId) ?: return
        val currentItems = plan.exercises.toMutableList()
        val index = currentItems.indexOfFirst { it.exercise.id == item.exercise.id }
        if (index != -1) {
            currentItems[index] = item
            val updatedPlan = plan.copy(exercises = currentItems.toList())
            updatePlan(updatedPlan)
        }
    }

    override fun searchPlans(
        query: String,
        category: String?,
        level: Difficulty?
    ): List<WorkoutPlan> {
        return _workoutPlans.value.filter { plan ->
            val matchesQuery = query.isBlank() ||
                    plan.title.contains(query, ignoreCase = true) ||
                    plan.description.contains(query, ignoreCase = true) ||
                    plan.category.contains(query, ignoreCase = true)
            val matchesCategory = category.isNullOrBlank() || plan.category.equals(category, ignoreCase = true)
            val matchesLevel = level == null || plan.level == level
            matchesQuery && matchesCategory && matchesLevel
        }
    }
}
