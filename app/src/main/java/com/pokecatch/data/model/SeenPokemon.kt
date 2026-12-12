package com.pokecatch.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row per dex number that has ever been shown in a spawn notification. */
@Entity(tableName = "seen_pokemon")
data class SeenPokemon(
    @PrimaryKey val dexNumber: Int,
    val seenAt: Long = System.currentTimeMillis(),
)
