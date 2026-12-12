package com.pokecatch.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pokecatch.data.model.SeenPokemon
import kotlinx.coroutines.flow.Flow

@Dao
interface SeenPokemonDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markSeen(sp: SeenPokemon)

    @Query("SELECT dexNumber FROM seen_pokemon")
    fun getSeenDexNumbersFlow(): Flow<List<Int>>
}
