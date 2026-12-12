package com.example.resana.repository

import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.PlanExerciseItem
import com.example.resana.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WorkoutPlanRepository {
    val workoutPlans: StateFlow<List<WorkoutPlan>>

    fun getPlanById(id: String): WorkoutPlan?
    fun observePlanById(id: String): Flow<WorkoutPlan?>
    fun addPlan(plan: WorkoutPlan)
    fun updatePlan(plan: WorkoutPlan)
    fun deletePlan(id: String)
    fun addExerciseToPlan(
        planId: String,
        exercise: Exercise,
        customSets: Int = exercise.defaultSets,
        customReps: Int = exercise.defaultReps,
        customDurationSeconds: Int = exercise.durationSeconds,
        restBetweenSetsSeconds: Int = 60
    )
    fun removeExerciseFromPlan(planId: String, exerciseId: String)
    fun updateExerciseInPlan(planId: String, item: PlanExerciseItem)
    fun searchPlans(
        query: String = "",
        category: String? = null,
        level: Difficulty? = null
    ): List<WorkoutPlan>
}
