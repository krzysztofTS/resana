package com.example.resana.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Catalog : Route

    @Serializable
    data class Login : Route // Nowa trasa dla logowania

    @Serializable
    data class ExerciseDetail(val exerciseId: String) : Route

    @Serializable
    data class WorkoutPlanDetail(val planId: String) : Route

    @Serializable
    data object AdminPanel : Route

    @Serializable
    data class ActiveWorkout(val planId: String) : Route

    @Serializable
    data class EditExercise(val exerciseId: String? = null) : Route

    @Serializable
    data class EditWorkoutPlan(val planId: String? = null) : Route
}