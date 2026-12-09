package com.example.proyectopokepis.ui.screens.pokemon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.ui.Components.PokemonSprite
import com.example.proyectopokepis.ui.Model.PokemonFormUiState
import com.example.proyectopokepis.ui.ViewModel.PokemonFormViewModel
import com.google.gson.JsonParseException
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.IOException
import java.util.Locale
import kotlin.math.roundToInt

private val coloresFormulario = lightColorScheme(
    primary = Color(0xFFC62828),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD5),
    onPrimaryContainer = Color(0xFF420300),
    secondaryContainer = Color(0xFFDCE1FF),
    onSecondaryContainer = Color(0xFF001550),
    surface = Color(0xFFFFF8F7),
    surfaceContainer = Color(0xFFF7EBE9),
    onSurface = Color(0xFF231918),
    onSurfaceVariant = Color(0xFF534341),
    outline = Color(0xFF857371),
)

@Composable
fun PokemonFormScreen(
    viewModel: PokemonFormViewModel,
    onBack: () -> Unit,
    pokemonId: Int? = viewModel.pokemonIdInicial,
    onSaved: (Int) -> Unit,
) {
    val estadoVm by viewModel.uiState.collectAsStateWithLifecycle()
    val estado = if (estadoVm.pokemonId == pokemonId) estadoVm
    else PokemonFormUiState(pokemonId = pokemonId, isLoading = true)
    val snackbar = remember(viewModel, pokemonId) { SnackbarHostState() }
    val alGuardar by rememberUpdatedState(onSaved)

    LaunchedEffect(viewModel, pokemonId) {
        viewModel.abrirFormulario(pokemonId)
    }

    LaunchedEffect(viewModel, pokemonId, estado.savedPokemonId, estado.snackbarMessage) {
        val id = estado.savedPokemonId ?: return@LaunchedEffect
        val mensaje = estado.snackbarMessage ?: return@LaunchedEffect
        snackbar.showSnackbar(message = mensaje, duration = SnackbarDuration.Short)
        viewModel.consumirSnackbar()
        alGuardar(id)
    }

    FormularioPokemon(
        estado = estado,
        snackbar = snackbar,
        onBack = onBack,
        onNombre = viewModel::onNombreChange,
        onTipo = viewModel::onTipoChange,
        onNivel = viewModel::onNivelChange,
        onGuardar = viewModel::guardar,
        onReintentar = viewModel::cargarPokemon,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioPokemon(
    estado: PokemonFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onNombre: (String) -> Unit,
    onTipo: (String) -> Unit,
    onNivel: (String) -> Unit,
    onGuardar: () -> Unit,
    onReintentar: () -> Unit,
) {
    val editando = estado.pokemonId != null
    val habilitado = !estado.isLoading && estado.savedPokemonId == null
    val nivel = estado.nivel.toIntOrNull()?.coerceIn(1, 100) ?: 1
    val foco = LocalFocusManager.current

    MaterialTheme(colorScheme = coloresFormulario) {
        val colores = MaterialTheme.colorScheme
        Scaffold(
            containerColor = colores.surface,
            contentColor = colores.onSurface,
            topBar = {
                TopAppBar(
                    title = { Text(if (editando) "Editar Pokémon" else "Capturar Pokémon") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.Close, contentDescription = "Descartar y volver")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colores.surface),
                )
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            if (editando && estado.pokemonCargado == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    if (estado.isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(estado.errorMessage ?: "No se pudo cargar el Pokémon.")
                            TextButton(onClick = onReintentar) { Text("Reintentar") }
                        }
                    }
                }
                return@Scaffold
            }
            Column(
                Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            ) {
                val urlInicial = estado.pokemonCargado
                    ?.takeIf { it.nombre.trim().equals(estado.nombre.trim(), ignoreCase = true) }
                    ?.sprite_url
                VistaPreviaCaptura(estado.nombre, nivel, urlInicial)
                Spacer(Modifier.height(12.dp))
                val errorNombre = estado.fieldErrors["nombre"]
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = { onNombre(it.take(255)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre") },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = colores.primary,
                        unfocusedLabelColor = colores.primary,
                    ),
                    singleLine = true,
                    enabled = habilitado,
                    isError = errorNombre != null,
                    supportingText = if (errorNombre != null) ({ Text(errorNombre) }) else null,
                    trailingIcon = {
                        if (estado.nombre.isNotEmpty()) {
                            IconButton(onClick = { onNombre("") }, enabled = habilitado) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar nombre")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { foco.moveFocus(FocusDirection.Next) }),
                )
                Spacer(Modifier.height(12.dp))

                Spacer(Modifier.height(12.dp))
                val errorTipo = estado.fieldErrors["tipo"]
                OutlinedTextField(
                    value = estado.tipo,
                    onValueChange = onTipo,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tipo (respaldo)") },
                    singleLine = true,
                    enabled = habilitado,
                    isError = errorTipo != null,
                    supportingText = if (errorTipo != null) ({ Text(errorTipo) }) else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { foco.clearFocus() }),
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (tipo in listOf("fire", "water", "grass", "electric")) {
                        val elegido = estado.tipo.trim().equals(tipo, ignoreCase = true)
                        SuggestionChip(
                            onClick = { onTipo(tipo) },
                            enabled = habilitado,
                            label = { Text(tipo, fontWeight = if (elegido) FontWeight.Bold else FontWeight.Normal) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (elegido) colores.primaryContainer else Color.Transparent,
                                labelColor = if (elegido) colores.onPrimaryContainer else colores.onSurface,
                            ),
                            border = if (elegido) null else BorderStroke(1.dp, colores.outline),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Nivel", style = MaterialTheme.typography.titleMedium)
                    LevelBadge(nivel)
                }
                Slider(
                    value = nivel.toFloat(),
                    onValueChange = { onNivel(it.roundToInt().toString()) },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Nivel del Pokémon" },
                    enabled = habilitado, valueRange = 1f..100f, steps = 98,
                    colors = SliderDefaults.colors(
                        inactiveTrackColor = colores.primaryContainer,
                        activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent,
                    ),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1", style = MaterialTheme.typography.labelMedium, color = colores.onSurfaceVariant)
                    Text("100", style = MaterialTheme.typography.labelMedium, color = colores.onSurfaceVariant)
                }
                estado.fieldErrors["nivel"]?.let { MensajeDeError(it) }
                estado.errorMessage?.let { MensajeDeError(it) }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        foco.clearFocus()
                        onGuardar()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = habilitado,
                    shape = CircleShape,
                ) {
                    if (estado.isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp,
                            color = LocalContentColor.current)
                    } else {
                        PokebolaFormulario(Modifier.size(20.dp), monocroma = true)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        when {
                            estado.isLoading && editando -> "Guardando…"
                            estado.isLoading -> "Capturando…"
                            editando -> "Guardar cambios"
                            else -> "Capturar"
                        },
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun LevelBadge(nivel: Int) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFE08A),
        contentColor = Color(0xFF312100)) {
        Text(nivel.toString(), Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MensajeDeError(texto: String) {
    Text(texto, Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun VistaPreviaCaptura(nombre: String, nivel: Int, urlInicial: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFF5D6C4)),
                contentAlignment = Alignment.Center,
            ) {
                SpriteFormulario(nombre, urlInicial)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(nombre.trim().ifEmpty { "Nombre del Pokémon" }, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Text("Vista previa · Nv. $nivel", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
// La consulta pública solo alimenta la vista previa. Guardar sigue pasando por PokemonRepository.
private interface PokeApiSprite {
    @GET("pokemon/{nombre}/")
    suspend fun buscar(@Path("nombre") nombre: String): retrofit2.Response<FichaSprite>
}

private data class FichaSprite(@SerializedName("sprites") val sprites: ImagenesSprite?)
private data class ImagenesSprite(@SerializedName("front_default") val frontal: String?)

private val apiSprites by lazy {
    Retrofit.Builder().baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(PokeApiSprite::class.java)
}

@Composable
private fun SpriteFormulario(nombre: String, urlInicial: String?) {
    val clave = nombre.trim().lowercase(Locale.ROOT).replace(' ', '-')
    val enPreview = LocalInspectionMode.current
    var url by remember(clave, urlInicial) { mutableStateOf(urlInicial?.takeIf { it.isNotBlank() }) }

    LaunchedEffect(clave, urlInicial, enPreview) {
        if (enPreview || !urlInicial.isNullOrBlank() || clave.isEmpty()) return@LaunchedEffect
        delay(450)
        url = try {
            apiSprites.buscar(clave).body()?.sprites?.frontal
        } catch (_: IOException) {
            null
        } catch (_: JsonParseException) {
            null
        }
    }
    if (url == null || enPreview) {
        PokebolaFormulario(Modifier.size(38.dp))
    } else {
        SubcomposeAsyncImage(
            model = url, contentDescription = null, modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            loading = { SpriteDeRespaldo() },
            error = { SpriteDeRespaldo() },
        )
    }
}

@Composable
private fun SpriteDeRespaldo() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        PokebolaFormulario(Modifier.size(38.dp))
    }
}

@Composable
private fun PokebolaFormulario(modifier: Modifier, monocroma: Boolean = false) {
    val tinta = if (monocroma) LocalContentColor.current else Color(0xFF231918)
    Canvas(modifier) {
        val r = size.minDimension * 0.44f
        val trazo = r * 0.13f
        if (!monocroma) {
            drawCircle(Color.White, r)
            drawArc(Color(0xFFC62828), 180f, 180f, true,
                Offset(center.x - r, center.y - r), Size(2 * r, 2 * r))
        }
        drawCircle(tinta, r, style = Stroke(trazo))
        drawLine(tinta, Offset(center.x - r, center.y), Offset(center.x + r, center.y), trazo)
        drawCircle(tinta, r * 0.36f)
        drawCircle(if (monocroma) Color(0xFFC62828) else Color.White, r * 0.21f)
        if (!monocroma) drawCircle(tinta, r * 0.1f)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780, name = "Capturar Pokémon")
@Composable
private fun PreviewPokemonFormScreen() {
    FormularioPokemon(
        estado = PokemonFormUiState(nombre = "Charmander", tipo = "fire", nivel = "5"),
        snackbar = remember { SnackbarHostState() },
        onBack = {}, onNombre = {}, onTipo = {}, onNivel = {}, onGuardar = {}, onReintentar = {},
    )
}
