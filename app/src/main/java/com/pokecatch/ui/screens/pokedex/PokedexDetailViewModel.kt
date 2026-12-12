package com.pokecatch.ui.screens.pokedex

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.inject.Inject

data class VariantDisplay(
    val entity: PokemonEntity,
    /** Resolved sprite URL — correct PokeAPI CDN URL looked up by slug. */
    val spriteUrl: String,
    /** True if the player has at least one caught Pokémon with speciesId == entity.id. */
    val isCaught: Boolean,
)

@HiltViewModel
class PokedexDetailViewModel @Inject constructor(
    private val repo: PokemonRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val dexNumber: Int = savedStateHandle["dexNumber"] ?: 1
    private val variantsWithSprites = channelFlow<List<Pair<PokemonEntity, String>>> {
        val entities = repo.getVariants(dexNumber)
        send(entities.map { it to fallbackSpriteUrl(it) })
        val resolved = entities.map { entity ->
            async(Dispatchers.IO) { entity to (pokeApiSpriteUrl(entity.slug) ?: fallbackSpriteUrl(entity)) }
        }.awaitAll()
        send(resolved)
    }
    val variants: StateFlow<List<VariantDisplay>> = combine(
        variantsWithSprites,
        repo.caughtSpeciesIds().map { it.toSet() },
    ) { withSprites, caughtIds ->
        withSprites.map { (entity, url) ->
            VariantDisplay(entity, url, isCaught = entity.id in caughtIds)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    companion object {
        fun fallbackSpriteUrl(e: PokemonEntity) =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${e.dexNumber}.png"

        suspend fun pokeApiSpriteUrl(slug: String): String? = withContext(Dispatchers.IO) {
            try {
                val json = JSONObject(URL("https://pokeapi.co/api/v2/pokemon/$slug").readText())
                json.getJSONObject("sprites").getString("front_default")
                    .takeIf { it != "null" && it.isNotEmpty() }
            } catch (_: Exception) { null }
        }
    }
}
