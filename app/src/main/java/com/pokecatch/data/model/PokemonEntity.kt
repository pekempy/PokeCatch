package com.pokecatch.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Mirrors the poketwo CSV schema (catchable species from poketwo/data).
 * Sprite URL: PokéAPI sprites CDN by dex_number.
 */
@Entity(tableName = "pokemon_species")
data class PokemonEntity(
    @PrimaryKey val id: Int,
    val dexNumber: Int,
    val slug: String,
    val nameEn: String,
    val nameEn2: String,          // alternate English name / alias
    val type1: String,
    val type2: String,            // empty string if single type
    val abundance: Int,           // spawn weight (higher = more common); poketwo uses this for random_spawn
    val catchable: Boolean,
    val description: String,
    val height: Int,              // decimeters
    val weight: Int,              // hectograms
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSatk: Int,
    val baseSdef: Int,
    val baseSpd: Int,
    val isLegendary: Boolean,
    val isMythical: Boolean,
    val isUltraBeast: Boolean,
    val genderRate: Int,          // -1 = genderless, 0 = always male, 8 = always female, else female_ratio = rate/8
    val hasGenderDiffs: Boolean,
)
