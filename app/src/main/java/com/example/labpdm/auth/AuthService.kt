package com.example.labpdm.auth

import retrofit2.http.Body
import retrofit2.http.POST

data class Credentials(val username: String, val password: String)

data class TokenResponse(val token: String)

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body credentials: Credentials): TokenResponse

    @POST("auth/signup")
    suspend fun signup(@Body credentials: Credentials): TokenResponse
}
