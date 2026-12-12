package com.pokecatch.engine

import com.pokecatch.data.model.PokemonEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CatchEngine @Inject constructor() {
    fun attempt(species: PokemonEntity): Boolean {
        val baseRate = when {
            species.isLegendary || species.isMythical || species.isUltraBeast -> 0.10f
            species.abundance >= 512 -> 0.70f
            species.abundance >= 96  -> 0.55f
            else                     -> 0.40f
        }
        val jitter = Random.nextFloat() * 0.10f - 0.05f
        return Random.nextFloat() < (baseRate + jitter).coerceIn(0f, 1f)
    }
}
