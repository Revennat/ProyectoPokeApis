package com.example.proyectopokepis.ui.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.remote.dto.RegisterRequest
import com.example.proyectopokepis.data.repository.AuthRepository
import com.example.proyectopokepis.ui.Model.RegistrerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class RegisterViewModel (
    private val authRepository: AuthRepository
) : ViewModel(){

    private val _uiState = MutableStateFlow(RegistrerUiState())
    val uiState = _uiState.asStateFlow()

    fun onNameChange(name: String){
        _uiState.update { actual ->
            actual.copy(
                name = name,
                fieldErrors = actual.fieldErrors - "name"
            )
        }
    }

    fun onEmailChange(email: String){
        _uiState.update { actual ->
            actual.copy(
                email = email,
                fieldErrors = actual.fieldErrors - "email"
            )
        }
    }

    fun onRegionChange(region: String){
        _uiState.update { actual ->
            actual.copy(
                region = region,
                fieldErrors = actual.fieldErrors - "region"
            )
        }
    }

    fun onPasswordChange(password: String){
        _uiState.update { actual ->
            actual.copy(
                password = password,
                fieldErrors = actual.fieldErrors - "password"
            )
        }
    }

    fun onPasswordConfirmationChange(password: String){
        _uiState.update { actual ->
            actual.copy(
                password_confirmation = password,
                fieldErrors = actual.fieldErrors - "password_confirmation"
            )
        }
    }

    fun register(){
        val form = _uiState.value

        if (form.isLoading || form.isRegistered) return

        if (form.password != form.password_confirmation) {
            _uiState.update {
                it.copy(
                    fieldErrors =
                        it.fieldErrors + (
                            "password_confirmation" to "Las contraseñas no coinciden"
                                )
                )
            }
            return
        }



        _uiState.update {
            it.copy(isLoading = true, errorMesage = null, fieldErrors = emptyMap())
        }

        viewModelScope.launch {
            try {
                val respuesta = authRepository.register(
                    name = form.name.trim(),
                    email = form.email.trim(),
                    region = form.region,
                    password =  form.password,
                    password_confirmation = form.password_confirmation
                )

                when(respuesta){
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isRegistered = true,
                                password = "",
                                password_confirmation = ""
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(errorMesage = "No se pudo completar el registro")
                        }
                    }
                }
            } catch (e: IOException){
                _uiState.update {
                    it.copy(errorMesage = "No se pudo conectar a la API")
                }
            }
            finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }

    }
}