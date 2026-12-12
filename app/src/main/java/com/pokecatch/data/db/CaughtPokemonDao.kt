package com.pokecatch.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.pokecatch.data.model.CaughtPokemon
import kotlinx.coroutines.flow.Flow

@Dao
interface CaughtPokemonDao {

    @Query("SELECT * FROM caught_pokemon ORDER BY caughtAt DESC")
    fun getAllFlow(): Flow<List<CaughtPokemon>>

    @Query("SELECT * FROM caught_pokemon ORDER BY caughtAt")
    suspend fun getAll(): List<CaughtPokemon>

    @Query("SELECT * FROM caught_pokemon WHERE uid = :uid")
    fun getByUid(uid: Long): Flow<CaughtPokemon?>

    @Insert
    suspend fun insert(c: CaughtPokemon): Long

    @Query("DELETE FROM caught_pokemon WHERE uid = :uid")
    suspend fun deleteById(uid: Long)

    @Query("UPDATE caught_pokemon SET isFavorite = :v WHERE uid = :uid")
    suspend fun setFavorite(uid: Long, v: Boolean)

    @Query("UPDATE caught_pokemon SET nickname = :name WHERE uid = :uid")
    suspend fun setNickname(uid: Long, name: String)

    @Query("SELECT DISTINCT dexNumber FROM caught_pokemon")
    fun getCaughtDexNumbersFlow(): Flow<List<Int>>

    @Query("SELECT DISTINCT speciesId FROM caught_pokemon")
    fun getCaughtSpeciesIdsFlow(): Flow<List<Int>>
}
