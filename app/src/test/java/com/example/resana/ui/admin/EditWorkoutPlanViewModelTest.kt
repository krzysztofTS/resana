package com.example.resana.ui.admin

import com.example.resana.MainCoroutineRule
import com.example.resana.model.Difficulty
import com.example.resana.repository.InMemoryExerciseRepository
import com.example.resana.repository.InMemoryWorkoutPlanRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditWorkoutPlanViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var exerciseRepository: InMemoryExerciseRepository
    private lateinit var workoutPlanRepository: InMemoryWorkoutPlanRepository
    private lateinit var viewModel: EditWorkoutPlanViewModel

    @Before
    fun setUp() {
        exerciseRepository = InMemoryExerciseRepository()
        workoutPlanRepository = InMemoryWorkoutPlanRepository()
        viewModel = EditWorkoutPlanViewModel(workoutPlanRepository, exerciseRepository)
    }

    @Test
    fun `loadPlan populates fields when id is provided`() {
        val existing = workoutPlanRepository.workoutPlans.value.first()

        viewModel.loadPlan(existing.id)

        assertEquals(existing.id, viewModel.planId.value)
        assertEquals(existing.title, viewModel.title.value)
        assertEquals(existing.description, viewModel.description.value)
        assertEquals(existing.exercises.size, viewModel.exercises.value.size)
    }

    @Test
    fun `addExerciseToPlan adds item to plan exercise list`() {
        viewModel.loadPlan(null)
        val exercise = exerciseRepository.exercises.value.first()

        viewModel.addExerciseToPlan(
            exercise = exercise,
            customSets = 3,
            customReps = 10,
            customDurationSeconds = 0,
            restBetweenSetsSeconds = 60
        )

        assertEquals(1, viewModel.exercises.value.size)
        assertEquals(exercise.id, viewModel.exercises.value.first().exercise.id)
    }

    @Test
    fun `savePlan returns false when title or exercise list is empty`() {
        viewModel.loadPlan(null)
        viewModel.setTitle("")

        val resultEmptyTitle = viewModel.savePlan()
        assertFalse(resultEmptyTitle)

        viewModel.setTitle("Test Plan")
        val resultEmptyExercises = viewModel.savePlan()
        assertFalse(resultEmptyExercises)
    }

    @Test
    fun `savePlan creates new plan when valid`() {
        viewModel.loadPlan(null)
        viewModel.setTitle("Nowy Plan FBW")
        viewModel.setDescription("Opis nowego planu")
        viewModel.setCategory("Siłowy")
        viewModel.setLevel(Difficulty.MEDIUM)

        val exercise = exerciseRepository.exercises.value.first()
        viewModel.addExerciseToPlan(exercise, 3, 10, 0, 60)

        val result = viewModel.savePlan()

        assertTrue(result)
        assertNull(viewModel.errorMessage.value)

        val created = workoutPlanRepository.workoutPlans.value.find { it.title == "Nowy Plan FBW" }
        assertNotNull(created)
        assertEquals("Siłowy", created!!.category)
        assertEquals(1, created.exercises.size)
    }
}
