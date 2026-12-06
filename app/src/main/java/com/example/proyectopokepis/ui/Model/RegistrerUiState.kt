package com.example.proyectopokepis.ui.Model

import android.graphics.Region

data class RegistrerUiState (
    val name: String = "",
    val email: String = "",
    val region: String = "",
    val password: String = "",
    val password_confirmation: String = "",
    val errorMesage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false
)