package com.example.myappnavigation.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val nombre: String, val rol: String)

data class RegistroRequest(val nombre: String, val email: String, val password: String)

data class UsuarioDto(val id: Int, val nombre: String, val email: String, val rol: String)

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): LoginResponse

    @POST("auth/registro/staff")
    suspend fun registroStaff(@Body request: RegistroRequest): UsuarioDto
}