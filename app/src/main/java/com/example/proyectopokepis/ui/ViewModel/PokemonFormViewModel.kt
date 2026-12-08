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

// Usa esta interfaz con tu instancia autenticada de Retrofit.
// Las rutas son relativas a la baseUrl de la API.

class PokemonFormViewModel(
    pokemonInicial: PokemonDto? = null,
    private val pokemonAuthRepository: PokemonRepository
) : ViewModel() {
    private val idEnEdicion = pokemonInicial?.id
    private val _uiState = MutableStateFlow(PokemonFormUiState())
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    fun onNombreChange(valor: String) = cambiarCampo("nombre") { it.copy(nombre = valor) }
    fun onTipoChange(valor: String) = cambiarCampo("tipo") { it.copy(tipo = valor) }
    fun onNivelChange(valor: String) = cambiarCampo("nivel") { it.copy(nivel = valor) }

    private fun cambiarCampo(
        campo: String,
        cambiar: (PokemonFormUiState) -> PokemonFormUiState,
    ) {
        _uiState.update { estado ->
            if (estado.isLoading || estado.savedPokemonId != null) estado
            else cambiar(estado).copy(fieldErrors = estado.fieldErrors - campo, errorMessage = null)
        }
    }
    fun guardar() {
        val estado = _uiState.value
        if (estado.isLoading || estado.savedPokemonId != null) return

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

        viewModelScope.launch {
            val resultado = if (idEnEdicion == null) {
                val datos = StorePokemonRequest(nombre, tipo, nivel)
                pokemonAuthRepository.create(datos)
            } else {
                val datos = UpdatePokemonRequest(nombre, tipo, nivel)
                pokemonAuthRepository.update(idEnEdicion, datos)
            }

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
            idEnEdicion != null -> "Cambios guardados."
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
            pokemonInicial: PokemonDto? = null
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