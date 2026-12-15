package com.example.resana.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.resana.auth.AuthManager
import com.example.resana.ui.admin.AdminPanelScreen
import com.example.resana.ui.admin.EditExerciseScreen
import com.example.resana.ui.admin.EditWorkoutPlanScreen
import com.example.resana.ui.catalog.CatalogScreen
import com.example.resana.ui.exercisedetail.ExerciseDetailScreen
import com.example.resana.ui.plandetail.WorkoutPlanDetailScreen
import com.example.resana.ui.login.LoginScreen
import com.example.resana.ui.workout.ActiveWorkoutScreen

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Route.Catalog)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    ) { key ->
        NavEntry(key) { _ ->
            when (key) {
                is Route.Catalog -> {
                    CatalogScreen(
                        onNavigateToPlanDetail = { planId ->
                            backStack.add(Route.WorkoutPlanDetail(planId))
                        },
                        onNavigateToExerciseDetail = { exerciseId ->
                            backStack.add(Route.ExerciseDetail(exerciseId))
                        },
                        onNavigateToAdmin = {
                            if (AuthManager.isLoggedIn()) {
                                backStack.add(Route.AdminPanel)
                            } else {
                                backStack.add(Route.Login)
                            }
                        }
                    )
                }
                is Route.WorkoutPlanDetail -> {
                    WorkoutPlanDetailScreen(
                        planId = key.planId,
                        onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        onNavigateToExerciseDetail = { exerciseId ->
                            backStack.add(Route.ExerciseDetail(exerciseId))
                        },
                        onStartWorkout = { planId ->
                            backStack.add(Route.ActiveWorkout(planId))
                        }
                    )
                }
                is Route.ExerciseDetail -> {
                    ExerciseDetailScreen(
                        exerciseId = key.exerciseId,
                        onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
                    )
                }
                is Route.AdminPanel -> {
                    if (!AuthManager.isLoggedIn()) {
                        backStack.add(Route.Login)
                    } else {
                        AdminPanelScreen(
                            onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                            onNavigateToEditExercise = { exerciseId ->
                                backStack.add(Route.EditExercise(exerciseId))
                            },
                            onNavigateToEditWorkoutPlan = { planId ->
                                backStack.add(Route.EditWorkoutPlan(planId))
                            }
                        )
                    }
                }
                is Route.EditExercise -> {
                    if (!AuthManager.isLoggedIn()) {
                        backStack.add(Route.Login)
                    } else {
                        EditExerciseScreen(
                            exerciseId = key.exerciseId,
                            onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
                        )
                    }
                }
                is Route.EditWorkoutPlan -> {
                    if (!AuthManager.isLoggedIn()) {
                        backStack.add(Route.Login)
                    } else {
                        EditWorkoutPlanScreen(
                            planId = key.planId,
                            onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
                        )
                    }
                }
                is Route.ActiveWorkout -> {
                    ActiveWorkoutScreen(
                        planId = key.planId,
                        onNavigateBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
                    )
                }
                is Route.Login -> {
                    LoginScreen(
                        onLoginSuccess = {
                            backStack.add(Route.AdminPanel)
                        }
                    )
                }
            }
        }
    }
}
