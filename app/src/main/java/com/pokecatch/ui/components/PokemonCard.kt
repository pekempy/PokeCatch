package com.pokecatch.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.model.ivPercent

@Composable
fun SpeciesCard(
    species: PokemonEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${species.dexNumber}.png",
                contentDescription = "Sprite for ${species.nameEn}",
                modifier = Modifier.size(72.dp),
            )
            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
            ) {
                Text(
                    text = species.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    TypeBadge(species.type1)
                    if (species.type2.isNotEmpty()) {
                        TypeBadge(
                            species.type2,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                Text(
                    text = "#%03d".format(species.dexNumber),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
fun CaughtCard(
    caught: CaughtPokemon,
    onRelease: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${caught.dexNumber}.png",
                contentDescription = "Sprite for ${caught.nameEn}",
                modifier = Modifier.size(72.dp),
            )
            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = caught.nickname ?: caught.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (caught.isShiny) {
                        Text(
                            text = "⭐",
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                Text(
                    text = "IV: ${String.format("%.1f", caught.ivPercent)}%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = "Lvl ${caught.level}",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Toggle favorite",
                    tint = if (caught.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRelease) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Release Pokémon",
                )
            }
        }
    }
}
