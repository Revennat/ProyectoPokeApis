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

class TrainersListViewModel(
    private val repository: TrainerRepository,
    tokenManager: TokenManager,
) : ViewModel() {

    private val _rawState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // ID del entrenador autenticado
    val currentTrainerId: StateFlow<Int?> = tokenManager.trainerId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Combina la lista de la API con el filtro local de búsqueda
    val uiState: StateFlow<UiState<List<TrainerDto>>> = combine(_rawState, _searchQuery) { state, query ->
        if (state is UiState.Success && query.isNotBlank()) {
            val q = query.trim()
            UiState.Success(
                state.data.filter { trainer ->
                    trainer.name.contains(q, ignoreCase = true) ||
                            trainer.region.contains(q, ignoreCase = true)
                }
            )
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        load()
    }

    fun load(isPullToRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isPullToRefresh) {
                _isRefreshing.value = true
            } else {
                _rawState.value = UiState.Loading
            }

            when (val result = repository.getTrainers()) {
                is ApiResult.Success -> _rawState.value = UiState.Success(result.data.data)
                is ApiResult.Error -> _rawState.value = UiState.Error(result.message, result.code)
            }
            _isRefreshing.value = false
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
}