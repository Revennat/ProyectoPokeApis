package com.example.proyectopokepis.data.repository

import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.remote.PokeApiService
import com.example.proyectopokepis.data.remote.dto.StorePokemonRequest
import com.example.proyectopokepis.data.remote.dto.UpdatePokemonRequest
import com.example.proyectopokepis.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow


/** Cambios que deben ver las pantallas que siguen vivas en el back stack. */
sealed interface PokemonChange {
    data object Saved : PokemonChange                    // creado o editado
    data class Released(val id: Int) : PokemonChange     // liberado
}

class PokemonRepository(private val api: PokeApiService) {
    private val _changes = MutableSharedFlow<PokemonChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<PokemonChange> = _changes.asSharedFlow()

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall { api.getMyPokemon(page) }
    suspend fun getPokemon(id: Int) = safeApiCall { api.getPokemon(id).data }

    suspend fun create(body: StorePokemonRequest) = safeApiCall { api.createPokemon(body).data }
        .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Saved) }

    suspend fun update(id: Int, body: UpdatePokemonRequest) = safeApiCall { api.updatePokemon(id, body).data }
        .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Saved) }

    suspend fun delete(id: Int) = safeApiCall { api.deletePokemon(id) }
        .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Released(id)) }
}