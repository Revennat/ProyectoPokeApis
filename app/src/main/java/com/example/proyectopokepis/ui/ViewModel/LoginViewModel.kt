package com.example.proyectopokepis.ui.ViewModel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopokepis.ui.Model.LoginUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    // Cuando tengamos AuthRepository, reemplazar este lambda o poner AuthRepository directo:
    // private val authRepository: AuthRepository
    private val onAuthenticate: suspend (email: String, password: String) -> Result<Unit> = { _, _ ->
        delay(800) // Simulacion temporal de mientras jejeje
        Result.success(Unit)
    }
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "email"
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "password"
            )
        }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return

        // Validación local antes de llamar a la API
        val errors = mutableMapOf<String, String>()
        val trimmedEmail = current.email.trim()

        if (trimmedEmail.isBlank()) {
            errors["email"] = "El correo electrónico es obligatorio"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errors["email"] = "Ingresa un correo electrónico válido"
        }

        if (current.password.isBlank()) {
            errors["password"] = "La contraseña es obligatoria"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        // Peticion de inicio de sesión
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }

            /* --- CUANDO CONECTEMOS RETROFIT / AuthRepository, USA ESTO: ---
            when (val result = authRepository.login(trimmedEmail, current.password)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isLoggedIn = true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        // En 401 mostramos el mensaje general; en 422 los errores por campo
                        errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                        fieldErrors = result.fieldErrors.mapValues { (_, list) -> list.firstOrNull().orEmpty() }
                    )
                }
            }
            ---------------------------------------------------------------- */

            onAuthenticate(trimmedEmail, current.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Las credenciales proporcionadas son incorrectas."
                        )
                    }
                }
        }
    }

    fun onNavigated() {
        _uiState.update { it.copy(isLoggedIn = false) }
    }

    /* Descomentamos cuando tengamos PokeTrainerApp y AppContainer:
    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
    */
}