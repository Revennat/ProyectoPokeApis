package com.example.proyectopokepis.ui.screens.Entrenadores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.ui.Components.PokeballPlaceholder
import com.example.proyectopokepis.ui.Components.PokemonCard
import com.example.proyectopokepis.ui.Components.pokemonTypeStyle
import com.example.proyectopokepis.ui.UiState
import com.example.proyectopokepis.ui.ViewModel.PokemonListViewModel

@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    PokemonListContent(
        state = state,
        selectedType = selectedType,
        isRefreshing = isRefreshing,
        snackbarHostState = snackbarHostState,
        onSelectType = viewModel::selectType,
        onRefresh = { viewModel.load(isPullToRefresh = true) },
        onRetry = { viewModel.load() },
        onPokemonClick = onPokemonClick,
        onAddClick = onAddClick,
        onReleasePokemon = viewModel::release,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PokemonListContent(
    state: UiState<List<PokemonDto>>,
    selectedType: String?,
    isRefreshing: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectType: (String?) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onReleasePokemon: (PokemonDto) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()
    val isFabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    var pokemonToRelease by remember { mutableStateOf<PokemonDto?>(null) }

    val totalCount = (state as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mi equipo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        if (state is UiState.Success) {
                            Text(
                                text = "$totalCount Pokémon capturados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar equipo")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                expanded = isFabExpanded,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Capturar") },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state) {
                UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        FilledTonalButton(onClick = onRetry) {
                            Text("Reintentar")
                        }
                    }
                }

                is UiState.Success -> {
                    val allPokemon = state.data
                    if (allPokemon.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Surface(
                                modifier = Modifier.size(96.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                PokeballPlaceholder(modifier = Modifier.padding(20.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Aún no has capturado ningún Pokémon",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onAddClick) {
                                Text("Capturar mi primer Pokémon")
                            }
                        }
                    } else {
                        val availableTypes = remember(allPokemon) {
                            allPokemon.flatMap { it.tipos }.map { it.lowercase() }.distinct()
                        }
                        val filteredPokemon = remember(allPokemon, selectedType) {
                            if (selectedType == null) allPokemon
                            else allPokemon.filter { p -> p.tipos.any { it.equals(selectedType, ignoreCase = true) } }
                        }

                        Column(Modifier.fillMaxSize()) {
                            // Fila de FilterChips por tipo
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedType == null,
                                        onClick = { onSelectType(null) },
                                        label = { Text("Todos") },
                                        leadingIcon = if (selectedType == null) {
                                            { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                        } else null,
                                    )
                                }
                                items(availableTypes) { type ->
                                    val isSelected = selectedType.equals(type, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSelectType(if (isSelected) null else type) },
                                        label = { Text(pokemonTypeStyle(type).label) },
                                        leadingIcon = if (isSelected) {
                                            { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                        } else null,
                                    )
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(filteredPokemon, key = { it.id }) { pokemon ->
                                    SwipeablePokemonItem(
                                        pokemon = pokemon,
                                        onClick = { onPokemonClick(pokemon.id) },
                                        onRequestRelease = { pokemonToRelease = pokemon },
                                    )
                                }
                                item {
                                    Text(
                                        text = "Desliza a la izquierda para liberar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pokemonToRelease?.let { target ->
        AlertDialog(
            onDismissRequest = { pokemonToRelease = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("¿Liberar a ${target.nombre}?") },
            text = { Text("Esta acción eliminará al Pokémon de tu equipo de forma permanente.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReleasePokemon(target)
                        pokemonToRelease = null
                    }
                ) {
                    Text("Liberar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pokemonToRelease = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeablePokemonItem(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    onRequestRelease: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onRequestRelease()
            }
            false // Siempre regresa hasta que el usuario confirme en el diálogo
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.error,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Liberar", tint = MaterialTheme.colorScheme.onError)
                    Spacer(Modifier.width(8.dp))
                    Text("Liberar", color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
                }
            }
        },
    ) {
        PokemonCard(pokemon = pokemon, onClick = onClick)
    }
}

// A que mola eh?
@Preview(showBackground = true)
@Composable
private fun PokemonListPreview() {
    MaterialTheme {
        PokemonListContent(
            state = UiState.Success(
                listOf(
                    PokemonDto(1, 1, "Bulbasaur", "grass,poison", 5, null),
                    PokemonDto(2, 1, "Pikachu", "electric", 12, null),
                    PokemonDto(3, 1, "Dragon", "dragon", 1, null),
                )
            ),
            selectedType = null,
            isRefreshing = false,
            snackbarHostState = remember { SnackbarHostState() },
            onSelectType = {},
            onRefresh = {},
            onRetry = {},
            onPokemonClick = {},
            onAddClick = {},
            onReleasePokemon = {},
        )
    }
}