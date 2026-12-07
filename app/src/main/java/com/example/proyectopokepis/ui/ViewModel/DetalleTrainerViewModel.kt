package com.example.proyectopokepis.ui.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.local.TokenManager
import com.example.proyectopokepis.data.remote.dto.TrainerDto
import com.example.proyectopokepis.data.repository.TrainerRepository
import com.example.proyectopokepis.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleTrainerViewModel(
    private val trainerId: Int,
    private val repository: TrainerRepository,
    tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TrainerDto>> = _uiState.asStateFlow()

    // Determina si el perfil cargado pertenece al usuario autenticado
    val isOwner: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { state, sessionId ->
        state is UiState.Success && sessionId != null && state.data.id == sessionId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainer(trainerId)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> {
                    val message = if (result.code == 404) "Entrenador no encontrado" else result.message
                    UiState.Error(message, result.code)
                }
            }
        }
    }
}