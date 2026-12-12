package com.pokecatch.ui.screens.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.ivPercent
import com.pokecatch.data.repository.PokemonRepository
import com.pokecatch.util.GenUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/* ── Filter / sort model ─────────────────────────────────────────────────── */

enum class GenderFilter(val label: String) { ALL("All"), MALE("♂"), FEMALE("♀"), GENDERLESS("—") }

enum class CollectionSort(val label: String) {
    DATE_DESC("Newest"),  DATE_ASC("Oldest"),
    NAME_AZ("Name A→Z"), NAME_ZA("Name Z→A"),
    DEX("Dex #"),
    IV_DESC("IV% ↓"),    IV_ASC("IV% ↑"),
    LEVEL_DESC("Lv ↓"),  LEVEL_ASC("Lv ↑"),
}

data class CollectionFilter(
    val query: String        = "",
    val gender: GenderFilter = GenderFilter.ALL,
    val gens: Set<Int>       = emptySet(),   // empty = all
    val shinyOnly: Boolean   = false,
    val favOnly: Boolean     = false,
    val minIvPct: Float      = 0f,
    val sort: CollectionSort = CollectionSort.DATE_DESC,
) {
    val activeCount: Int get() = listOf(
        query.isNotEmpty(), gender != GenderFilter.ALL,
        gens.isNotEmpty(), shinyOnly, favOnly, minIvPct > 0f,
        sort != CollectionSort.DATE_DESC,
    ).count { it }
}

/* ── ViewModel ───────────────────────────────────────────────────────────── */

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val repo: PokemonRepository,
) : ViewModel() {

    val filter = MutableStateFlow(CollectionFilter())

    val collection: StateFlow<List<CaughtPokemon>> = combine(
        repo.caughtCollection(),
        filter,
    ) { all, f ->
        all
            .filter { c ->
                (f.query.isEmpty() ||
                    c.nameEn.contains(f.query, ignoreCase = true) ||
                    c.nickname.contains(f.query, ignoreCase = true))
                && (f.gender == GenderFilter.ALL ||
                    c.gender.equals(f.gender.name.lowercase().replaceFirstChar(Char::uppercase), ignoreCase = true))
                && (f.gens.isEmpty() || GenUtil.genOf(c.dexNumber) in f.gens)
                && (!f.shinyOnly || c.isShiny)
                && (!f.favOnly   || c.isFavorite)
                && (c.ivPercent >= f.minIvPct)
            }
            .sortedWith(sortComparator(f.sort))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateFilter(update: CollectionFilter.() -> CollectionFilter) {
        filter.value = filter.value.update()
    }

    fun resetFilter() { filter.value = CollectionFilter() }

    fun release(uid: Long)                       = viewModelScope.launch { repo.releasePokemon(uid) }
    fun toggleFavorite(uid: Long, current: Boolean) = viewModelScope.launch { repo.toggleFavorite(uid, current) }
    fun setNickname(uid: Long, name: String)     = viewModelScope.launch { repo.setNickname(uid, name) }
}

private fun ivSum(c: CaughtPokemon) = c.ivHp + c.ivAtk + c.ivDef + c.ivSatk + c.ivSdef + c.ivSpd
private fun displayName(c: CaughtPokemon) = (if (c.nickname.isNotEmpty()) c.nickname else c.nameEn).lowercase()

private fun sortComparator(sort: CollectionSort): Comparator<CaughtPokemon> = when (sort) {
    CollectionSort.DATE_DESC   -> compareByDescending { it.caughtAt }
    CollectionSort.DATE_ASC    -> compareBy { it.caughtAt }
    CollectionSort.NAME_AZ     -> compareBy { displayName(it) }
    CollectionSort.NAME_ZA     -> compareByDescending { displayName(it) }
    CollectionSort.DEX         -> compareBy { it.dexNumber }
    CollectionSort.IV_DESC     -> compareByDescending { ivSum(it) }
    CollectionSort.IV_ASC      -> compareBy { ivSum(it) }
    CollectionSort.LEVEL_DESC  -> compareByDescending { it.level }
    CollectionSort.LEVEL_ASC   -> compareBy { it.level }
}
