package com.pokecatch.ui.screens.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.ivPercent
import com.pokecatch.util.GenUtil

private enum class ViewMode { LIST, GRID }

private fun ivColour(pct: Float): Color = when {
    pct >= 93f -> Color(0xFF1565C0)
    pct >= 80f -> Color(0xFF2E7D32)
    pct >= 60f -> Color(0xFFF57F17)
    else       -> Color(0xFFC62828)
}

fun spriteUrl(c: CaughtPokemon) =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" +
    "${if (c.isShiny) "shiny/" else ""}${c.dexNumber}.png"

/* ── Gender icon ─────────────────────────────────────────────────────────── */

@Composable
fun GenderIcon(gender: String, modifier: Modifier = Modifier, size: Int = 14) {
    when (gender.lowercase()) {
        "male"       -> Icon(Icons.Default.Male,   "♂", modifier.size(size.dp), tint = Color(0xFF1565C0))
        "female"     -> Icon(Icons.Default.Female, "♀", modifier.size(size.dp), tint = Color(0xFFE91E63))
        else         -> Text("—", modifier, fontSize = size.sp,
                             color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/* ── Root screen ─────────────────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CollectionScreen(
    onItemClick: (Long) -> Unit = {},
    vm: CollectionViewModel = hiltViewModel(),
) {
    val collection by vm.collection.collectAsState()
    val filter     by vm.filter.collectAsState()
    var viewMode   by rememberSaveable { mutableStateOf(ViewMode.LIST) }
    var showSheet  by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(Modifier.fillMaxSize()) {
        /* ── Header ─────────────────────────────────────────────── */
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Collection · ${collection.size}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f))

            // Filter button with active-count badge
            BadgedBox(badge = {
                if (filter.activeCount > 0) Badge { Text(filter.activeCount.toString()) }
            }) {
                IconButton(onClick = { showSheet = true }) {
                    Icon(Icons.Default.FilterList, "Filter & sort")
                }
            }

            IconButton(onClick = { viewMode = if (viewMode == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST }) {
                Icon(
                    if (viewMode == ViewMode.LIST) Icons.Default.GridView else Icons.Default.ViewList,
                    "Toggle view",
                )
            }
        }

        // Active filter chips
        if (filter.activeCount > 0) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (filter.query.isNotEmpty())
                    item { ActiveChip("\"${filter.query}\"") { vm.updateFilter { copy(query = "") } } }
                if (filter.gender != GenderFilter.ALL)
                    item { ActiveChip(filter.gender.label) { vm.updateFilter { copy(gender = GenderFilter.ALL) } } }
                if (filter.gens.isNotEmpty())
                    item { ActiveChip("Gen ${filter.gens.sorted().joinToString(",") { GenUtil.GEN_LABELS[it]?.substringBefore(" ·") ?: "?" }}") { vm.updateFilter { copy(gens = emptySet()) } } }
                if (filter.shinyOnly)
                    item { ActiveChip("✨ Shiny") { vm.updateFilter { copy(shinyOnly = false) } } }
                if (filter.favOnly)
                    item { ActiveChip("⭐ Fav") { vm.updateFilter { copy(favOnly = false) } } }
                if (filter.minIvPct > 0f)
                    item { ActiveChip("IV ≥${filter.minIvPct.toInt()}%") { vm.updateFilter { copy(minIvPct = 0f) } } }
                if (filter.sort != CollectionSort.DATE_DESC)
                    item { ActiveChip("Sort: ${filter.sort.label}") { vm.updateFilter { copy(sort = CollectionSort.DATE_DESC) } } }
                item { ActiveChip("Clear all", accent = true) { vm.resetFilter() } }
            }
            Spacer(Modifier.height(4.dp))
        }

        HorizontalDivider()

        /* ── Content ─────────────────────────────────────────────── */
        if (collection.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (filter.activeCount > 0) "No Pokémon match these filters."
                    else "Your collection is empty.\nGo catch some Pokémon!",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else when (viewMode) {
            ViewMode.LIST -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(collection, key = { it.uid }) { pokemon ->
                    ListItem(pokemon = pokemon, onClick = { onItemClick(pokemon.uid) })
                }
            }
            ViewMode.GRID -> LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(collection, key = { it.uid }) { pokemon ->
                    GridCell(pokemon = pokemon, onClick = { onItemClick(pokemon.uid) })
                }
            }
        }
    }

    /* ── Filter / sort bottom sheet ──────────────────────────────── */
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            FilterSheet(filter = filter, onUpdate = vm::updateFilter, onReset = vm::resetFilter)
        }
    }
}

/* ── Active filter chip ──────────────────────────────────────────────────── */

@Composable
private fun ActiveChip(label: String, accent: Boolean = false, onRemove: () -> Unit) {
    FilterChip(
        selected = true,
        onClick = onRemove,
        label = { Text(label, fontSize = 12.sp) },
        trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(14.dp)) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (accent) MaterialTheme.colorScheme.errorContainer
                                     else MaterialTheme.colorScheme.secondaryContainer,
        ),
    )
}

/* ── Filter bottom sheet content ─────────────────────────────────────────── */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    filter: CollectionFilter,
    onUpdate: (CollectionFilter.() -> CollectionFilter) -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Filter & Sort", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // Search
        OutlinedTextField(
            value = filter.query,
            onValueChange = { onUpdate { copy(query = it) } },
            label = { Text("Search name or nickname") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        // Sort
        SheetSection("Sort") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CollectionSort.entries.forEach { sort ->
                    FilterChip(
                        selected = filter.sort == sort,
                        onClick = { onUpdate { copy(sort = sort) } },
                        label = { Text(sort.label, fontSize = 12.sp) },
                    )
                }
            }
        }

        // Gender
        SheetSection("Gender") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GenderFilter.entries.forEach { g ->
                    FilterChip(
                        selected = filter.gender == g,
                        onClick = { onUpdate { copy(gender = g) } },
                        label = { Text(g.label) },
                    )
                }
            }
        }

        // Generation
        SheetSection("Generation") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..9).forEach { gen ->
                    val label = GenUtil.GEN_LABELS[gen]?.substringBefore(" ·") ?: "Gen $gen"
                    FilterChip(
                        selected = gen in filter.gens,
                        onClick = {
                            onUpdate {
                                copy(gens = if (gen in gens) gens - gen else gens + gen)
                            }
                        },
                        label = { Text(label, fontSize = 12.sp) },
                    )
                }
            }
        }

        // Min IV%
        SheetSection("Min IV% — ${filter.minIvPct.toInt()}%") {
            Slider(
                value = filter.minIvPct,
                onValueChange = { onUpdate { copy(minIvPct = it) } },
                valueRange = 0f..100f,
                steps = 19,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Toggles
        SheetSection("") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ToggleRow("✨ Shiny only", filter.shinyOnly) { onUpdate { copy(shinyOnly = it) } }
                ToggleRow("⭐ Favourites only", filter.favOnly) { onUpdate { copy(favOnly = it) } }
            }
        }
    }
}

@Composable
private fun SheetSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title.isNotEmpty()) Text(title, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

/* ── List item ───────────────────────────────────────────────────────────── */

@Composable
private fun ListItem(pokemon: CaughtPokemon, onClick: () -> Unit) {
    val ivPct = pokemon.ivPercent
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(68.dp)) {
                AsyncImage(spriteUrl(pokemon), pokemon.nameEn, Modifier.fillMaxSize())
                if (pokemon.isShiny) Text("✨", Modifier.align(Alignment.TopEnd), fontSize = 10.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (pokemon.nickname.isNotEmpty()) pokemon.nickname else pokemon.nameEn,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    GenderIcon(pokemon.gender, size = 14)
                }
                if (pokemon.nickname.isNotEmpty()) {
                    Text(pokemon.nameEn, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    "#%03d  Lv.%d".format(pokemon.dexNumber, pokemon.level),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("IV %.1f%%".format(ivPct),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ivColour(ivPct))
            }
        }
    }
}

/* ── Grid cell ───────────────────────────────────────────────────────────── */

@Composable
private fun GridCell(pokemon: CaughtPokemon, onClick: () -> Unit) {
    val border = when {
        pokemon.isShiny    -> Color(0xFFFFD700)
        pokemon.isFavorite -> Color(0xFFF48FB1)
        else               -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.5.dp, border, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(spriteUrl(pokemon), pokemon.nameEn,
            Modifier.fillMaxSize().padding(2.dp))
        if (pokemon.isShiny)
            Text("✨", Modifier.align(Alignment.TopStart).padding(1.dp), fontSize = 8.sp)
        // Gender dot bottom-right
        Box(Modifier.align(Alignment.BottomEnd).padding(2.dp)) {
            GenderIcon(pokemon.gender, size = 10)
        }
    }
}
