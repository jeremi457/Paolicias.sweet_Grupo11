package com.example.myappnavigation.data.repository

import com.example.myappnavigation.data.remote.ApiConfig
import com.example.myappnavigation.data.remote.AuthApi
import com.example.myappnavigation.data.remote.LoginRequest
import com.example.myappnavigation.data.remote.LoginResponse
import com.example.myappnavigation.data.remote.RegistroRequest
import com.example.myappnavigation.data.remote.RetrofitFactory
import com.example.myappnavigation.data.remote.UsuarioDto
import com.example.myappnavigation.data.remote.llamarApi

class AuthRepository {
    private val api = RetrofitFactory.crear(ApiConfig.AUTH_URL, AuthApi::class.java)

    suspend fun login(email: String, password: String): Result<LoginResponse> =
        llamarApi { api.login(LoginRequest(email, password)) }

    suspend fun registrar(nombre: String, email: String, password: String): Result<LoginResponse> =
        llamarApi { api.registro(RegistroRequest(nombre, email, password)) }

    suspend fun registrarStaff(nombre: String, email: String, password: String): Result<UsuarioDto> =
        llamarApi { api.registroStaff(RegistroRequest(nombre, email, password)) }
}