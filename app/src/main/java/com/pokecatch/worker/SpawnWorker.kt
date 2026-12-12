package com.pokecatch.worker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.engine.IvGenerator
import com.pokecatch.engine.SpawnEngine
import com.pokecatch.notification.NotificationHelper
import com.pokecatch.ui.screens.settings.SettingsViewModel.Companion.SPAWN_END_HOUR
import com.pokecatch.ui.screens.settings.SettingsViewModel.Companion.SPAWN_START_HOUR
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@HiltWorker
class SpawnWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters,
    private val spawnEngine: SpawnEngine,
    private val notifHelper: NotificationHelper,
    private val dataStore: DataStore<Preferences>,
    private val repo: PokemonRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs     = dataStore.data.first()
        val startHour = prefs[SPAWN_START_HOUR] ?: 7
        val endHour   = prefs[SPAWN_END_HOUR]   ?: 22
        val hour      = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        if (hour in startHour until endHour) {
            try {
                notifHelper.createChannel()
                val species = spawnEngine.spawnRandom()
                val shiny   = IvGenerator.isShiny()
                notifHelper.notifySpawn(species.id, species.nameEn, shiny)
                repo.markSeen(species.dexNumber)
            } catch (_: Exception) { /* DB not seeded yet — still reschedule */ }
        }

        scheduleNext(appContext)
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "pokecatch_spawn"

        fun randomDelayMinutes(): Long = Random.nextLong(15, 181)

        fun scheduleNext(
            context: Context,
            delayMinutes: Long = randomDelayMinutes(),
            policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP,
        ) {
            val request = OneTimeWorkRequestBuilder<SpawnWorker>()
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .addTag("spawn")
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
        }
    }
}
