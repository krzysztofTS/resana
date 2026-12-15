package com.example.resana.api

import com.example.resana.model.User
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    data class LoginRequest(
        val username: String,
        val password: String
    )

    data class LoginResponse(
        val user: User,
        val token: String
    )
}
