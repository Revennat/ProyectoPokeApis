package com.example.proyectopokepis.data.repository

import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.local.TokenManager
import com.example.proyectopokepis.data.remote.PokeApiService
import com.example.proyectopokepis.data.remote.dto.LoginRequest
import com.example.proyectopokepis.data.remote.dto.RegisterRequest
import com.example.proyectopokepis.data.remote.dto.StorePokemonRequest
import com.example.proyectopokepis.data.remote.dto.TrainerDto
import com.example.proyectopokepis.data.remote.dto.UpdatePokemonRequest
import com.example.proyectopokepis.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) tokenManager.save(result.data.access_token, result.data.trainer.id)
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun register(name: String, email: String, password: String, password_confirmation: String, region: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.register(RegisterRequest(name, email, password, password_confirmation, region)) }
        if (result is ApiResult.Success) tokenManager.save(result.data.access_token, result.data.trainer.id)
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        safeApiCall { api.logout() }   // aunque falle, se borra la sesión local
        tokenManager.clear()
    }
}
