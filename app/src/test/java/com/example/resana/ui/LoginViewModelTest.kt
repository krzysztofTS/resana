package com.example.resana.ui.login

import com.example.resana.MainCoroutineRule
import com.example.resana.model.User
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.lang.Exception

// Fake repository for testing
class FakeAuthRepository(
    private val shouldSucceed: Boolean = true,
    private val user: User? = User(id = "1", username = "admin", role = "ADMIN")
) : com.example.resana.network.AuthRepository {
    override suspend fun login(username: String, password: String): Result<User> {
        return if (shouldSucceed) {
            Result.success(user!!)
        } else {
            Result.failure(Exception("Nieprawidłowy login lub hasło."))
        }
    }
}

class LoginViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @Test
    fun `onUsernameChange updates the username in uiState`() = runTest {
        val viewModel = LoginViewModel(FakeAuthRepository())
        viewModel.onUsernameChange("testUser")
        assertEquals("testUser", viewModel.uiState.value.username)
    }

    @Test
    fun `onPasswordChange updates the password in uiState`() = runTest {
        val viewModel = LoginViewModel(FakeAuthRepository())
        viewModel.onPasswordChange("testPass")
        assertEquals("testPass", viewModel.uiState.value.password)
    }

    @Test
    fun `onLoginClick with valid credentials sets isSuccess to true`() = runTest {
        val viewModel = LoginViewModel(FakeAuthRepository(shouldSucceed = true))
        
        viewModel.onLoginClick()
        
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isSuccess)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onLoginClick with invalid credentials sets errorMessage`() = runTest {
        val viewModel = LoginViewModel(FakeAuthRepository(shouldSucceed = false))
        
        viewModel.onLoginClick()
        
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isSuccess)
        assertEquals("Nieprawidłowy login lub hasło.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `resetState resets state to default`() = runTest {
        val viewModel = LoginViewModel(FakeAuthRepository(shouldSucceed = true))
        viewModel.onUsernameChange("test")
        viewModel.onLoginClick()
        
        assertTrue(viewModel.uiState.value.isSuccess)
        
        viewModel.resetState()
        
        val defaultState = LoginUiState()
        assertEquals(defaultState, viewModel.uiState.value)
    }
}
