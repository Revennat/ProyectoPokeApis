package com.example.proyectopokepis.di

import android.content.Context
import com.example.proyectopokepis.data.local.TokenManager
import com.example.proyectopokepis.data.remote.NetworkModule
import com.example.proyectopokepis.data.repository.AuthRepository
import com.example.proyectopokepis.data.repository.PokemonRepository
import com.example.proyectopokepis.data.repository.TrainerRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val trainerRepository = TrainerRepository(api)
    val pokemonRepository = PokemonRepository(api)
}