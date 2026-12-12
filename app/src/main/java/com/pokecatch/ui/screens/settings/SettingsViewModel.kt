package com.pokecatch.ui.screens.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingWorkPolicy
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.util.GenUtil
import com.pokecatch.util.KeystoreUtil
import android.util.Base64
import com.pokecatch.worker.SpawnWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

data class ImportResult(val imported: Int, val invalid: Int)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val workManager: androidx.work.WorkManager,
    private val repo: PokemonRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    companion object {
        val SPAWN_START_HOUR = intPreferencesKey("spawn_start_hour")
        val SPAWN_END_HOUR   = intPreferencesKey("spawn_end_hour")
        val ENABLED_GENS     = stringSetPreferencesKey("enabled_gens")

        fun catchDataString(c: CaughtPokemon) =
            "${c.speciesId}|${c.dexNumber}|${c.nameEn}|${c.caughtAt}|" +
            "${c.ivHp}|${c.ivAtk}|${c.ivDef}|${c.ivSatk}|${c.ivSdef}|${c.ivSpd}|" +
            "${c.isShiny}|${c.gender}"
    }

    val startHour: StateFlow<Int> = dataStore.data.map { it[SPAWN_START_HOUR] ?: 7 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 7)

    val endHour: StateFlow<Int> = dataStore.data.map { it[SPAWN_END_HOUR] ?: 22 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 22)

    val enabledGens: StateFlow<Set<String>> = dataStore.data
        .map { it[ENABLED_GENS] ?: GenUtil.defaultEnabledGens() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GenUtil.defaultEnabledGens())

    private val _importResult = MutableStateFlow<ImportResult?>(null)
    val importResult: StateFlow<ImportResult?> = _importResult

    fun setStartHour(h: Int) = savePref(SPAWN_START_HOUR, h)
    fun setEndHour(h: Int)   = savePref(SPAWN_END_HOUR, h)

    fun toggleGen(gen: Int) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                val current = prefs[ENABLED_GENS] ?: GenUtil.defaultEnabledGens()
                val updated = if (gen.toString() in current) current - gen.toString()
                              else current + gen.toString()
                prefs.toMutablePreferences().apply { this[ENABLED_GENS] = updated }
            }
        }
    }

    private fun savePref(key: Preferences.Key<Int>, value: Int) {
        viewModelScope.launch {
            dataStore.updateData { it.toMutablePreferences().apply { this[key] = value } }
            SpawnWorker.scheduleNext(context, 15L, ExistingWorkPolicy.REPLACE)
        }
    }

    fun clearImportResult() { _importResult.value = null }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val caught = repo.getAllCaught()
        val arr = JSONArray()
        for (c in caught) {
            arr.put(JSONObject().apply {
                put("speciesId",  c.speciesId)
                put("dexNumber",  c.dexNumber)
                put("nameEn",     c.nameEn)
                put("level",      c.level)
                put("xp",         c.xp)
                put("ivHp",       c.ivHp)
                put("ivAtk",      c.ivAtk)
                put("ivDef",      c.ivDef)
                put("ivSatk",     c.ivSatk)
                put("ivSdef",     c.ivSdef)
                put("ivSpd",      c.ivSpd)
                put("isShiny",    c.isShiny)
                put("gender",     c.gender)
                put("nickname",   c.nickname)
                put("caughtAt",   c.caughtAt)
                put("isFavorite", c.isFavorite)
                val dataStr = catchDataString(c)
                val sig = KeystoreUtil.sign(dataStr)
                put("signature", Base64.encodeToString(sig, Base64.NO_WRAP))
            })
        }
        JSONObject().apply {
            put("version",         2)
            put("exportedAt",      System.currentTimeMillis())
            put("devicePublicKey", KeystoreUtil.publicKeyB64())
            put("pokemon",         arr)
        }.toString(2)
    }

    fun importFromJson(json: String) {
        viewModelScope.launch(Dispatchers.IO) {
            var imported = 0; var invalid = 0
            try {
                val root = JSONObject(json)
                val pubKeyBytes = Base64.decode(
                    root.getString("devicePublicKey"), Base64.NO_WRAP)
                val arr = root.getJSONArray("pokemon")
                repeat(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    val c = CaughtPokemon(
                        uid        = 0,
                        speciesId  = o.getInt("speciesId"),
                        dexNumber  = o.getInt("dexNumber"),
                        nameEn     = o.getString("nameEn"),
                        level      = o.optInt("level", 1),
                        xp         = o.optInt("xp", 0),
                        ivHp       = o.getInt("ivHp"),
                        ivAtk      = o.getInt("ivAtk"),
                        ivDef      = o.getInt("ivDef"),
                        ivSatk     = o.getInt("ivSatk"),
                        ivSdef     = o.getInt("ivSdef"),
                        ivSpd      = o.getInt("ivSpd"),
                        isShiny    = o.getBoolean("isShiny"),
                        gender     = o.getString("gender"),
                        nickname   = o.optString("nickname", ""),
                        caughtAt   = o.getLong("caughtAt"),
                        isFavorite = o.optBoolean("isFavorite", false),
                    )
                    val sigBytes = Base64.decode(o.getString("signature"), Base64.NO_WRAP)
                    if (KeystoreUtil.verify(catchDataString(c), sigBytes, pubKeyBytes)) {
                        repo.insertCaughtRaw(c); imported++
                    } else invalid++
                }
            } catch (_: Exception) { invalid++ }
            _importResult.value = ImportResult(imported, invalid)
        }
    }

}
