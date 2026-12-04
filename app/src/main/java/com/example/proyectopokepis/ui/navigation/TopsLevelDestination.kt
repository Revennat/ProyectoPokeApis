package com.example.proyectopokepis.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import com.example.proyectopokepis.R
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey

enum class TopLevelDestination(val key: NavKey, @StringRes val label: Int, val icon: ImageVector) {
    TEAM(MyPokemon, R.string.app_name, Icons.Outlined.CatchingPokemon),
    TRAINERS(Trainers, R.string.app_name, Icons.Outlined.Groups),
    PROFILE(Profile, R.string.app_name, Icons.Outlined.Person),
}