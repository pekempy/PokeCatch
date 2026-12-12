package com.pokecatch.ui.screens.catching

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.pokecatch.ui.components.TypeBackground
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.model.ivPercent
import com.pokecatch.ui.components.TypeBadge

@Composable
fun CatchScreen(
    speciesId: Int,
    vm: CatchViewModel = hiltViewModel(),
) {
    LaunchedEffect(speciesId) { vm.loadSpecies(speciesId) }

    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (val s = state) {
            is CatchState.Idle -> CircularProgressIndicator()

            is CatchState.Spawned -> GuessUI(
                species = s.species,
                isShiny = s.isShiny,
                wrongGuess = s.wrongGuess,
                onGuess = vm::guessName,
            )

            is CatchState.Result -> CaughtResultUI(caught = s.caught)
        }
    }
}

@Composable
private fun GuessUI(
    species: PokemonEntity,
    isShiny: Boolean,
    wrongGuess: Boolean,
    onGuess: (String) -> Unit,
) {
    var input by remember { mutableStateOf("") }

    Text(
        text = if (isShiny) "✨ A wild Pokémon appeared!" else "A wild Pokémon appeared!",
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(16.dp))

    // Type-matched background scene with sprite centred on top
    TypeBackground(
        type = species.type1,
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        AsyncImage(
            model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${if (isShiny) "shiny/" else ""}${species.dexNumber}.png",
            contentDescription = "Wild Pokémon",
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.Center),
        )
    }

    Spacer(Modifier.height(10.dp))

    // Type badges beneath the scene
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TypeBadge(species.type1)
        if (species.type2.isNotEmpty()) TypeBadge(species.type2)
    }

    Spacer(Modifier.height(24.dp))

    Text(
        text = "What's the name of this Pokémon?",
        style = MaterialTheme.typography.bodyLarge,
    )

    Spacer(Modifier.height(12.dp))

    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("Pokémon name") },
        singleLine = true,
        isError = wrongGuess,
        supportingText = if (wrongGuess) {
            { Text("That's not right! Try again.", color = MaterialTheme.colorScheme.error) }
        } else null,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onGuess(input) }),
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(12.dp))

    Button(
        onClick = { onGuess(input) },
        modifier = Modifier.fillMaxWidth(),
        enabled = input.isNotBlank(),
    ) {
        Text("Guess!")
    }
}

@Composable
private fun CaughtResultUI(caught: com.pokecatch.data.model.CaughtPokemon) {
    Text(
        text = if (caught.isShiny) "✨ Gotcha! Shiny ${caught.nameEn} was caught!"
               else "Gotcha! ${caught.nameEn} was caught!",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(16.dp))

    AsyncImage(
        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${if (caught.isShiny) "shiny/" else ""}${caught.dexNumber}.png",
        contentDescription = caught.nameEn,
        modifier = Modifier.size(140.dp),
    )

    Spacer(Modifier.height(16.dp))

    Text("Level ${caught.level}  •  IV ${String.format("%.1f", caught.ivPercent)}%")
    Text("Gender: ${caught.gender}", style = MaterialTheme.typography.bodySmall)

    if (caught.isShiny) {
        Spacer(Modifier.height(8.dp))
        Text("✨ Shiny!", color = Color(0xFFFFD700), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
