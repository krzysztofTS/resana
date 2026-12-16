package com.example.resana.repository

import com.example.resana.model.User
import com.example.resana.network.AuthRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.Exception

class AuthRepositoryTest {

    private val repository = AuthRepositoryImpl()

    @Test
    fun `login with correct credentials returns success`() = runTest {
        val result = repository.login("admin", "admin123")
        
        assertTrue(result.isSuccess)
        assertEquals("admin", result.getOrNull()?.username)
        assertEquals("ADMIN", result.getOrNull()?.role)
    }

    @Test
    fun `login with incorrect credentials returns failure`() = runTest {
        val result = repository.login("wrong", "wrong")
        
        assertTrue(result.isFailure)
        assertEquals("Nieprawidłowy login lub hasło.", result.exceptionOrNull()?.message)
    }
}
