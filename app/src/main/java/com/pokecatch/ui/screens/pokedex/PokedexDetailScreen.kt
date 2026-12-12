package com.pokecatch.ui.screens.pokedex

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokecatch.data.model.PokemonEntity
import com.pokecatch.ui.components.TypeBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexDetailScreen(
    dexNumber: Int,
    vm: PokedexDetailViewModel = hiltViewModel(),
) {
    val variants by vm.variants.collectAsState()

    if (variants.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Only show tabs for caught variants — uncaught are hidden.
    val caughtVariants = variants.filter { it.isCaught }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    // Clamp selected tab if the list shrank.
    val safeTab = selectedTab.coerceIn(0, maxOf(0, caughtVariants.lastIndex))

    Column(Modifier.fillMaxSize()) {
        if (caughtVariants.size > 1) {
            ScrollableTabRow(selectedTabIndex = safeTab) {
                caughtVariants.forEachIndexed { index, variant ->
                    Tab(
                        selected = safeTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(variantTabLabel(variant.entity)) },
                    )
                }
            }
        }

        if (caughtVariants.isEmpty()) {
            // Nothing caught yet — show the base form in its obscured state.
            VariantDetail(variant = variants.first())
        } else {
            VariantDetail(variant = caughtVariants[safeTab])
        }
    }
}

/** Short label for each tab — strips the base name prefix when it's a form name. */
private fun variantTabLabel(v: PokemonEntity): String {
    // slug like "rattata-alola" → "Alola"; "rattata" → "Normal"
    val parts = v.slug.split("-")
    return if (parts.size > 1) parts.drop(1).joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }
    else "Base"
}

@Composable
private fun VariantDetail(variant: VariantDisplay) {
    val entity = variant.entity
    val caught = variant.isCaught

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Sprite — silhouette until this exact variant is caught
        AsyncImage(
            model = variant.spriteUrl,
            contentDescription = if (caught) entity.nameEn else "???",
            modifier = Modifier.size(160.dp),
            colorFilter = if (!caught) ColorFilter.tint(Color.Black) else null,
        )
        Spacer(Modifier.height(8.dp))

        // Name — ??? until caught
        Text(
            text = "#%03d  %s".format(entity.dexNumber, if (caught) entity.nameEn else "???"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        if (caught && entity.nameEn2.isNotEmpty()) {
            Text(entity.nameEn2, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(8.dp))

        if (caught) {
            // Types
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TypeBadge(entity.type1)
                if (entity.type2.isNotEmpty()) TypeBadge(entity.type2)
            }
            // Pokédex entry
            if (entity.description.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(entity.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(20.dp))
            // Physical
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                InfoChip("Height", "%.1f m".format(entity.height / 10f))
                InfoChip("Weight", "%.1f kg".format(entity.weight / 10f))
                InfoChip("Gender", when (entity.genderRate) { -1 -> "Genderless"; 0 -> "♂ only"; 8 -> "♀ only"; else -> "♂/♀" })
            }
            Spacer(Modifier.height(20.dp))
            // Stats
            Text("Base stats", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            StatRow("HP",    entity.baseHp,   Color(0xFFFF5959))
            StatRow("Atk",   entity.baseAtk,  Color(0xFFF5AC78))
            StatRow("Def",   entity.baseDef,  Color(0xFFFADE5B))
            StatRow("SpAtk", entity.baseSatk, Color(0xFF9DB7F5))
            StatRow("SpDef", entity.baseSdef, Color(0xFFA7DB8D))
            StatRow("Speed", entity.baseSpd,  Color(0xFFFA92B2))
            Spacer(Modifier.height(4.dp))
            val total = entity.baseHp + entity.baseAtk + entity.baseDef + entity.baseSatk + entity.baseSdef + entity.baseSpd
            Row(Modifier.fillMaxWidth()) {
                Text("Total", style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(60.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(total.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        } else {
            Spacer(Modifier.height(24.dp))
            Text(
                "Catch this Pokémon to reveal its details.",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatRow(label: String, value: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(60.dp),
        )
        Text(
            text = "%3d".format(value),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(32.dp),
        )
        LinearProgressIndicator(
            progress = { (value / 255f).coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f),
            color = color,
            trackColor = color.copy(alpha = 0.2f),
        )
    }
}

@Composable
private fun InfoChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
