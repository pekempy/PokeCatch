package com.pokecatch.ui.screens.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokecatch.data.model.CaughtPokemon
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.data.model.ivPercent
import com.pokecatch.ui.components.TypeBadge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import com.pokecatch.ui.screens.pokedex.VariantDisplay

/** Sprite URL — shiny path when isShiny, otherwise normal. */
fun catchSpriteUrl(dexNumber: Int, isShiny: Boolean) =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" +
    "${if (isShiny) "shiny/" else ""}$dexNumber.png"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(
    onBack: () -> Unit,
    vm: CollectionDetailViewModel = hiltViewModel(),
) {
    val caught by vm.caught.collectAsState()
    val variants by vm.variants.collectAsState()

    var showNicknameDialog by remember { mutableStateOf(false) }
    var showReleaseConfirm by remember { mutableStateOf(false) }

    val c = caught
    if (c == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        /* ── Personal header card ──────────────────────────────────── */
        Card(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(4.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Sprite (shiny if shiny)
                    Box {
                        AsyncImage(
                            model = catchSpriteUrl(c.dexNumber, c.isShiny),
                            contentDescription = c.nameEn,
                            modifier = Modifier.size(100.dp),
                        )
                        if (c.isShiny) Text("✨", Modifier.align(Alignment.TopEnd), fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        // Display name
                        Text(
                            if (c.nickname.isNotEmpty()) c.nickname else c.nameEn,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (c.nickname.isNotEmpty()) {
                            Text(c.nameEn, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                        }
                        Text(
                            "#%03d  Lv.%d  %s".format(c.dexNumber, c.level, c.gender),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        // IV% badge
                        val ivPct = c.ivPercent
                        Text(
                            "IV %.1f%%".format(ivPct),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = ivColourFor(ivPct),
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Caught date
                val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                    .format(Date(c.caughtAt))
                Text("Caught $date", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))

                Spacer(Modifier.height(12.dp))

                // Individual IVs
                IvGrid(c)

                Spacer(Modifier.height(16.dp))

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Favourite
                    IconButton(onClick = vm::toggleFavorite) {
                        Icon(
                            if (c.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favourite",
                            tint = if (c.isFavorite) Color(0xFFFFD700) else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    // Nickname
                    OutlinedButton(onClick = { showNicknameDialog = true }) {
                        Icon(Icons.Default.Edit, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rename")
                    }
                    Spacer(Modifier.weight(1f))
                    // Release
                    Button(
                        onClick = { showReleaseConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Release")
                    }
                }
            }
        }

        /* ── Species section (variants) ───────────────────────────── */
        if (variants.isNotEmpty()) {
            HorizontalDivider(Modifier.padding(horizontal = 12.dp))
            Spacer(Modifier.height(4.dp))
            Text("Pokédex entry", style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            VariantSection(variants = variants, caughtSpeciesId = c.speciesId)
        }

        Spacer(Modifier.height(16.dp))
    }

    // Nickname dialog
    if (showNicknameDialog) {
        var text by remember { mutableStateOf(c.nickname) }
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(text, { text = it }, label = { Text("Nickname") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = { vm.setNickname(text.trim()); showNicknameDialog = false }) {
                    Text("Save")
                }
            },
            dismissButton = { TextButton(onClick = { showNicknameDialog = false }) { Text("Cancel") } },
        )
    }

    // Release confirm
    if (showReleaseConfirm) {
        AlertDialog(
            onDismissRequest = { showReleaseConfirm = false },
            title = { Text("Release ${c.nameEn}?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.release(onBack) }) {
                    Text("Release", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showReleaseConfirm = false }) { Text("Cancel") } },
        )
    }
}

/* ── IV grid ─────────────────────────────────────────────────────────────── */

@Composable
private fun IvGrid(c: CaughtPokemon) {
    val stats = listOf(
        "HP" to c.ivHp, "Atk" to c.ivAtk, "Def" to c.ivDef,
        "SpA" to c.ivSatk, "SpD" to c.ivSdef, "Spe" to c.ivSpd,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.forEach { (label, value) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                Text(value.toString(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold,
                    color = if (value == 31) Color(0xFF1565C0) else if (value == 0) Color(0xFFC62828)
                            else MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

/* ── Variant species tabs ────────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VariantSection(variants: List<VariantDisplay>, caughtSpeciesId: Int) {
    // Only show tabs for caught variants — mirrors PokedexDetailScreen behaviour
    val caughtVariants = variants.filter { it.isCaught }
    // Default to the tab matching the specific caught form; fall back to 0
    val startTab = caughtVariants.indexOfFirst { it.entity.id == caughtSpeciesId }.coerceAtLeast(0)
    var selectedTab by rememberSaveable { mutableIntStateOf(startTab) }
    val safeTab = selectedTab.coerceIn(0, maxOf(0, caughtVariants.lastIndex))

    if (caughtVariants.size > 1) {
        ScrollableTabRow(selectedTabIndex = safeTab) {
            caughtVariants.forEachIndexed { i, v ->
                Tab(
                    selected = safeTab == i,
                    onClick = { selectedTab = i },
                    text = { Text(variantLabel(v.entity.slug)) },
                )
            }
        }
    }

    if (caughtVariants.isEmpty()) {
        // No variant of this species caught yet — show base form obscured
        variants.firstOrNull()?.let { SpeciesDetail(it, fullyRevealed = false) }
    } else {
        caughtVariants.getOrNull(safeTab)?.let { SpeciesDetail(it, fullyRevealed = true) }
    }
}

@Composable
private fun SpeciesDetail(v: VariantDisplay, fullyRevealed: Boolean = true) {
    val e = v.entity
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AsyncImage(
            model = v.spriteUrl,
            contentDescription = if (fullyRevealed) e.nameEn else "???",
            modifier = Modifier.size(120.dp).align(Alignment.CenterHorizontally),
            colorFilter = if (!fullyRevealed) ColorFilter.tint(Color.Black) else null,
        )
        Text(
            "#%03d  %s".format(e.dexNumber, if (fullyRevealed) e.nameEn else "???"),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
        )
        if (fullyRevealed) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TypeBadge(e.type1)
                if (e.type2.isNotEmpty()) TypeBadge(e.type2)
            }
            if (e.description.isNotEmpty()) {
                Text(e.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Text("Base stats", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            listOf(
                "HP" to e.baseHp   to Color(0xFFFF5959),
                "Atk" to e.baseAtk to Color(0xFFF5AC78),
                "Def" to e.baseDef to Color(0xFFFADE5B),
                "SpAtk" to e.baseSatk to Color(0xFF9DB7F5),
                "SpDef" to e.baseSdef to Color(0xFFA7DB8D),
                "Speed" to e.baseSpd  to Color(0xFFFA92B2),
            ).forEach { (labelVal, colour) ->
                val (label, value) = labelVal
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(label, Modifier.width(52.dp), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("%3d".format(value), Modifier.width(28.dp),
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                    LinearProgressIndicator(
                        progress = { (value / 255f).coerceIn(0f, 1f) },
                        modifier = Modifier.weight(1f), color = colour,
                        trackColor = colour.copy(alpha = 0.2f),
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                InfoPill("Height", "%.1f m".format(e.height / 10f))
                InfoPill("Weight", "%.1f kg".format(e.weight / 10f))
            }
        } else {
            Text(
                "Catch this form to reveal its details.",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun variantLabel(slug: String): String {
    val parts = slug.split("-")
    return if (parts.size > 1) parts.drop(1).joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }
    else "Base"
}

private fun ivColourFor(pct: Float) = when {
    pct >= 93f -> Color(0xFF1565C0)
    pct >= 80f -> Color(0xFF2E7D32)
    pct >= 60f -> Color(0xFFF57F17)
    else       -> Color(0xFFC62828)
}
