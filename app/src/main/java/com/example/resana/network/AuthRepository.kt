package com.example.resana.network

import com.example.resana.model.User
import kotlinx.coroutines.delay

/**
 * Interfejs dla operacji autoryzacji.
 */
interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
}

/**
 * Implementacja repozytorium odpowiedzialnego za operacje autoryzacji.
 * Obecnie symuluje komunikację z serwerem.
 */
class AuthRepositoryImpl : AuthRepository {

    /**
     * Loguje użytkownika na podstawie danych wejściowych.
     * Symuluje opóźnienie sieciowe i zwraca użytkownika, jeśli dane są poprawne.
     */
    override suspend fun login(username: String, password: String): Result<User> {
        delay(1000) // Symulacja opóźnienia sieciowego

        // Symulacja prostej logiki serwera
        return if (username == "admin" && password == "admin123") {
            Result.success(User(
                id = "1",
                username = "admin",
                role = "ADMIN"
            ))
        } else {
            Result.failure(Exception("Nieprawidłowy login lub hasło."))
        }
    }
}
