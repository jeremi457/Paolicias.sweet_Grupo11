package com.example.myappnavigation.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappnavigation.data.repository.AuthRepository
import com.example.myappnavigation.model.RegisterModel
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    private val repository = AuthRepository()

    var uiState by mutableStateOf(RegisterModel())
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onNameChanged(name: String) { uiState = uiState.copy(name = name, errorMessage = null) }
    fun onEmailChanged(email: String) { uiState = uiState.copy(email = email, errorMessage = null) }
    fun onPasswordChanged(password: String) { uiState = uiState.copy(password = password, errorMessage = null) }
    fun onConfirmPasswordChanged(confirmPassword: String) {
        uiState = uiState.copy(confirmPassword = confirmPassword, errorMessage = null)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    fun onRegisterClick(context: Context, onSuccess: () -> Unit) {
        val state = uiState
        val email = state.email.trim()

        if (state.name.isBlank() || email.isBlank() || state.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Por favor completa todos los campos.")
            return
        }
        if (!isValidEmail(email)) {
            uiState = uiState.copy(errorMessage = "Ingresa un correo electrónico válido.")
            return
        }
        if (state.password.length < 8) {
            uiState = uiState.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres.")
            return
        }
        if (state.password != state.confirmPassword) {
            uiState = uiState.copy(errorMessage = "Las contraseñas no coinciden.")
            return
        }

        cargando = true
        viewModelScope.launch {
            val resultado = repository.registrar(state.name.trim(), email, state.password)
            cargando = false
            if (resultado.isSuccess) {
                uiState = uiState.copy(errorMessage = null)
                onSuccess()
            } else {
                uiState = uiState.copy(errorMessage = resultado.exceptionOrNull()?.message)
            }
        }
    }
}