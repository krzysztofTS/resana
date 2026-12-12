package com.example.resana.ui.admin

import com.example.resana.MainCoroutineRule
import com.example.resana.model.Difficulty
import com.example.resana.model.MediaType
import com.example.resana.model.MuscleGroup
import com.example.resana.repository.InMemoryExerciseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditExerciseViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var repository: InMemoryExerciseRepository
    private lateinit var viewModel: EditExerciseViewModel

    @Before
    fun setUp() {
        repository = InMemoryExerciseRepository()
        viewModel = EditExerciseViewModel(repository)
    }

    @Test
    fun `loadExercise populates fields when id is provided`() {
        val existing = repository.exercises.value.first()

        viewModel.loadExercise(existing.id)

        assertEquals(existing.id, viewModel.exerciseId.value)
        assertEquals(existing.title, viewModel.title.value)
        assertEquals(existing.description, viewModel.description.value)
        assertEquals(existing.muscleGroup, viewModel.muscleGroup.value)
    }

    @Test
    fun `saveExercise returns false when title is blank`() {
        viewModel.loadExercise(null)
        viewModel.setTitle("")

        val result = viewModel.saveExercise()

        assertFalse(result)
        assertNotNull(viewModel.errorMessage.value)
    }

    @Test
    fun `saveExercise creates new exercise when fields are valid`() {
        viewModel.loadExercise(null)
        viewModel.setTitle("Nowe Ćwiczenie")
        viewModel.setDescription("Opis nowego ćwiczenia")
        viewModel.setMuscleGroup(MuscleGroup.BACK)
        viewModel.setDifficulty(Difficulty.ADVANCED)
        viewModel.setMediaType(MediaType.IMAGE)
        viewModel.setMediaUrl("https://example.com/test.jpg")
        viewModel.setDefaultSets(4)
        viewModel.setDefaultReps(12)

        val result = viewModel.saveExercise()

        assertTrue(result)
        assertNull(viewModel.errorMessage.value)

        val added = repository.exercises.value.find { it.title == "Nowe Ćwiczenie" }
        assertNotNull(added)
        assertEquals(MuscleGroup.BACK, added!!.muscleGroup)
        assertEquals(Difficulty.ADVANCED, added.difficulty)
        assertEquals(4, added.defaultSets)
        assertEquals(12, added.defaultReps)
    }

    @Test
    fun `saveExercise updates existing exercise when editing`() {
        val existing = repository.exercises.value.first()
        viewModel.loadExercise(existing.id)
        viewModel.setTitle("Zmieniona Nazwa")

        val result = viewModel.saveExercise()

        assertTrue(result)
        val updated = repository.getExerciseById(existing.id)
        assertNotNull(updated)
        assertEquals("Zmieniona Nazwa", updated!!.title)
    }
}
