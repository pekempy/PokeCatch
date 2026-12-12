package com.pokecatch.engine

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.ui.screens.settings.SettingsViewModel
import com.pokecatch.util.GenUtil
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlinx.coroutines.flow.first

@Singleton
class SpawnEngine @Inject constructor(
    private val repository: PokemonRepository,
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun spawnRandom(): PokemonEntity {
        val enabledGens = dataStore.data.first()[SettingsViewModel.ENABLED_GENS]
            ?: GenUtil.defaultEnabledGens()
        val catchable = repository.getAllSpeciesList()
            .filter { it.catchable && GenUtil.isEnabled(it.dexNumber, enabledGens) }

        if (catchable.isEmpty()) {
            throw IllegalStateException("No catchable Pokémon available to spawn")
        }

        val totalAbundance = catchable.sumOf { it.abundance }
        var pick = Random.nextInt(totalAbundance)

        for (species in catchable) {
            pick -= species.abundance
            if (pick < 0) {
                return species
            }
        }

        return catchable.last()
    }
}
