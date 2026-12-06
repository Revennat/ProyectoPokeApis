package com.example.proyectopokepis.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Splash : NavKey
@Serializable
data object Login : NavKey
@Serializable
data object Register : NavKey
data object MyPokemon : NavKey
data object CreatePokemon : NavKey
data class PokemonDetail(val id: Int) : NavKey
data class EditPokemon(val id: Int) : NavKey
data object Trainers : NavKey
data class TrainerDetail(val id: Int) : NavKey
data object Profile : NavKey