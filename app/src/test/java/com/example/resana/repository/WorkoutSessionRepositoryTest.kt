package com.example.resana.repository

import com.example.resana.data.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WorkoutSessionRepositoryTest {

    private lateinit var repository: WorkoutSessionRepository

    @Before
    fun setUp() {
        repository = InMemoryWorkoutSessionRepository()
    }

    @Test
    fun `startSession creates active session with exercise logs matching plan`() {
        val plan = SampleData.samplePlans.first()

        val session = repository.startSession(plan)

        assertNotNull(repository.activeSession.value)
        assertEquals(plan.id, session.planId)
        assertEquals(plan.title, session.planTitle)
        assertEquals(plan.exercises.size, session.exerciseLogs.size)
    }

    @Test
    fun `finishSession moves active session to finished sessions list`() {
        val plan = SampleData.samplePlans.first()
        val session = repository.startSession(plan)

        val finished = repository.finishSession(session.id)

        assertNotNull(finished)
        assertTrue(finished!!.isFinished)
        assertNull(repository.activeSession.value)
        assertTrue(repository.sessions.value.any { it.id == session.id })
    }

    @Test
    fun `cancelSession removes active session without saving`() {
        val plan = SampleData.samplePlans.first()
        val session = repository.startSession(plan)

        repository.cancelSession(session.id)

        assertNull(repository.activeSession.value)
        assertTrue(repository.sessions.value.none { it.id == session.id })
    }
}
