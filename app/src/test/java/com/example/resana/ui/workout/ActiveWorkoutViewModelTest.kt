package com.example.resana.ui.workout

import com.example.resana.MainCoroutineRule
import com.example.resana.data.SampleData
import com.example.resana.repository.InMemoryWorkoutPlanRepository
import com.example.resana.repository.InMemoryWorkoutSessionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ActiveWorkoutViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var workoutPlanRepository: InMemoryWorkoutPlanRepository
    private lateinit var workoutSessionRepository: InMemoryWorkoutSessionRepository
    private lateinit var viewModel: ActiveWorkoutViewModel

    @Before
    fun setUp() {
        workoutPlanRepository = InMemoryWorkoutPlanRepository()
        workoutSessionRepository = InMemoryWorkoutSessionRepository()
        viewModel = ActiveWorkoutViewModel(workoutPlanRepository, workoutSessionRepository)
    }

    @Test
    fun `loadAndStartWorkout initializes workout session and timers`() {
        val plan = SampleData.samplePlans.first()

        viewModel.loadAndStartWorkout(plan.id)

        assertEquals(plan, viewModel.workoutPlan.value)
        assertNotNull(viewModel.workoutSession.value)
        assertEquals(0, viewModel.currentExerciseIndex.value)
        assertEquals(0, viewModel.currentSetIndex.value)
        assertEquals(false, viewModel.isWorkoutFinished.value)
    }

    @Test
    fun `completeCurrentSet marks set as completed and triggers rest`() {
        val plan = SampleData.samplePlans.first()
        viewModel.loadAndStartWorkout(plan.id)

        viewModel.completeCurrentSet(repsDone = 10)

        val session = viewModel.workoutSession.value
        assertNotNull(session)
        val firstExerciseLog = session!!.exerciseLogs.first()
        assertTrue(firstExerciseLog.sets.first().isCompleted)
        assertEquals(10, firstExerciseLog.sets.first().repsDone)
        assertTrue("Rest timer should start", viewModel.isResting.value)
    }

    @Test
    fun `skipRest stops resting and advances set`() {
        val plan = SampleData.samplePlans.first()
        viewModel.loadAndStartWorkout(plan.id)

        viewModel.completeCurrentSet(repsDone = 10)
        assertTrue(viewModel.isResting.value)

        viewModel.skipRest()

        assertEquals(false, viewModel.isResting.value)
        assertEquals(1, viewModel.currentSetIndex.value)
    }

    @Test
    fun `finishWorkout finishes session and sets isWorkoutFinished to true`() {
        val plan = SampleData.samplePlans.first()
        viewModel.loadAndStartWorkout(plan.id)

        viewModel.finishWorkout()

        assertTrue(viewModel.isWorkoutFinished.value)
        assertNotNull(viewModel.finishedSession.value)
        assertTrue(viewModel.finishedSession.value!!.isFinished)
    }
}
