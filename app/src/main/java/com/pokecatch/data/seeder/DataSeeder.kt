package com.pokecatch.data.seeder

import android.content.Context
import com.pokecatch.data.db.PokemonDao
import com.pokecatch.data.model.PokemonEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pokemonDao: PokemonDao,
) {
    suspend fun seedIfNeeded() {
        if (pokemonDao.count() > 0) return

        val pokemonList = mutableListOf<PokemonEntity>()
        try {
            context.assets.open("pokemon.csv").bufferedReader().use { reader ->
                reader.readLine() // skip header
                reader.forEachLine { line ->
                    try {
                        val p = parseCsvLine(line)
                        if (p.size >= 23) {
                            pokemonList.add(
                                PokemonEntity(
                                    id           = p[0].toIntOrNull() ?: return@forEachLine,
                                    dexNumber    = p[1].toIntOrNull() ?: 0,
                                    slug         = p[2],
                                    nameEn       = p[3],
                                    nameEn2      = p[4],
                                    type1        = p[5],
                                    type2        = p[6],
                                    abundance    = p[7].toIntOrNull() ?: 1,
                                    catchable    = (p[8].toIntOrNull() ?: 0) != 0,
                                    description  = p[9],
                                    height       = p[10].toIntOrNull() ?: 0,
                                    weight       = p[11].toIntOrNull() ?: 0,
                                    baseHp       = p[12].toIntOrNull() ?: 0,
                                    baseAtk      = p[13].toIntOrNull() ?: 0,
                                    baseDef      = p[14].toIntOrNull() ?: 0,
                                    baseSatk     = p[15].toIntOrNull() ?: 0,
                                    baseSdef     = p[16].toIntOrNull() ?: 0,
                                    baseSpd      = p[17].toIntOrNull() ?: 0,
                                    isLegendary  = p[18].isNotEmpty(),
                                    isMythical   = p[19].isNotEmpty(),
                                    isUltraBeast = p[20].isNotEmpty(),
                                    genderRate   = p[21].toIntOrNull() ?: -1,
                                    hasGenderDiffs = p[22] == "1",
                                )
                            )
                        }
                    } catch (_: Exception) { /* skip malformed row */ }
                }
            }
        } catch (_: Exception) { return }

        if (pokemonList.isNotEmpty()) pokemonDao.insertAll(pokemonList)
    }

    /** RFC 4180-compliant CSV parser: handles quoted fields with internal commas. */
    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"'            -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> { result.add(current.toString()); current.clear() }
                else                 -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }
}
