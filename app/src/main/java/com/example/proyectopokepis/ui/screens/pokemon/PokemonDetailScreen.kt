package com.example.proyectopokepis.ui.screens.pokemon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.example.proyectopokepis.ui.UiState
import com.example.proyectopokepis.ui.ViewModel.PokemonDetailViewModel
import com.example.proyectopokepis.ui.ViewModel.formatearFechaCaptura
import kotlinx.coroutines.flow.collect

private val fondo = Color(0xFFFFF8F7)
private val tinta = Color(0xFF231918)
private val secundaria = Color(0xFF534341)
private val borde = Color(0xFFDDC1BD)
private val rojo = Color(0xFFC62828)
@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onTrainerClick: (Int) -> Unit,
    vm: PokemonDetailViewModel = viewModel(
        key = "pokemon-detail-$id",
        factory = PokemonDetailViewModel.factory(id),
    ),
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val esPropietario by vm.isOwner.collectAsStateWithLifecycle()
    val liberado by vm.liberado.collectAsStateWithLifecycle()
    val snackbar = remember(vm) { SnackbarHostState() }
    val volver by rememberUpdatedState(onBack)

    LaunchedEffect(vm, snackbar) {
        vm.messages.collect { mensaje -> snackbar.showSnackbar(mensaje) }
    }
    LaunchedEffect(vm, liberado) {
        if (liberado) volver()
    }

    Scaffold(
        containerColor = fondo,
        contentColor = tinta,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbar, modifier = Modifier.navigationBarsPadding())
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            when (val s = estado) {
                UiState.Loading -> EstadoDetalle(onBack = onBack)
                is UiState.Error -> EstadoDetalle(
                    onBack = onBack,
                    mensaje = s.message,
                    accion = if (s.code == 404) "Volver" else "Reintentar",
                    onAccion = if (s.code == 404) onBack else vm::load,
                )
                is UiState.Success -> {
                    val pokemon = s.data
                    FichaDetalle(
                        nombre = pokemon.nombre,
                        tipo = pokemon.tipo,
                        spriteUrl = pokemon.sprite_url,
                        nivel = pokemon.nivel,
                        entrenador = pokemon.trainer?.name?.takeIf { it.isNotBlank() }
                            ?: "Entrenador #${pokemon.user_id}",
                        region = pokemon.trainer?.region?.takeIf { it.isNotBlank() } ?: "—",
                        fecha = "Fecha no disponible",
                        onBack = onBack,
                        onEntrenador = { onTrainerClick(pokemon.trainer?.id ?: pokemon.user_id) },
                        acciones = {
                            if (esPropietario && !liberado) {
                                AccionesPropietario(
                                    id = pokemon.id,
                                    nombre = pokemon.nombre,
                                    onEdit = { onEdit(pokemon.id) },
                                    onLiberar = vm::liberar,
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraDetalle(onBack: () -> Unit, acciones: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent, scrolledContainerColor = Color.Transparent,
            navigationIconContentColor = secundaria, actionIconContentColor = secundaria,
        ),
    )
}

@Composable
private fun AccionesPropietario(id: Int, nombre: String, onEdit: () -> Unit, onLiberar: () -> Unit) {
    var confirmar by rememberSaveable(id) { mutableStateOf(false) }
    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar Pokémon") }
    IconButton(onClick = { confirmar = true }) { Icon(Icons.Filled.Delete, "Liberar Pokémon") }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("¿Liberar a $nombre?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = false
                    onLiberar()
                }) {
                    Text("Liberar", color = rojo)
                }
            },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun EstadoDetalle(
    onBack: () -> Unit,
    mensaje: String? = null,
    accion: String = "",
    onAccion: () -> Unit = onBack,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        BarraDetalle(onBack)
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            if (mensaje == null) {
                CircularProgressIndicator(color = rojo)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(mensaje, textAlign = TextAlign.Center)
                    Button(onClick = onAccion, colors = ButtonDefaults.buttonColors(containerColor = rojo)) {
                        Text(accion, color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FichaDetalle(
    nombre: String,
    tipo: String,
    spriteUrl: String?,
    nivel: Int,
    entrenador: String,
    region: String,
    fecha: String,
    onBack: () -> Unit,
    onEntrenador: () -> Unit,
    acciones: @Composable RowScope.() -> Unit,
) {
    val tipos = remember(tipo) {
        tipo.split(',').map { it.trim() }.filter { it.isNotEmpty() }.map(::tipoDetalle).distinct()
    }
    val colorTipo = tipos.firstOrNull()?.color ?: Color.Gray
    Column(
        Modifier.fillMaxSize().background(fondo).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Brush.verticalGradient(listOf(
                    colorTipo.copy(alpha = 0.20f), colorTipo.copy(alpha = 0.10f),
                ))),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BarraDetalle(onBack, acciones)
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.size(168.dp).clip(CircleShape).background(colorTipo.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                if (spriteUrl.isNullOrBlank()) {
                    PokebolaDetalle()
                } else {
                    SubcomposeAsyncImage(
                        model = spriteUrl, contentDescription = null,
                        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
                        loading = { PokebolaDetalle() }, error = { PokebolaDetalle() },
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            Text(nombre, style = MaterialTheme.typography.headlineMedium, color = tinta,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (tipos.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    tipos.forEach { TypeChipDetalle(it) }
                }
            }
            Spacer(Modifier.height(16.dp))
            TarjetaNivel(nivel)
            Spacer(Modifier.height(14.dp))
            DatosDeCaptura(entrenador, region, fecha, onEntrenador)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TarjetaNivel(nivel: Int) {
    val valor = nivel.coerceIn(0, 100)
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7EBE9), contentColor = tinta),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Nivel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$valor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(" / 100", style = MaterialTheme.typography.bodyMedium, color = secundaria)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { valor / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = rojo, trackColor = Color(0xFFFFDAD5),
            )
        }
    }
}

@Composable
private fun DatosDeCaptura(entrenador: String, region: String, fecha: String, onEntrenador: () -> Unit) {
    val colores = ListItemDefaults.colors(containerColor = fondo, headlineColor = tinta,
        overlineColor = secundaria, leadingIconColor = secundaria, trailingIconColor = secundaria)
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = fondo), border = BorderStroke(1.dp, borde),
    ) {
        ListItem(
            modifier = Modifier.clickable(role = Role.Button, onClickLabel = "Abrir entrenador", onClick = onEntrenador),
            headlineContent = { Text(entrenador) }, overlineContent = { Text("Entrenador") },
            leadingContent = {
                val iniciales = entrenador.trim().split(Regex("\\s+")).take(2)
                    .mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
                Box(Modifier.size(40.dp).background(Color(0xFFDCE1FF), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(iniciales, color = Color(0xFF001550), fontWeight = FontWeight.Bold)
                }
            },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
            colors = colores,
        )
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = borde)
        ListItem(
            headlineContent = { Text(region) }, overlineContent = { Text("Región") },
            leadingContent = { Icon(Icons.Filled.LocationOn, null) }, colors = colores,
        )
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = borde)
        ListItem(
            headlineContent = { Text(fecha) }, overlineContent = { Text("Capturado") },
            leadingContent = { Icon(Icons.Filled.DateRange, null) }, colors = colores,
        )
    }
}

@Composable
private fun PokebolaDetalle() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(110.dp)) {
            val r = size.minDimension / 2.16f
            val trazo = r * 0.14f
            drawCircle(Color.White, r)
            drawArc(rojo, 180f, 180f, true,
                topLeft = Offset(center.x - r, center.y - r), size = Size(2 * r, 2 * r))
            drawCircle(tinta, r, style = Stroke(trazo))
            drawLine(tinta, Offset(center.x - r, center.y), Offset(center.x + r, center.y), trazo)
            drawCircle(tinta, r * 0.40f)
            drawCircle(Color.White, r * 0.25f)
            drawCircle(tinta, r * 0.12f)
        }
    }
}

private data class TipoDetalle(val etiqueta: String, val color: Color)

private fun tipoDetalle(tipo: String): TipoDetalle = when (tipo.lowercase()) {
    "grass", "planta" -> TipoDetalle("Planta", Color(0xFF78C850))
    "poison", "veneno" -> TipoDetalle("Veneno", Color(0xFFA040A0))
    "fire", "fuego" -> TipoDetalle("Fuego", Color(0xFFEF8031))
    "water", "agua" -> TipoDetalle("Agua", Color(0xFF6890F0))
    "electric", "eléctrico", "electrico" -> TipoDetalle("Eléctrico", Color(0xFFF8D030))
    "ice", "hielo" -> TipoDetalle("Hielo", Color(0xFF98D8D8))
    "bug", "bicho" -> TipoDetalle("Bicho", Color(0xFFA8B820))
    "ground", "tierra" -> TipoDetalle("Tierra", Color(0xFFE0C068))
    "rock", "roca" -> TipoDetalle("Roca", Color(0xFFB8A038))
    "fighting", "lucha" -> TipoDetalle("Lucha", Color(0xFFC03028))
    "psychic", "psíquico", "psiquico" -> TipoDetalle("Psíquico", Color(0xFFF85888))
    "ghost", "fantasma" -> TipoDetalle("Fantasma", Color(0xFF705898))
    "steel", "acero" -> TipoDetalle("Acero", Color(0xFFB8B8D0))
    "dragon", "dragón" -> TipoDetalle("Dragón", Color(0xFF7038F8))
    "dark", "siniestro" -> TipoDetalle("Siniestro", Color(0xFF705848))
    "flying", "volador" -> TipoDetalle("Volador", Color(0xFFA890F0))
    "fairy", "hada" -> TipoDetalle("Hada", Color(0xFFEE99AC))
    "normal" -> TipoDetalle("Normal", Color(0xFFA8A878))
    else -> TipoDetalle(tipo.replaceFirstChar { it.uppercase() }, Color.Gray)
}

@Composable
private fun TypeChipDetalle(tipo: TipoDetalle) {
    val texto = if (tipo.color.luminance() > 0.18f) Color(0xFF1D1514) else Color.White
    Surface(shape = RoundedCornerShape(8.dp), color = tipo.color, contentColor = texto) {
        Text(tipo.etiqueta, Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780, name = "Detalle de Bulbasaur")
@Composable
private fun PreviewDetallePokemon() {
    MaterialTheme {
        FichaDetalle(
            nombre = "Bulbasaur", tipo = "grass,poison", spriteUrl = null, nivel = 5,
            entrenador = "Ash Ketchum", region = "Kanto", fecha = formatearFechaCaptura("2026-11-24"),
            onBack = {}, onEntrenador = {},
            acciones = { AccionesPropietario(id = 1, nombre = "Bulbasaur", onEdit = {}, onLiberar = {}) },
        )
    }
}
