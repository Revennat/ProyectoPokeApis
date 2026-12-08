package com.example.proyectopokepis.ui.Model

data class PokemonFormUiState (
    val nombre: String = "",
    val tipo: String = "",
    val nivel: String ="",
    val isLoading: Boolean = false,
    val errorMessage: String? = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
    val snackbarMessage: String? = null,
    )