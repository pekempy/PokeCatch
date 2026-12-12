package com.pokecatch.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.pokecatch.data.db.PokeCatchDatabase
import com.pokecatch.data.db.PokemonDao
import com.pokecatch.data.db.CaughtPokemonDao
import com.pokecatch.data.db.SeenPokemonDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.work.WorkManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): PokeCatchDatabase {
        return PokeCatchDatabase.build(ctx)
    }
    
    @Provides
    fun providePokemonDao(db: PokeCatchDatabase): PokemonDao {
        return db.pokemonDao()
    }
    
    @Provides
    fun provideCaughtDao(db: PokeCatchDatabase): CaughtPokemonDao {
        return db.caughtPokemonDao()
    }

    @Provides
    fun provideSeenDao(db: PokeCatchDatabase): SeenPokemonDao = db.seenPokemonDao()
    
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { ctx.preferencesDataStoreFile("settings") }
        )
    }

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext ctx: Context): WorkManager {
        return WorkManager.getInstance(ctx)
    }
}
