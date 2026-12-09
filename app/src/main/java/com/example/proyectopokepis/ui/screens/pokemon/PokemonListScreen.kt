package com.example.proyectopokepis.ui.screens.pokemon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectopokepis.data.remote.PokeApiService
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.data.repository.PokemonRepository
import com.example.proyectopokepis.ui.Components.PokemonSprite
import com.example.proyectopokepis.ui.UiState
import com.example.proyectopokepis.ui.ViewModel.PokemonFormViewModel
import com.example.proyectopokepis.ui.ViewModel.PokemonListViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private fun etiquetaTipo(tipo: String): String = when (val clave = tipo.trim().lowercase()) {
    "grass", "planta" -> "Planta"
    "poison", "veneno", "venom" -> "Veneno"
    "electric", "eléctrico", "electrico" -> "Eléctrico"
    else -> clave.replaceFirstChar { it.uppercase() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel,
    onLiberar: ((Int) -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember(viewModel) { SnackbarHostState() }
    val lista = rememberLazyListState()
    val barra = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    var ultimoEquipo by remember(viewModel) { mutableStateOf<List<PokemonDto>?>(null) }

    val actual = when (val s = state) {
        is UiState.Success -> s.data
        else -> null
    }
    val error = state as? UiState.Error
    val cargando = state == UiState.Loading
    val equipo = actual ?: ultimoEquipo
    val tipos = remember(equipo) {
        equipo.orEmpty().flatMap { it.tipos }.map(::etiquetaTipo).filter { it.isNotBlank() }.distinct()
    }
    val filtroActivo = filtro.takeIf { it in tipos } ?: "Todos"
    val visibles = remember(equipo, filtroActivo) {
        if (filtroActivo == "Todos") equipo.orEmpty()
        else equipo.orEmpty().filter { p -> p.tipos.any { etiquetaTipo(it) == filtroActivo } }
    }
    val fabExpandido by remember(lista, barra) {
        derivedStateOf {
            lista.firstVisibleItemIndex == 0 && lista.firstVisibleItemScrollOffset == 0 &&
                    barra.state.collapsedFraction < 0.01f
        }
    }
    LaunchedEffect(viewModel, actual) {
        if (actual != null) {
            ultimoEquipo = actual
            if (filtro != "Todos" && filtro !in tipos) filtro = "Todos"
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }
    val refrescar: () -> Unit = { if (!cargando) viewModel.load() }

    // PokeTrainerNavigation dibuja la barra inferior.
    Scaffold(
        modifier = Modifier.nestedScroll(barra.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mi equipo")
                        equipo?.size?.let { n ->
                            Text(if (n == 1) "1 Pokémon capturado" else "$n Pokémon capturados",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = refrescar, enabled = !cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar equipo")
                    }
                },
                scrollBehavior = barra,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                expanded = fabExpandido,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                icon = { Icon(Icons.Filled.Add, if (fabExpandido) null else "Capturar") },
                text = { Text("Capturar") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = cargando && ultimoEquipo != null,
            onRefresh = refrescar,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
        ) {
            LazyColumn(
                state = lista,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when {
                    error != null -> item(key = "error") {
                        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            ErrorView(error.message, onRetry = refrescar)
                        }
                    }
                    equipo == null -> item(key = "cargando") {
                        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) { LoadingView() }
                    }
                    else -> {
                        item(key = "filtros") {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (tipo in listOf("Todos") + tipos) {
                                    FilterChip(
                                        selected = filtroActivo == tipo,
                                        onClick = { filtro = tipo },
                                        label = { Text(tipo) },
                                    )
                                }
                            }
                        }
                        if (visibles.isEmpty()) {
                            item(key = "vacio") {
                                Box(Modifier.fillMaxWidth().fillParentMaxHeight(0.65f),
                                    contentAlignment = Alignment.Center) {
                                    EmptyView("Aún no has capturado ningún Pokémon")
                                }
                            }
                        }
                        items(visibles, key = { it.id }) { pokemon ->
                            FilaDeslizable(
                                pokemon = pokemon,
                                onClick = { onPokemonClick(pokemon.id) },
                                onLiberar = {
                                    if (onLiberar != null) onLiberar(pokemon.id)
                                    else viewModel.release(pokemon)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun coloresTipo(tipo: String): Pair<Color, Color>? = when (tipo.lowercase()) {
    "normal" -> Color(0xFFA8A77A) to Color(0xFF1A1A1A)
    "fire" -> Color(0xFFEE8130) to Color.White
    "water" -> Color(0xFF6390F0) to Color.White
    "electric", "eléctrico" -> Color(0xFFFFD32F) to Color(0xFF322800)
    "grass", "planta" -> Color(0xFF48802B) to Color.White
    "ice" -> Color(0xFF96D9D6) to Color(0xFF1A1A1A)
    "fighting" -> Color(0xFFC22E28) to Color.White
    "poison", "venom", "veneno" -> Color(0xFF963F99) to Color.White
    "ground" -> Color(0xFFE2BF65) to Color(0xFF1A1A1A)
    "flying" -> Color(0xFFA98FF3) to Color(0xFF1A1A1A)
    "psychic" -> Color(0xFFF95587) to Color.White
    "bug" -> Color(0xFFA6B91A) to Color(0xFF1A1A1A)
    "rock" -> Color(0xFFB6A136) to Color(0xFF1A1A1A)
    "ghost" -> Color(0xFF735797) to Color.White
    "dragon" -> Color(0xFF6F35FC) to Color.White
    "dark" -> Color(0xFF705746) to Color.White
    "steel" -> Color(0xFFB7B7CE) to Color(0xFF1A1A1A)
    "fairy" -> Color(0xFFD685AD) to Color(0xFF1A1A1A)
    else -> null
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PokemonCard(pokemon: PokemonDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tipos = pokemon.tipos.map(::etiquetaTipo)
    val fondoIcono = when (tipos.firstOrNull()) {
        "Planta" -> Color(0xFFE0E9CF)
        "Eléctrico" -> Color(0xFFFFEBC5)
        else -> Color(0xFFEEEEEE)
    }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF1EF), contentColor = Color(0xFF241A19)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(76.dp).background(fondoIcono, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                val url = pokemon.sprite_url
                if (url.isNullOrBlank()) {
                    Pokebola(desconocido = tipos.none { coloresTipo(it) != null })
                } else {
                    PokemonSprite(url, contentDescription = pokemon.nombre, size = 72.dp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pokemon.nombre, Modifier.weight(1f), fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(4.dp))
                    Etiqueta("Nv. ${pokemon.nivel}", Color(0xFFFFE190), Color(0xFF312100))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (tipo in tipos) {
                        val (fondo, tinta) = coloresTipo(tipo) ?: (Color(0xFF686868) to Color.White)

                        Etiqueta(
                            texto = tipo,
                            fondo = fondo,
                            tinta = tinta
                        )
                    }
                }
                // En esta práctica, nivel 12 llena el 12 % de la barra.
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFDAD5))) {
                    Spacer(Modifier.fillMaxWidth(pokemon.nivel.coerceIn(0, 100) / 100f)
                        .fillMaxHeight().background(Color(0xFFC62828)))
                }
            }
        }
    }
}

@Composable
fun EmptyView(mensaje: String) {
    Text(text = mensaje)
}

@Composable
fun ErrorView(mensaje: String, onRetry: () -> Unit ) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error
        )

        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
fun LoadingView() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressIndicator()
        Text("Cargando…")
    }
}

@Composable
private fun Etiqueta(texto: String, fondo: Color, tinta: Color) {
    Text(
        text = texto, color = tinta, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.background(fondo, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
private fun Pokebola(desconocido: Boolean) {
    Canvas(Modifier.size(42.dp)) {
        val radio = size.minDimension * 0.45f
        val grosor = radio * 0.13f
        val borde = if (desconocido) Color.Gray else Color(0xFF231D1C)
        drawCircle(Color.White, radio)
        if (!desconocido) {
            drawArc(Color(0xFFC62828), 180f, 180f, true,
                Offset(center.x - radio, center.y - radio), Size(radio * 2, radio * 2))
        }
        drawCircle(borde, radio, style = Stroke(grosor))
        drawLine(borde, Offset(center.x - radio, center.y), Offset(center.x + radio, center.y), grosor)
        drawCircle(borde, radio * 0.35f)
        drawCircle(Color.White, radio * 0.21f)
        drawCircle(borde, radio * 0.10f)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaDeslizable(pokemon: PokemonDto, onClick: () -> Unit, onLiberar: () -> Unit) {
    val deslizar = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    var confirmar by rememberSaveable(pokemon.id) { mutableStateOf(false) }

    LaunchedEffect(deslizar.currentValue) {
        if (deslizar.currentValue == SwipeToDismissBoxValue.EndToStart) confirmar = true
    }
    fun cerrarDialogo() {
        confirmar = false
        scope.launch { deslizar.reset() }
    }

    SwipeToDismissBox(
        state = deslizar,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            if (deslizar.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                Box(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.error, RoundedCornerShape(16.dp))
                        .padding(end = 20.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onError)
                }
            }
        },
    ) {
        PokemonCard(pokemon, onClick, Modifier.semantics {
            customActions = listOf(CustomAccessibilityAction("Liberar a ${pokemon.nombre}") {
                confirmar = true
                true
            })
        })
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = ::cerrarDialogo,
            title = { Text("¿Liberar a ${pokemon.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    cerrarDialogo()
                    onLiberar()
                }) { Text("Liberar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = ::cerrarDialogo) { Text("Cancelar") }
            },
        )
    }
}
