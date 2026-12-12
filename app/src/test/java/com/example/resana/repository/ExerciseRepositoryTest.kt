package com.example.resana.repository

import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MediaType
import com.example.resana.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExerciseRepositoryTest {

    private lateinit var repository: ExerciseRepository

    @Before
    fun setUp() {
        repository = InMemoryExerciseRepository()
    }

    @Test
    fun `initial exercises list is pre-populated with seed data`() {
        val initialList = repository.exercises.value
        assertTrue("Seed data should contain exercises", initialList.isNotEmpty())
    }

    @Test
    fun `addExercise adds a new exercise to StateFlow`() {
        val newExercise = Exercise(
            id = "test_ex_1",
            title = "Test Pompki",
            description = "Opis testowy",
            muscleGroup = MuscleGroup.CHEST,
            difficulty = Difficulty.EASY,
            mediaType = MediaType.IMAGE,
            mediaUrl = "https://example.com/image.jpg"
        )

        repository.addExercise(newExercise)

        val updatedList = repository.exercises.value
        assertTrue(updatedList.contains(newExercise))
        assertEquals(newExercise, repository.getExerciseById("test_ex_1"))
    }

    @Test
    fun `updateExercise modifies existing exercise`() {
        val original = repository.exercises.value.first()
        val updated = original.copy(title = "Zaktualizowany Tytuł")

        repository.updateExercise(updated)

        val fetched = repository.getExerciseById(original.id)
        assertNotNull(fetched)
        assertEquals("Zaktualizowany Tytuł", fetched?.title)
    }

    @Test
    fun `deleteExercise removes exercise from StateFlow`() {
        val toDelete = repository.exercises.value.first()

        repository.deleteExercise(toDelete.id)

        val updatedList = repository.exercises.value
        assertTrue(!updatedList.contains(toDelete))
        assertNull(repository.getExerciseById(toDelete.id))
    }

    @Test
    fun `searchExercises filters by query, muscleGroup, and difficulty`() {
        val results = repository.searchExercises(
            query = "Pompki",
            muscleGroup = MuscleGroup.CHEST,
            difficulty = Difficulty.EASY
        )
        assertTrue(results.all { it.muscleGroup == MuscleGroup.CHEST && it.difficulty == Difficulty.EASY })
        assertTrue(results.any { it.title.contains("Pompki", ignoreCase = true) })
    }
}
