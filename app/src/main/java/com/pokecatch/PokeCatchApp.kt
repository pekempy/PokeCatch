package com.pokecatch

import android.app.Application
import androidx.work.Configuration
import com.pokecatch.data.seeder.DataSeeder
import com.pokecatch.worker.SpawnWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.hilt.work.HiltWorkerFactory

@HiltAndroidApp
class PokeCatchApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var dataSeeder: DataSeeder

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            dataSeeder.seedIfNeeded()
        }
        // Kick off the spawn chain if not already running.
        // KEEP = no-op if a spawn is already pending or running.
        SpawnWorker.scheduleNext(this)
    }
}
