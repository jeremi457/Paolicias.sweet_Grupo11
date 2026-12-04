package com.example.myappnavigation.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappnavigation.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AdminStaffFormViewModel : ViewModel() {
    private val repository = AuthRepository()

    var nombre by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var exito by mutableStateOf<String?>(null)
        private set

    fun onNombreChanged(valor: String) { nombre = valor; errorMessage = null; exito = null }
    fun onEmailChanged(valor: String) { email = valor; errorMessage = null; exito = null }
    fun onPasswordChanged(valor: String) { password = valor; errorMessage = null; exito = null }

    fun crear() {
        val nombreLimpio = nombre.trim()
        val correo = email.trim()
        if (nombreLimpio.isBlank() || correo.isBlank() || password.isBlank()) {
            errorMessage = "Completa todos los campos."
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            errorMessage = "Ingresa un correo electrónico válido."
            return
        }
        if (password.length < 8) {
            errorMessage = "La contraseña debe tener al menos 8 caracteres."
            return
        }
        cargando = true
        viewModelScope.launch {
            // El interceptor de Retrofit agrega el Bearer token del administrador
            val resultado = repository.registrarStaff(nombreLimpio, correo, password)
            cargando = false
            if (resultado.isSuccess) {
                exito = "Cuenta de personal creada para $correo."
                nombre = ""
                email = ""
                password = ""
            } else {
                errorMessage = resultado.exceptionOrNull()?.message
            }
        }
    }
}