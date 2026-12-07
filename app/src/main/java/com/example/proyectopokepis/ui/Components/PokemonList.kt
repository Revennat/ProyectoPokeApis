package com.example.proyectopokepis.ui.Components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.proyectopokepis.data.remote.dto.PokemonDto
import com.example.proyectopokepis.ui.UiState
import com.example.proyectopokepis.ui.ViewModel.PokemonListViewModel



@Composable
fun PokemonCard(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstTypeColor = pokemonTypeStyle(pokemon.tipos.firstOrNull().orEmpty()).color

    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = RoundedCornerShape(12.dp),
                color = firstTypeColor.copy(alpha = 0.20f),
            ) {
                PokemonSprite(
                    spriteUrl = pokemon.sprite_url,
                    contentDescription = pokemon.nombre,
                    size = 72.dp,
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pokemon.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    LevelBadge(level = pokemon.nivel)
                }

                Spacer(Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.tipos.forEach { tipo ->
                        TypeChip(type = tipo)
                    }
                }

                Spacer(Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { (pokemon.nivel.coerceIn(1, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    strokeCap = StrokeCap.Round,
                )
            }
        }
    }
}

data class PokemonTypeVisual(val label: String, val color: Color, val darkText: Boolean = false)

fun pokemonTypeStyle(rawType: String): PokemonTypeVisual = when (rawType.trim().lowercase()) {
    "fire" -> PokemonTypeVisual("Fuego", Color(0xFFF08030))
    "water" -> PokemonTypeVisual("Agua", Color(0xFF6890F0))
    "grass" -> PokemonTypeVisual("Planta", Color(0xFF78C850))
    "electric" -> PokemonTypeVisual("Eléctrico", Color(0xFFF8D030), darkText = true)
    "poison" -> PokemonTypeVisual("Veneno", Color(0xFFA040A0))
    "normal" -> PokemonTypeVisual("Normal", Color(0xFFA8A878))
    "psychic" -> PokemonTypeVisual("Psíquico", Color(0xFFF85888))
    "ice" -> PokemonTypeVisual("Hielo", Color(0xFF98D8D8), darkText = true)
    "fighting" -> PokemonTypeVisual("Lucha", Color(0xFFC03028))
    "ground" -> PokemonTypeVisual("Tierra", Color(0xFFE0C068), darkText = true)
    "flying" -> PokemonTypeVisual("Volador", Color(0xFFA890F0))
    "bug" -> PokemonTypeVisual("Bicho", Color(0xFFA8B820))
    "rock" -> PokemonTypeVisual("Roca", Color(0xFFB8A038))
    "ghost" -> PokemonTypeVisual("Fantasma", Color(0xFF705898))
    "dragon" -> PokemonTypeVisual("Dragón", Color(0xFF7038F8))
    "dark" -> PokemonTypeVisual("Siniestro", Color(0xFF705848))
    "steel" -> PokemonTypeVisual("Acero", Color(0xFFB8B8D0), darkText = true)
    "fairy" -> PokemonTypeVisual("Hada", Color(0xFFEE99AC), darkText = true)
    else -> PokemonTypeVisual(rawType.ifBlank { "Normal" }, Color(0xFF9E9E9E))
}

@Composable
fun TypeChip(type: String, modifier: Modifier = Modifier) {
    val style = pokemonTypeStyle(type)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = style.color,
    ) {
        Text(
            text = style.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (style.darkText) Color(0xFF1F1F1F) else Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun LevelBadge(level: Int, textOverride: String? = null, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(
            text = textOverride ?: "Nv. $level",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun PokemonSprite(
    spriteUrl: String?,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    if (spriteUrl.isNullOrBlank()) {
        PokeballPlaceholder(modifier = modifier.size(size).padding(size * 0.2f))
    } else {
        AsyncImage(
            model = spriteUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size).padding(4.dp),
        )
    }
}

@Composable
fun PokeballPlaceholder(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeColor = Color(0xFF9E9E9E)
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val dashed = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
        drawCircle(color = strokeColor, radius = radius * 0.9f, center = center, style = dashed)
        drawLine(
            color = strokeColor,
            start = Offset(center.x - radius * 0.9f, center.y),
            end = Offset(center.x + radius * 0.9f, center.y),
            strokeWidth = 2.dp.toPx(),
        )
        drawCircle(color = strokeColor, radius = radius * 0.25f, center = center, style = Stroke(2.dp.toPx()))
    }
}


