package com.example.proyectopokepis.data.remote


import com.example.proyectopokepis.BuildConfig
import retrofit2.Retrofit
import com.google.gson.internal.GsonBuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrl


object NetworkModule {
    // ▼ La URL viene de build.gradle.kts. NO escribir la dirección aquí.
    private val BASE_URL: String = BuildConfig.BASE_URL
}