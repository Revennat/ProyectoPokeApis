package com.example.proyectopokepis.ui.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.data.repository.PokemonChange
import com.example.proyectopokepis.data.repository.PokemonRepository
import com.example.proyectopokepis.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonListViewModel(
    private val repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState.asStateFlow()

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType: StateFlow<String?> = _selectedType.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load()
                    is PokemonChange.Released -> removeLocal(change.id)
                }
            }
        }
    }

    fun load(isPullToRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isPullToRefresh) {
                _isRefreshing.value = true
            } else {
                _uiState.value = UiState.Loading
            }

            when (val result = repository.getMyPokemon()) {
                is ApiResult.Success -> _uiState.value = UiState.Success(result.data.data)
                is ApiResult.Error -> _uiState.value = UiState.Error(result.message, result.code)
            }
            _isRefreshing.value = false
        }
    }

    fun selectType(type: String?) {
        _selectedType.value = type
    }

    fun release(pokemon: PokemonDto) {
        viewModelScope.launch {
            when (val result = repository.delete(pokemon.id)) {
                is ApiResult.Success -> _messages.emit("${pokemon.nombre} fue liberado")
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    private fun removeLocal(id: Int) {
        _uiState.update { state ->
            if (state is UiState.Success) {
                UiState.Success(state.data.filterNot { it.id == id })
            } else {
                state
            }
        }
    }
}