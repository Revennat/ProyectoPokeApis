package com.example.proyectopokepis.ui.ViewModel

import android.net.http.HttpException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.data.remote.dto.StorePokemonRequest
import com.example.proyectopokepis.data.remote.dto.UpdatePokemonRequest
import com.example.proyectopokepis.data.repository.AuthRepository
import com.example.proyectopokepis.data.repository.PokemonRepository
import com.example.proyectopokepis.data.safeApiCall
import com.example.proyectopokepis.ui.Model.PokemonFormUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.Response

data class PokemonFormBody(val nombre: String, val tipo: String, val nivel: Int)

class PokemonFormViewModel(
    pokemonInicial: Int? = null,
    private val pokemonAuthRepository: PokemonRepository
) : ViewModel() {
    val pokemonIdInicial: Int? = pokemonInicial
    private var operacion: Job? = null
    private val _uiState = MutableStateFlow(PokemonFormUiState(pokemonId = pokemonInicial))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        cargarPokemon()
    }

    // Si la navegación reutiliza el ViewModel, cada ID recibe su propio formulario.
    fun abrirFormulario(pokemonId: Int?) {
        if (pokemonId == _uiState.value.pokemonId) return
        operacion?.cancel()
        _uiState.value = PokemonFormUiState(pokemonId = pokemonId)
        cargarPokemon()
    }

    fun cargarPokemon() {
        val estado = _uiState.value
        val id = estado.pokemonId ?: return
        if (estado.isLoading || estado.pokemonCargado != null) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        operacion = viewModelScope.launch {
            val resultado = pokemonAuthRepository.getPokemon(id)
            ensureActive()
            when (resultado) {
                is ApiResult.Success -> {
                    val pokemon = resultado.data
                    _uiState.update {
                        it.copy(
                            pokemonCargado = pokemon,
                            nombre = pokemon.nombre,
                            tipo = pokemon.tipo,
                            nivel = pokemon.nivel.toString(),
                            isLoading = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (resultado.code == 404) "Este Pokémon ya no existe"
                        else resultado.message.ifBlank { "No se pudo cargar el Pokémon." },
                    )
                }
            }
        }
    }

    fun onNombreChange(valor: String) = cambiarCampo("nombre") { it.copy(nombre = valor) }
    fun onTipoChange(valor: String) = cambiarCampo("tipo") { it.copy(tipo = valor) }
    fun onNivelChange(valor: String) = cambiarCampo("nivel") { it.copy(nivel = valor) }

    private fun cambiarCampo(
        campo: String,
        cambiar: (PokemonFormUiState) -> PokemonFormUiState,
    ) {
        _uiState.update { estado ->
            if (estado.isLoading || estado.savedPokemonId != null ||
                (estado.pokemonId != null && estado.pokemonCargado == null)) estado
            else cambiar(estado).copy(fieldErrors = estado.fieldErrors - campo, errorMessage = null)
        }
    }
    fun guardar() {
        val estado = _uiState.value
        val idEnEdicion = estado.pokemonId
        if (estado.isLoading || estado.savedPokemonId != null) return
        if (idEnEdicion != null && estado.pokemonCargado == null) return

        val nombre = estado.nombre.trim()
        val tipo = estado.tipo.trim()
        val nivel = estado.nivel.trim().toIntOrNull()
        val errores = mutableMapOf<String, String>()
        if (nombre.isEmpty()) errores["nombre"] = "Escribe el nombre del Pokémon."
        if (tipo.isEmpty()) errores["tipo"] = "Escribe el tipo del Pokémon."
        if (nivel == null || nivel !in 1..100) errores["nivel"] = "Escribe un nivel entero del 1 al 100."

        if (errores.isNotEmpty() || nivel == null) {
            _uiState.update { it.copy(fieldErrors = errores, errorMessage = null) }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, fieldErrors = emptyMap(), errorMessage = null)
        }

        operacion = viewModelScope.launch {
            val resultado = if (idEnEdicion == null) {
                val datos = StorePokemonRequest(nombre, tipo, nivel)
                pokemonAuthRepository.create(datos)
            } else {
                val datos = UpdatePokemonRequest(nombre, tipo, nivel)
                pokemonAuthRepository.update(idEnEdicion, datos)
            }

            ensureActive()
            when (resultado) {
                is ApiResult.Success -> procesarGuardado(resultado.data, tipo)
                is ApiResult.Error -> mostrarError(resultado)
            }
        }
    }

    private fun mostrarError(error: ApiResult.Error) {
        val errores = if (error.code == 422) {
            error.fieldErrors
                .filterKeys { it in setOf("nombre", "tipo", "nivel") }
                .mapValues { (_, mensajes) -> mensajes.joinToString("\n") }
                .filterValues { it.isNotBlank() }
        } else emptyMap()

        _uiState.update {
            it.copy(
                isLoading = false,
                fieldErrors = errores,
                errorMessage = if (errores.isEmpty()) error.message else null,
            )
        }
    }

    private fun procesarGuardado(pokemon: PokemonDto, tipoEnviado: String) {
        val mensaje = when {
            _uiState.value.pokemonId != null -> "Cambios guardados."
            pokemon.tipo != tipoEnviado ->
                "¡Capturaste a ${pokemon.nombre}!\nTipo actualizado desde PokéAPI"
            else -> "¡Capturaste a ${pokemon.nombre}!"
        }

        _uiState.update {
            it.copy(
                nombre = pokemon.nombre,
                tipo = pokemon.tipo,
                nivel = pokemon.nivel.toString(),
                isLoading = false,
                savedPokemonId = pokemon.id,
                snackbarMessage = mensaje,
            )
        }
    }
    fun consumirSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        fun factory(
            repository: PokemonRepository,
            pokemonInicial: Int? = null
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PokemonFormViewModel(
                    pokemonAuthRepository = repository,
                    pokemonInicial = pokemonInicial
                )
            }
        }
    }
}
