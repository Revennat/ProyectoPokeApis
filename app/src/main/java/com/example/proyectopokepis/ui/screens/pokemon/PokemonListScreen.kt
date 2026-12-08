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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import kotlin.math.roundToInt

private fun etiquetaTipo(tipo: String): String = when (tipo.trim().lowercase()) {
    "grass", "planta" -> "Planta"
    "poison", "veneno" -> "Veneno"
    "electric", "eléctrico", "electrico" -> "Eléctrico"
    else -> tipo.trim()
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
    val snackbarHostState = remember { SnackbarHostState() }
    var filtro by rememberSaveable { mutableStateOf("Todos") }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi equipo") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Capturar") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when (val s = state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = viewModel::load)
                is UiState.Success -> ListaConFiltros(
                    equipo = s.data,
                    filtro = filtro,
                    onFiltroClick = { filtro = it },
                    onPokemonClick = onPokemonClick,
                    onLiberar = onLiberar,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaConFiltros(
    equipo: List<PokemonDto>,
    filtro: String,
    onFiltroClick: (String) -> Unit,
    onPokemonClick: (Int) -> Unit,
    onLiberar: ((Int) -> Unit)?,
) {
    val tiposCapturados = equipo.flatMap { it.tipos }.map(::etiquetaTipo).distinct()
    val filtros = listOf("Todos") + tiposCapturados
    val filtroActivo = if (filtro in filtros) filtro else "Todos"

    LaunchedEffect(filtro, filtroActivo) {
        if (filtro != filtroActivo) onFiltroClick(filtroActivo)
    }

    val visibles = if (filtroActivo == "Todos") equipo else equipo.filter { pokemon ->
        pokemon.tipos.any { tipo -> etiquetaTipo(tipo) == filtroActivo }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val total = equipo.size
        Text(if (total == 1) "1 Pokémon capturado" else "$total Pokémon capturados")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (tipo in filtros) {
                FilterChip(
                    selected = filtroActivo == tipo,
                    onClick = { onFiltroClick(tipo) },
                    label = { Text(tipo) },
                    leadingIcon = if (filtroActivo == tipo) { { Text("✓") } } else null,
                )
            }
        }

        if (visibles.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyView("Aún no has capturado ningún Pokémon")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visibles, key = { it.id }) { pokemon ->
                    val verDetalle = { onPokemonClick(pokemon.id) }
                    if (onLiberar == null) {
                        PokemonCard(pokemon, onClick = verDetalle)
                    } else {
                        FilaDeslizable(pokemon, verDetalle, onLiberar = { onLiberar(pokemon.id) })
                    }
                }
            }
        }
    }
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
            ) { if (pokemon.sprite_url.isNullOrBlank()) Pokebola(desconocido = tipos.none {
                it.lowercase() in listOf(
                    "normal",
                    "fire",
                    "water",
                    "electric",
                    "grass",
                    "ice",
                    "fighting",
                    "poison",
                    "ground",
                    "flying",
                    "psychic",
                    "bug",
                    "rock",
                    "ghost",
                    "dragon",
                    "dark",
                    "steel",
                    "fairy"
                )
            } ) else PokemonSprite(pokemon.sprite_url, contentDescription = null, size = 100.dp) }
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
                        val typeKey = tipo.lowercase()
                        val (fondo, tinta) = when (typeKey) {
                            "normal" -> Color(0xFFA8A77A) to Color(0xFF1A1A1A)
                            "fire" -> Color(0xFFEE8130) to Color.White
                            "water" -> Color(0xFF6390F0) to Color.White
                            "electric" -> Color(0xFFFFD32F) to Color(0xFF322800)
                            "grass" -> Color(0xFF48802B) to Color.White
                            "ice" -> Color(0xFF96D9D6) to Color(0xFF1A1A1A)
                            "fighting" -> Color(0xFFC22E28) to Color.White
                            "poison", "venom" -> Color(0xFF963F99) to Color.White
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
                            else -> Color(0xFF686868) to Color.White
                        }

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

@Composable
private fun FilaDeslizable(pokemon: PokemonDto, onClick: () -> Unit, onLiberar: () -> Unit) {
    val anchoAccion = 84.dp
    val anchoPx = with(LocalDensity.current) { anchoAccion.toPx() }
    // 0 = cerrada, 1 = botón completamente visible.
    var apertura by rememberSaveable { mutableStateOf(0f) }
    val forma = RoundedCornerShape(16.dp)
    Box(Modifier.fillMaxWidth()) {
        if (apertura > 0f) {
            Box(Modifier.matchParentSize().clip(forma), contentAlignment = Alignment.CenterEnd) {
                Box(
                    Modifier.width(anchoAccion).fillMaxHeight().background(Color(0xFFB3261E))
                        .clickable(enabled = apertura == 1f, role = Role.Button, onClick = onLiberar),
                    contentAlignment = Alignment.Center
                ) { Text("Liberar", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        val gesto = rememberDraggableState { delta ->
            apertura = (apertura - delta / anchoPx).coerceIn(0f, 1f)
        }
        PokemonCard(
            pokemon,
            onClick = { if (apertura > 0f) apertura = 0f else onClick() },
            modifier = Modifier.absoluteOffset { IntOffset((-apertura * anchoPx).roundToInt(), 0) }
                .draggable(state = gesto, orientation = Orientation.Horizontal, onDragStopped = {
                    apertura = if (apertura >= 0.5f) 1f else 0f
                })
                .semantics {
                    customActions = listOf(CustomAccessibilityAction("Liberar a ${pokemon.nombre}") {
                        onLiberar()
                        true
                    })
                }
        )
    }
}
