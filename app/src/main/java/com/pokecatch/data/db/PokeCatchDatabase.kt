package com.pokecatch.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.model.SeenPokemon

@Database(
    entities = [PokemonEntity::class, CaughtPokemon::class, SeenPokemon::class],
    version = 2,
)
abstract class PokeCatchDatabase : RoomDatabase() {
    abstract fun pokemonDao(): PokemonDao
    abstract fun caughtPokemonDao(): CaughtPokemonDao
    abstract fun seenPokemonDao(): SeenPokemonDao

    companion object {
        fun build(context: Context): PokeCatchDatabase =
            Room.databaseBuilder(context, PokeCatchDatabase::class.java, "pokecatch.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
