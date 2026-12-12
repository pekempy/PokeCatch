package com.pokecatch.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pokecatch.data.model.PokemonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon_species ORDER BY dexNumber")
    fun getAllFlow(): Flow<List<PokemonEntity>>

    @Query(
        "SELECT * FROM pokemon_species WHERE " +
                "(nameEn LIKE '%' || :q || '%' OR type1 LIKE '%' || :q || '%' OR type2 LIKE '%' || :q || '%') " +
                "ORDER BY dexNumber"
    )
    fun searchFlow(q: String): Flow<List<PokemonEntity>>

    @Query("SELECT * FROM pokemon_species WHERE id = :id")
    suspend fun getById(id: Int): PokemonEntity?

    @Query("SELECT * FROM pokemon_species WHERE catchable = 1 AND dexNumber > 0")
    suspend fun getAll(): List<PokemonEntity>


    @Query("SELECT * FROM pokemon_species WHERE dexNumber = :dexNumber AND dexNumber > 0 ORDER BY id LIMIT 1")
    suspend fun getByDexNumber(dexNumber: Int): PokemonEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(list: List<PokemonEntity>)

    @Query("SELECT COUNT(*) FROM pokemon_species")
    suspend fun count(): Int

    // One representative per dex number (lowest id = base form), ordered by dexNumber
    @Query("""
        SELECT * FROM pokemon_species
        WHERE dexNumber > 0
          AND id IN (SELECT MIN(id) FROM pokemon_species WHERE dexNumber > 0 GROUP BY dexNumber)
        ORDER BY dexNumber
    """)
    fun getBaseFormsFlow(): Flow<List<PokemonEntity>>

    // Same but filtered: matches any variant of the dex entry, returns base form
    @Query("""
        SELECT * FROM pokemon_species
        WHERE id IN (
            SELECT MIN(id) FROM pokemon_species
            WHERE dexNumber IN (
                SELECT DISTINCT dexNumber FROM pokemon_species
                WHERE dexNumber > 0
                  AND (nameEn LIKE '%' || :q || '%'
                   OR nameEn2 LIKE '%' || :q || '%'
                   OR type1 LIKE '%' || :q || '%'
                   OR type2 LIKE '%' || :q || '%')
            )
            GROUP BY dexNumber
        )
        ORDER BY dexNumber
    """)
    fun searchBaseFormsFlow(q: String): Flow<List<PokemonEntity>>

    // All variants (forms) for a dex number
    @Query("SELECT * FROM pokemon_species WHERE dexNumber = :dexNumber ORDER BY id")
    suspend fun getVariantsByDexNumber(dexNumber: Int): List<PokemonEntity>
}
