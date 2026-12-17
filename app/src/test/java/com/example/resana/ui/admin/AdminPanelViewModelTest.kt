package com.example.resana.ui.admin

import com.example.resana.MainCoroutineRule
import com.example.resana.auth.AuthManager
import com.example.resana.model.User
import com.example.resana.repository.InMemoryExerciseRepository
import com.example.resana.repository.InMemoryWorkoutPlanRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminPanelViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var exerciseRepository: InMemoryExerciseRepository
    private lateinit var workoutPlanRepository: InMemoryWorkoutPlanRepository
    private lateinit var viewModel: AdminPanelViewModel

    @Before
    fun setUp() {
        exerciseRepository = InMemoryExerciseRepository()
        workoutPlanRepository = InMemoryWorkoutPlanRepository()
        viewModel = AdminPanelViewModel(exerciseRepository, workoutPlanRepository)
    }

    @Test
    fun `setSelectedTab updates selected tab`() {
        assertEquals(AdminTab.EXERCISES, viewModel.selectedTab.value)

        viewModel.setSelectedTab(AdminTab.WORKOUT_PLANS)

        assertEquals(AdminTab.WORKOUT_PLANS, viewModel.selectedTab.value)
    }

    @Test
    fun `searchQuery filters exercises list`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.exercises.collect {}
        }

        val firstExercise = exerciseRepository.exercises.value.first()
        viewModel.setSearchQuery(firstExercise.title)

        val filtered = viewModel.exercises.value
        assertTrue(filtered.any { it.id == firstExercise.id })
    }

    @Test
    fun `deleteExercise removes exercise from repository`() {
        val exerciseToDelete = exerciseRepository.exercises.value.first()

        viewModel.deleteExercise(exerciseToDelete.id)

        assertNull(exerciseRepository.getExerciseById(exerciseToDelete.id))
    }

    @Test
    fun `deleteWorkoutPlan removes workout plan from repository`() {
        val planToDelete = workoutPlanRepository.workoutPlans.value.first()

        viewModel.deleteWorkoutPlan(planToDelete.id)

        assertNull(workoutPlanRepository.getPlanById(planToDelete.id))
    }
}
