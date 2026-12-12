package com.pokecatch.ui.screens.collection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.ui.screens.pokedex.PokedexDetailViewModel
import com.pokecatch.ui.screens.pokedex.VariantDisplay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionDetailViewModel @Inject constructor(
    private val repo: PokemonRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val uid: Long = savedStateHandle["uid"] ?: 0L

    val caught: StateFlow<CaughtPokemon?> = repo.getCaughtByUid(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /**
     * All variants for this Pokémon's dex number, with correct sprite URLs and
     * isCaught flag — same logic as PokedexDetailViewModel so tabs respect
     * the same seen/caught hiding rules.
     */
    val variants: StateFlow<List<VariantDisplay>> = combine(
        repo.getCaughtByUid(uid)
            .filterNotNull()
            .flatMapLatest { c ->
                channelFlow {
                    val entities = repo.getVariants(c.dexNumber)
                    // Emit immediately with fallback sprites
                    send(entities.map { it to PokedexDetailViewModel.fallbackSpriteUrl(it) })
                    // Resolve correct PokeAPI URLs in parallel
                    val resolved = entities.map { e ->
                        async(Dispatchers.IO) {
                            e to (PokedexDetailViewModel.pokeApiSpriteUrl(e.slug)
                                ?: PokedexDetailViewModel.fallbackSpriteUrl(e))
                        }
                    }.awaitAll()
                    send(resolved)
                }
            },
        repo.caughtSpeciesIds().map { it.toSet() },
    ) { withSprites, caughtIds ->
        withSprites.map { (entity, url) ->
            VariantDisplay(entity, url, isCaught = entity.id in caughtIds)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleFavorite() {
        val c = caught.value ?: return
        viewModelScope.launch { repo.toggleFavorite(c.uid, c.isFavorite) }
    }

    fun setNickname(name: String) {
        viewModelScope.launch { repo.setNickname(uid, name) }
    }

    fun release(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.releasePokemon(uid)
            onDone()
        }
    }
}
