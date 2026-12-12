package com.pokecatch.ui.screens.catching

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.engine.IvGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CatchState {
    object Idle : CatchState()
    /** Species is on screen; wrongGuess = last attempt was incorrect. */
    data class Spawned(
        val species: PokemonEntity,
        val isShiny: Boolean,
        val wrongGuess: Boolean = false,
    ) : CatchState()
    data class Result(val caught: CaughtPokemon) : CatchState()
}

@HiltViewModel
class CatchViewModel @Inject constructor(
    private val repo: PokemonRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<CatchState>(CatchState.Idle)
    val state: StateFlow<CatchState> = _state

    /** Called when the app opens from a notification with a specific species. */
    fun loadSpecies(id: Int) {
        viewModelScope.launch {
            _state.value = CatchState.Idle
            val species = repo.getSpeciesById(id) ?: return@launch
            _state.value = CatchState.Spawned(species, IvGenerator.isShiny())
        }
    }

    /**
     * Attempt to identify the Pokémon by name.
     * Accepts: English name, alternate name, or slug (hyphens → spaces), all case-insensitive.
     */
    fun guessName(input: String) {
        val current = _state.value as? CatchState.Spawned ?: return
        val s = current.species
        val guess = input.trim()
        val correct = guess.equals(s.nameEn, ignoreCase = true) ||
            (s.nameEn2.isNotEmpty() && guess.equals(s.nameEn2, ignoreCase = true)) ||
            guess.equals(s.slug.replace("-", " "), ignoreCase = true)

        if (correct) {
            viewModelScope.launch {
                val caught = repo.catchPokemon(s, current.isShiny)
                _state.value = CatchState.Result(caught)
            }
        } else {
            _state.value = current.copy(wrongGuess = true)
        }
    }
}
