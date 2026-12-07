package com.example.proyectopokepis.ui.Model

import com.example.proyectopokepis.data.remote.dto.TrainerDto

data class PerfilUiState(
    val trainer: TrainerDto? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val sessionClosed: Boolean = false,
) {
    val hasChanges: Boolean
        get() = trainer != null && (
                name.trim() != trainer.name ||
                        email.trim() != trainer.email ||
                        region != trainer.region
                )
}