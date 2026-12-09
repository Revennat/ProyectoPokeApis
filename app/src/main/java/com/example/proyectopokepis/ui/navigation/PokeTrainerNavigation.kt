package com.example.proyectopokepis.ui.navigation

import android.provider.ContactsContract
import android.window.SplashScreen
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation.Navigator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.di.AppContainer
import com.example.proyectopokepis.ui.ViewModel.DetalleTrainerViewModel
import com.example.proyectopokepis.ui.ViewModel.LoginViewModel
import com.example.proyectopokepis.ui.ViewModel.PokemonFormViewModel
import com.example.proyectopokepis.ui.ViewModel.PokemonListViewModel
import com.example.proyectopokepis.ui.ViewModel.ProfileViewModel
import com.example.proyectopokepis.ui.ViewModel.RegisterViewModel
import com.example.proyectopokepis.ui.ViewModel.TrainersListViewModel
import com.example.proyectopokepis.ui.screens.Entrenadores.ProfileScreen
import com.example.proyectopokepis.ui.screens.Entrenadores.TrainerDetailScreen
import com.example.proyectopokepis.ui.screens.Entrenadores.TrainerListScreen
import com.example.proyectopokepis.ui.screens.pokemon.PokemonFormScreen
import com.example.proyectopokepis.ui.screens.pokemon.PokemonListScreen
//import com.example.proyectopokepis.ui.screens.pokemon.PokemonListScreen
import com.example.proyectopokepis.ui.screens.trainers.LoginScreen
import com.example.proyectopokepis.ui.screens.trainers.RegistroScreen
import com.example.proyectopokepis.ui.screens.trainers.SplashScreen
import com.example.proyectopokepis.ui.screens.pokemon.PokemonDetailScreen

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)          // sobrevive a rotación y muerte del proceso
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

// 401 global: si el token desaparece estando dentro de la app, volver a Login.
    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) navigator.replaceAll(Login)
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) PokeTrainerNavigationBar(selected = currentTab, onSelect = navigator::switchTab)
        },
        contentWindowInsets = WindowInsets(0),            // cada pantalla aplica sus propios insets
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),   // rememberSaveable por pantalla
                rememberViewModelStoreNavEntryDecorator(),        // ViewModel ligado a cada NavEntry
            ),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen(onResult = { logged -> navigator.replaceAll(if (logged) MyPokemon else Login) })
                }
                entry<Login> {
                    val loginVM: LoginViewModel = viewModel() {
                        LoginViewModel(container.authRepository)
                    }
                    LoginScreen(
                        onLoggedIn = { navigator.replaceAll(MyPokemon) },
                        onRegisterClick = { navigator.navigate(Register) },
                        viewModel = loginVM
                    )
                }
                entry<Register> {
                    val regiterVM: RegisterViewModel = viewModel() {
                        RegisterViewModel(container.authRepository)
                    }
                    RegistroScreen(
                        onBack = { navigator.goBack() },
                        onRegistered = { navigator.replaceAll(MyPokemon) },
                        viewModel = regiterVM
                        )
                }
                entry<MyPokemon> {
                    val pokeList: PokemonListViewModel = viewModel() {
                        PokemonListViewModel(container.pokemonRepository)
                    }
                    PokemonListScreen(
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onAddClick = { navigator.navigate(CreatePokemon) },
                        viewModel= pokeList
                    )
                }

                entry<CreatePokemon> {
                    val PokeForm: PokemonFormViewModel = viewModel() {
                        PokemonFormViewModel(null,container.pokemonRepository)
                    }
                    PokemonFormScreen(
                        pokemonId = null,
                        onBack = { navigator.goBack() },
                        onSaved = { id -> navigator.replaceTop(PokemonDetail(id)) },
                        viewModel = PokeForm,
                    )
                }
                entry<PokemonDetail> { key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditPokemon(key.id)) },
                        onTrainerClick = { trainerId -> navigator.navigate(TrainerDetail(trainerId)) },
                    )
                }
                entry<EditPokemon> { key ->
                    val pokeForm: PokemonFormViewModel = viewModel(
                        factory = PokemonFormViewModel.factory(
                            repository = container.pokemonRepository,
                            pokemonInicial = key.id
                        )
                    )
                    PokemonFormScreen(pokemonId = key.id, onBack = { navigator.goBack() }, onSaved = { navigator.goBack() }, viewModel = pokeForm)
                }
                entry<Trainers> {
                    val trainersVM: TrainersListViewModel = viewModel {
                        TrainersListViewModel(
                            repository = container.trainerRepository,
                            tokenManager = container.tokenManager,
                        )
                    }
                    TrainerListScreen(
                        onTrainerClick = { id -> navigator.navigate(TrainerDetail(id)) },
                        viewModel = trainersVM,
                    )
                }

                entry<TrainerDetail> { key ->
                    val detailVM: DetalleTrainerViewModel = viewModel(key = "trainer_${key.id}") {
                        DetalleTrainerViewModel(
                            trainerId = key.id,
                            repository = container.trainerRepository,
                            tokenManager = container.tokenManager,
                        )
                    }
                    TrainerDetailScreen(
                        id = key.id,
                    onBack = { navigator.goBack() },
                        onPokemonClick = { pokemonId -> navigator.navigate(PokemonDetail(pokemonId)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE) },
                        viewModel = detailVM,
                    )
                }


                entry<Profile> {
                    val profileVM: ProfileViewModel = viewModel {
                        ProfileViewModel(
                            trainerRepository = container.trainerRepository,
                            authRepository = container.authRepository,
                            tokenManager = container.tokenManager,
                        )
                    }
                    ProfileScreen(
                        onSessionClosed = { navigator.replaceAll(Login) },
                        viewModel = profileVM,
                    )
                }


            },
        )
    }
}