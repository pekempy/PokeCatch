package com.pokecatch.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One entry per caught Pokémon. Multiple catches of the same species are allowed
 * (like poketwo). Each has independent IVs and a shiny flag.
 */
@Entity(
    tableName = "caught_pokemon",
    foreignKeys = [
        ForeignKey(
            entity = PokemonEntity::class,
            parentColumns = ["id"],
            childColumns = ["speciesId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("speciesId")],
)
data class CaughtPokemon(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val speciesId: Int,
    val dexNumber: Int,
    val nameEn: String,
    val level: Int,
    val xp: Int = 0,
    val ivHp: Int,
    val ivAtk: Int,
    val ivDef: Int,
    val ivSatk: Int,
    val ivSdef: Int,
    val ivSpd: Int,
    val isShiny: Boolean,
    val gender: String,           // "Male", "Female", "Genderless"
    val nickname: String = "",
    val caughtAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
)

/** Total IV percentage out of 186 (6 × 31). */
val CaughtPokemon.ivPercent: Float
    get() = (ivHp + ivAtk + ivDef + ivSatk + ivSdef + ivSpd) / 186f * 100f
