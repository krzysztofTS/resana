package com.example.resana.network

import com.example.resana.model.User
import kotlinx.coroutines.delay

/**
 * Repozytorium odpowiedzialne za operacje autoryzacji.
 * Obecnie symuluje komunikację z serwerem.
 */
class AuthRepository {

    /**
     * Loguje użytkownika na podstawie danych wejściowych.
     * Symuluje opóźnienie sieciowe i zwraca użytkownika, jeśli dane są poprawne.
     */
    suspend fun login(username: String, password: String): Result<User> {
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
