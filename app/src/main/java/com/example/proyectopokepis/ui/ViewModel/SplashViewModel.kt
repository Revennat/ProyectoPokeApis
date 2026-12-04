package com.example.proyectopokepis.ui.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class SplashViewModel(
    // Cuando tengamos AuthRepository con DataStore, reemplazamos este Flow por:
    // authRepository: AuthRepository -> usando authRepository.isLoggedIn
    sessionCheckFlow: Flow<Boolean> = flow {
        delay(1500)
        emit(false)
    }
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = sessionCheckFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    /* Descomentar cuando tengamos PokeTrainerApp y AppContainer:
    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                SplashViewModel(app.container.authRepository.isLoggedIn)
            }
        }
    }
    */
}