package com.pokecatch.ui.screens.pokedex

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.ui.screens.settings.SettingsViewModel
import com.pokecatch.util.GenUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class PokedexState(
    val species: List<PokemonEntity> = emptyList(),
    /** dexNumbers that have appeared in a spawn notification. */
    val seen: Set<Int> = emptySet(),
    /** dexNumbers the player has caught at least once. */
    val caught: Set<Int> = emptySet(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PokedexViewModel @Inject constructor(
    private val repo: PokemonRepository,
    private val dataStore: DataStore<Preferences>,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val enabledGensFlow: Flow<Set<String>> = dataStore.data
        .map { it[SettingsViewModel.ENABLED_GENS] ?: GenUtil.defaultEnabledGens() }

    val state: StateFlow<PokedexState> = combine(
        _query.flatMapLatest { q ->
            if (q.isBlank()) repo.baseForms() else repo.searchBaseForms(q)
        },
        repo.seenDexNumbers().map { it.toSet() },
        repo.caughtDexNumbers().map { it.toSet() },
        enabledGensFlow,
    ) { species, seen, caught, enabledGens ->
        PokedexState(
            species = species.filter { GenUtil.isEnabled(it.dexNumber, enabledGens) },
            seen = seen,
            caught = caught,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PokedexState(),
    )

    fun onSearch(q: String) { _query.value = q }
}
