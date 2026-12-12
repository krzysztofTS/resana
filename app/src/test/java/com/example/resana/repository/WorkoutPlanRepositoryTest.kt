package com.example.resana.repository

import com.example.resana.data.SampleData
import com.example.resana.model.Difficulty
import com.example.resana.model.WorkoutPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WorkoutPlanRepositoryTest {

    private lateinit var repository: WorkoutPlanRepository

    @Before
    fun setUp() {
        repository = InMemoryWorkoutPlanRepository()
    }

    @Test
    fun `initial workout plans are pre-populated with seed data`() {
        val plans = repository.workoutPlans.value
        assertTrue("Workout plans should be initialized with seed data", plans.isNotEmpty())
    }

    @Test
    fun `addPlan adds plan to StateFlow`() {
        val newPlan = WorkoutPlan(
            id = "test_plan_1",
            title = "Testowy Plan",
            description = "Opis zestawu",
            category = "Kardio",
            level = Difficulty.MEDIUM
        )

        repository.addPlan(newPlan)

        val plans = repository.workoutPlans.value
        assertTrue(plans.contains(newPlan))
        assertEquals(newPlan, repository.getPlanById("test_plan_1"))
    }

    @Test
    fun `updatePlan modifies existing plan`() {
        val original = repository.workoutPlans.value.first()
        val updated = original.copy(title = "Zmieniony Zbiór")

        repository.updatePlan(updated)

        val fetched = repository.getPlanById(original.id)
        assertNotNull(fetched)
        assertEquals("Zmieniony Zbiór", fetched?.title)
    }

    @Test
    fun `deletePlan removes plan from StateFlow`() {
        val toDelete = repository.workoutPlans.value.first()

        repository.deletePlan(toDelete.id)

        val plans = repository.workoutPlans.value
        assertTrue(!plans.contains(toDelete))
        assertNull(repository.getPlanById(toDelete.id))
    }

    @Test
    fun `addExerciseToPlan and removeExerciseFromPlan work correctly`() {
        val plan = repository.workoutPlans.value.first()
        val exerciseToAdd = SampleData.exerciseDeadlift

        repository.addExerciseToPlan(
            planId = plan.id,
            exercise = exerciseToAdd,
            customSets = 4,
            customReps = 6
        )

        var updatedPlan = repository.getPlanById(plan.id)
        assertNotNull(updatedPlan)
        assertTrue(updatedPlan!!.exercises.any { it.exercise.id == exerciseToAdd.id })

        repository.removeExerciseFromPlan(plan.id, exerciseToAdd.id)
        updatedPlan = repository.getPlanById(plan.id)
        assertTrue(updatedPlan!!.exercises.none { it.exercise.id == exerciseToAdd.id })
    }

    @Test
    fun `searchPlans filters by category and difficulty`() {
        val results = repository.searchPlans(category = "Siłowy", level = Difficulty.MEDIUM)
        assertTrue(results.all { it.category.equals("Siłowy", ignoreCase = true) && it.level == Difficulty.MEDIUM })
    }
}
