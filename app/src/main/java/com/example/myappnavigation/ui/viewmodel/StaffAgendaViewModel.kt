package com.example.myappnavigation.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappnavigation.data.remote.AgendaDto
import com.example.myappnavigation.data.repository.ReservasRepository
import kotlinx.coroutines.launch

class StaffAgendaViewModel : ViewModel() {
    private val repository = ReservasRepository()

    var eventos by mutableStateOf<List<AgendaDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun cargarAgenda() {
        cargando = true
        errorMessage = null
        viewModelScope.launch {
            val resultado = repository.agenda()
            cargando = false
            if (resultado.isSuccess) {
                eventos = resultado.getOrThrow()
            } else {
                errorMessage = resultado.exceptionOrNull()?.message
            }
        }
    }
}