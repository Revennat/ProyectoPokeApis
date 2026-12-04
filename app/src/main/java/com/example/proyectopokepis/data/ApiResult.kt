package com.example.proyectopokepis.data

import com.example.proyectopokepis.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val code: Int?,                                  // null = sin conexión
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>
}

private val gson = Gson()

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string()
        val parsed = body?.let {
            runCatching { gson.fromJson(it, ApiErrorResponse::class.java) }.getOrNull()
        }
        val message = when (e.code()) {
            401 -> parsed?.message ?: "Sesión expirada, inicia sesión de nuevo"
            403 -> "No tienes permiso para esta acción"
            404 -> "Recurso no encontrado"
            422 -> parsed?.message ?: "Revisa los datos del formulario"
            429 -> "Demasiados intentos, espera un minuto"
            else -> "Error del servidor (${e.code()})"
        }
        ApiResult.Error(
            code = e.code(),
            message = message,
            fieldErrors = parsed?.errors.orEmpty()
        )
    } catch (e: IOException) {
        ApiResult.Error(
            code = null,
            message = "Sin conexión con el servidor. Revisa tu red o la URL."
        )
    }