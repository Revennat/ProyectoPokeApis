package com.example.proyectopokepis.ui.ViewModel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopokepis.data.ApiResult
import com.example.proyectopokepis.data.local.TokenManager
import com.example.proyectopokepis.data.remote.dto.TrainerDto
import com.example.proyectopokepis.data.remote.dto.UpdateTrainerRequest
import com.example.proyectopokepis.data.repository.AuthRepository
import com.example.proyectopokepis.data.repository.TrainerRepository
import com.example.proyectopokepis.ui.Model.PerfilUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            val myId = tokenManager.trainerId.firstOrNull()
            if (myId == null) {
                _uiState.update { it.copy(isLoading = false, sessionClosed = true) }
                return@launch
            }

            when (val result = trainerRepository.getTrainer(myId)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(
                            trainer = t,
                            name = t.name,
                            email = t.email,
                            region = t.region,
                            isLoading = false,
                            loadError = null,
                            fieldErrors = emptyMap(),
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(region = value, fieldErrors = it.fieldErrors - "region") }
    }

    fun saveChanges() {
        val current = _uiState.value
        val original = current.trainer ?: return
        if (current.isSaving || !current.hasChanges) return

        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()
        val errors = mutableMapOf<String, String>()

        if (trimmedName.isBlank()) {
            errors["name"] = "El nombre es obligatorio"
        }
        if (trimmedEmail.isBlank()) {
            errors["email"] = "El email es obligatorio"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errors["email"] = "Ingresa un email válido"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        // Enviar solo los campos que cambiaron (los demás en null para que Gson los omita)
        val request = UpdateTrainerRequest(
            name = trimmedName.takeIf { it != original.name },
            email = trimmedEmail.takeIf { it != original.email },
            region = current.region.takeIf { it != original.region },
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
            when (val result = trainerRepository.updateTrainer(original.id, request)) {
                is ApiResult.Success -> {
                    val updated = result.data
                    _uiState.update {
                        it.copy(
                            trainer = updated,
                            name = updated.name,
                            email = updated.email,
                            region = updated.region,
                            isSaving = false,
                        )
                    }
                    _messages.emit("Perfil actualizado correctamente")
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = result.fieldErrors.mapValues { (_, list) -> list.firstOrNull().orEmpty() },
                        )
                    }
                    if (result.fieldErrors.isEmpty()) {
                        _messages.emit(result.message)
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            authRepository.logout() // Siempre borra el token local (OJOOOOO!!!!!)
            _uiState.update { it.copy(isSaving = false, sessionClosed = true) }
        }
    }

    fun deleteAccount() {
        val myId = _uiState.value.trainer?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = trainerRepository.deleteTrainer(myId)) {
                is ApiResult.Success -> {
                    tokenManager.clear()
                    _messages.emit("Tu cuenta y tus Pokémon fueron eliminados")
                    _uiState.update { it.copy(isSaving = false, sessionClosed = true) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _messages.emit(result.message)
                }
            }
        }
    }

    fun onSessionNavigated() {
        _uiState.update { it.copy(sessionClosed = false) }
    }
}