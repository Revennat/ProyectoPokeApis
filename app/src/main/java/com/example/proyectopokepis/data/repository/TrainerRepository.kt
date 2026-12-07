package com.example.proyectopokepis.data.repository

import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.remote.PokeApiService
import com.example.proyectopokepis.data.remote.dto.StorePokemonRequest
import com.example.proyectopokepis.data.remote.dto.UpdatePokemonRequest
import com.example.proyectopokepis.data.remote.dto.UpdateTrainerRequest
import com.example.proyectopokepis.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface TrainerChange {
    data object Saved : TrainerChange                    // creado o editado
    data class Released(val id: Int) : TrainerChange     // liberado
}

class TrainerRepository(private val api: PokeApiService) {
    private val _changes = MutableSharedFlow<TrainerChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<TrainerChange> = _changes.asSharedFlow()

    suspend fun getTrainers(page: Int = 1) = safeApiCall { api.getTrainers(page) }

    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }

    suspend fun updateTrainer(id: Int, body: UpdateTrainerRequest) = safeApiCall { api.updateTrainer(id, body).data }

    suspend fun deleteTrainer(id: Int) = safeApiCall { api.deleteTrainer(id) }

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall { api.getMyPokemon(page) }
    suspend fun getPokemon(id: Int) = safeApiCall { api.getPokemon(id).data }

    suspend fun createPokemon(body: StorePokemonRequest) = safeApiCall { api.createPokemon(body).data }
        .also { if (it is ApiResult.Success) _changes.tryEmit(TrainerChange.Saved) }

    suspend fun updatePokemon(id: Int, body: UpdatePokemonRequest) = safeApiCall { api.updatePokemon(id, body).data }
        .also { if (it is ApiResult.Success) _changes.tryEmit(TrainerChange.Saved) }

    suspend fun deletePokemon(id: Int) = safeApiCall { api.deletePokemon(id) }
        .also { if (it is ApiResult.Success) _changes.tryEmit(TrainerChange.Released(id)) }
}