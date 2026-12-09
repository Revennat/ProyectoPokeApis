package com.example.proyectopokepis.ui.Model

import com.example.proyectopokepis.data.remote.dto.PokemonDto

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: String = "1",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
    val snackbarMessage: String? = null,
    val pokemonId: Int? = null,
    val pokemonCargado: PokemonDto? = null,
)