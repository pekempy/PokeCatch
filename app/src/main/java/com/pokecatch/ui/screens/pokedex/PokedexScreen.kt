package com.pokecatch.ui.screens.pokedex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.ui.components.TypeBadge

@Composable
fun PokedexScreen(
    onDexClick: (Int) -> Unit = {},
    vm: PokedexViewModel = hiltViewModel(),
) {
    val pokedexState by vm.state.collectAsState()
    val query by vm.query.collectAsState()

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        TextField(
            value = query,
            onValueChange = vm::onSearch,
            label = { Text("Search Pokémon") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )
        LazyColumn {
            items(pokedexState.species, key = { it.dexNumber }) { species ->
                val seen   = species.dexNumber in pokedexState.seen
                val caught = species.dexNumber in pokedexState.caught
                SpeciesCard(
                    pokemon = species,
                    seen = seen,
                    caught = caught,
                    onClick = { onDexClick(species.dexNumber) },
                )
            }
        }
    }
}

@Composable
fun SpeciesCard(
    pokemon: PokemonEntity,
    seen: Boolean,
    caught: Boolean,
    onClick: () -> Unit = {},
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Sprite — black silhouette until caught
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${pokemon.dexNumber}.png",
                contentDescription = if (seen) pokemon.nameEn else "???",
                modifier = Modifier.size(64.dp),
                colorFilter = if (!caught) ColorFilter.tint(Color.Black) else null,
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                // Number always visible; name hidden until seen
                Text(
                    text = "#%03d  %s".format(pokemon.dexNumber, if (seen) pokemon.nameEn else "???"),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (seen) {
                    Row(modifier = Modifier.padding(top = 2.dp)) {
                        TypeBadge(pokemon.type1)
                        if (pokemon.type2.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            TypeBadge(pokemon.type2)
                        }
                    }
                } else {
                    Text(
                        "Not yet encountered",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (seen && pokemon.isLegendary) {
                Text("★", style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
