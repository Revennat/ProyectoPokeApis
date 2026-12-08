package com.example.proyectopokepis.ui.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.local.TokenManager
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.data.repository.PokemonRepository
import com.example.proyectopokepis.di.PokeTrainerApp
import com.example.proyectopokepis.ui.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class PokemonDetailViewModel(
    private val id: Int,
    private val repository: PokemonRepository,
    tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState.asStateFlow()

    val isOwner: StateFlow<Boolean> = combine(tokenManager.trainerId, uiState) { trainerId, state ->
        state is UiState.Success && trainerId != null && trainerId.toLong() == state.data.user_id.toLong()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val mensajes = Channel<String>(capacity = Channel.BUFFERED)
    val messages = mensajes.receiveAsFlow()

    private val _liberado = MutableStateFlow(false)
    val liberado: StateFlow<Boolean> = _liberado.asStateFlow()

    // La lectura y la liberación operan sobre el mismo ID. Solo una puede estar en curso.
    private var operacion: Job? = null

    init {
        load()
    }

    fun load() {
        if (operacion?.isActive == true || _liberado.value) return
        _uiState.value = UiState.Loading
        operacion = viewModelScope.launch {
            // Usa el nombre de tu GET por ID. Se espera ApiResult<PokemonDto>.
            _uiState.value = when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> estadoDeError(result)
            }
        }
    }

    fun liberar() {
        if (_uiState.value !is UiState.Success || operacion?.isActive == true || _liberado.value) return
        operacion = viewModelScope.launch {
            // Usa el nombre de tu DELETE por ID. Su cuerpo de éxito puede ser Unit.
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _liberado.value = true
                is ApiResult.Error -> when (result.code) {
                    404 -> _uiState.value = estadoDeError(result)
                    403 -> mensajes.send(result.message.ifBlank { "No tienes permiso para liberar este Pokémon." })
                    else -> mensajes.send(result.message.ifBlank { "No se pudo liberar el Pokémon." })
                }
            }
        }
    }
    private fun estadoDeError(error: ApiResult.Error): UiState.Error =
        UiState.Error(
            message = if (error.code == 404) "Este Pokémon ya no existe" else error.message,
            code = error.code,
        )

    companion object {
        fun factory(id: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonDetailViewModel(
                    id = id,
                    repository = app.container.pokemonRepository,
                    tokenManager = app.container.tokenManager,
                )
            }
        }
    }

}

// Conserva el día escrito por la API. Acepta una fecha sola, ISO 8601 o el formato SQL de Laravel.
fun formatearFechaCaptura(createdAt: String?): String {
    val dia = createdAt?.trim()?.substringBefore('T')?.substringBefore(' ') ?: return "—"
    if (!dia.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) return "—"

    val utc = TimeZone.getTimeZone("UTC")
    val entrada = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        isLenient = false
        timeZone = utc
    }
    val fecha = try {
        entrada.parse(dia) ?: return "—"
    } catch (_: ParseException) {
        return "—"
    }
    return SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply { timeZone = utc }.format(fecha)
}
