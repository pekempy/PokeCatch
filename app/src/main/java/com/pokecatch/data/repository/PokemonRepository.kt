package com.pokecatch.data.repository

import com.pokecatch.data.db.PokemonDao
import com.pokecatch.data.db.CaughtPokemonDao
import com.pokecatch.data.db.SeenPokemonDao
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.engine.IvGenerator
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonRepository @Inject constructor(
    private val pokemonDao: PokemonDao,
    private val caughtDao: CaughtPokemonDao,
    private val seenDao: SeenPokemonDao,
) {
    fun allSpecies(): Flow<List<PokemonEntity>> = pokemonDao.getAllFlow()

    fun searchSpecies(q: String): Flow<List<PokemonEntity>> = pokemonDao.searchFlow(q)

    fun caughtCollection(): Flow<List<CaughtPokemon>> = caughtDao.getAllFlow()

    suspend fun getSpeciesById(id: Int): PokemonEntity? = pokemonDao.getById(id)

    suspend fun getAllSpeciesList(): List<PokemonEntity> = pokemonDao.getAll()

    suspend fun catchPokemon(species: PokemonEntity, isShiny: Boolean = false): CaughtPokemon {
        val ivs = IvGenerator.randomIvs()
        val gender = IvGenerator.randomGender(species.genderRate)
        val caughtPokemon = CaughtPokemon(
            speciesId = species.id,
            dexNumber = species.dexNumber,
            nameEn    = species.nameEn,
            level     = Random.nextInt(1, 36),
            xp        = 0,
            ivHp      = ivs[0],
            ivAtk     = ivs[1],
            ivDef     = ivs[2],
            ivSatk    = ivs[3],
            ivSdef    = ivs[4],
            ivSpd     = ivs[5],
            isShiny   = isShiny,
            gender    = gender,
        )
        caughtDao.insert(caughtPokemon)
        return caughtPokemon
    }

    suspend fun releasePokemon(uid: Long) {
        caughtDao.deleteById(uid)
    }

    suspend fun toggleFavorite(uid: Long, current: Boolean) {
        caughtDao.setFavorite(uid, !current)
    }

    suspend fun setNickname(uid: Long, name: String) {
        caughtDao.setNickname(uid, name)
    }

    fun baseForms(): Flow<List<PokemonEntity>> = pokemonDao.getBaseFormsFlow()

    fun searchBaseForms(q: String): Flow<List<PokemonEntity>> = pokemonDao.searchBaseFormsFlow(q)

    suspend fun getVariants(dexNumber: Int): List<PokemonEntity> = pokemonDao.getVariantsByDexNumber(dexNumber)

    fun seenDexNumbers(): Flow<List<Int>> = seenDao.getSeenDexNumbersFlow()

    fun caughtDexNumbers(): Flow<List<Int>> = caughtDao.getCaughtDexNumbersFlow()

    fun caughtSpeciesIds(): Flow<List<Int>> = caughtDao.getCaughtSpeciesIdsFlow()

    suspend fun markSeen(dexNumber: Int) {
        seenDao.markSeen(com.pokecatch.data.model.SeenPokemon(dexNumber))
    }

    suspend fun getAllCaught(): List<CaughtPokemon> = caughtDao.getAll()

    suspend fun insertCaughtRaw(c: CaughtPokemon): Long = caughtDao.insert(c.copy(uid = 0))

    suspend fun getSpeciesByDexNumber(dexNumber: Int): PokemonEntity? = pokemonDao.getByDexNumber(dexNumber)

    fun getCaughtByUid(uid: Long): kotlinx.coroutines.flow.Flow<CaughtPokemon?> = caughtDao.getByUid(uid)
}
