package com.example.proyectopokepis.data.remote.dto

data class TrainerDto (
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    val pokemon_count: Int? = null,
    val pokemon: List<PokemonDto>? = null,
)

data class PokemonDto(
    val id: Int,
    val user_id: Int,
    val nombre: String,
    val tipo: String,                       // "grass,poison"
    val nivel: Int,
    val sprite_url: String?,
    val trainer: TrainerDto? = null,        // solo en GET pokemons/{id}
) {
    val tipos: List<String> get() = tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class AuthResponse(
    val trainer: TrainerDto,
    val access_token: String,
    val token_type: String,
)

data class DataResponse<T>(val data: T)
data class PageResponse<T>(val data: List<T>, val meta: PageMeta)
data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val total: Int,
)
data class MessageResponse(val message: String)
data class ApiErrorResponse(val message: String, val errors: Map<String, List<String>>? = null)

data class LoginRequest(
    val email: String,
    val password: String,
    val device_name: String = "android",
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String,
    val region: String = "Kanto",
    val device_name: String = "android",
)

// En PATCH, Gson omite los campos null: solo se envía lo que cambió.
data class UpdateTrainerRequest(val name: String? = null, val email: String? = null, val region: String? = null)
data class StorePokemonRequest(val nombre: String, val tipo: String, val nivel: Int = 1)
data class UpdatePokemonRequest(val nombre: String? = null, val tipo: String? = null, val nivel: Int? = null)