package com.example.proyectopokepis.ui.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(private val backStack: NavBackStack<NavKey>) {

    val current: NavKey? get() = backStack.lastOrNull()

    fun navigate(key: NavKey) { backStack.add(key) }

    /** Regresa una pantalla. Devuelve false si ya estamos en la raíz (la Activity debe cerrarse). */
    fun goBack(): Boolean =
        if (backStack.size > 1) { backStack.removeLastOrNull(); true } else false

    /** Sustituye la pantalla actual (Capturar → Detalle del Pokémon creado). */
    fun replaceTop(key: NavKey) {
        backStack.removeLastOrNull()
        backStack.add(key)
    }

    /** Borra todo el historial (equivale al antiguo popUpTo(0) { inclusive = true }). */
    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    /** Cambia de pestaña. La raíz siempre es Mi equipo: "atrás" desde otra pestaña regresa ahí. */
    fun switchTab(tab: TopLevelDestination) {
        backStack.clear()
        backStack.add(MyPokemon)
        if (tab.key != MyPokemon) backStack.add(tab.key)
    }
}