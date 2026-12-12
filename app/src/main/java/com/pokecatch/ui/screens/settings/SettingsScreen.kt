package com.pokecatch.ui.screens.settings

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pokecatch.util.GenUtil
import kotlinx.coroutines.launch

/* ── Root: local NavHost ───────────────────────────────────────────────── */

@Composable
fun SettingsScreen(onGoHome: () -> Unit = {}, vm: SettingsViewModel = hiltViewModel()) {
    val localNav = rememberNavController()
    NavHost(localNav, startDestination = "home") {
        composable("home")        { SettingsHome(onNav = localNav::navigate) }
        composable("spawn")       { SpawnSettingsScreen(vm) }
        composable("collection")  { CollectionSettingsScreen(vm) }
        composable("generations") { GenerationsSettingsScreen(vm) }
    }
}

/* ── Home: category list ───────────────────────────────────────────────── */

@Composable
private fun SettingsHome(onNav: (String) -> Unit) {
    val context = LocalContext.current
    val version = remember {
        try { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?" }
        catch (_: Exception) { "?" }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp))

        SettingsRow(Icons.Default.Schedule,     "Spawn window", "Earliest/latest hours") { onNav("spawn") }
        SettingsRow(Icons.Default.ImportExport, "Collection",   "Export & import JSON")  { onNav("collection") }
        SettingsRow(Icons.Default.FilterList,   "Generations",  "Enable/disable gens")   { onNav("generations") }

        Spacer(Modifier.weight(1f))
        Text("v$version", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/* ── Spawn window sub-screen ───────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpawnSettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    val startHour by vm.startHour.collectAsState()
    val endHour   by vm.endHour.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Spawn window", style = MaterialTheme.typography.headlineSmall)


        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Earliest", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                HourDropdown(startHour, 0 until endHour, vm::setStartHour)
            }
            Column(Modifier.weight(1f)) {
                Text("Latest", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                HourDropdown(endHour, (startHour + 1)..23, vm::setEndHour)
            }
        }

        Text("Spawns between %02d:00 and %02d:00".format(startHour, endHour),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

    }   // Column
}       // SpawnSettingsScreen

/* ── Collection sub-screen ─────────────────────────────────────────────── */

@Composable
fun CollectionSettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    val importResult by vm.importResult.collectAsState()
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val json = vm.exportJson()
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val json = context.contentResolver.openInputStream(uri)
            ?.bufferedReader()?.readText() ?: return@rememberLauncherForActivityResult
        vm.importFromJson(json)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Collection", style = MaterialTheme.typography.headlineSmall)


        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    exportLauncher.launch("pokecatch-collection-${System.currentTimeMillis()}.json")
                },
                modifier = Modifier.weight(1f),
            ) { Text("Export JSON") }

            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.weight(1f),
            ) { Text("Import JSON") }
        }
    }

    importResult?.let { result ->
        AlertDialog(
            onDismissRequest = vm::clearImportResult,
            title = { Text("Import complete") },
            text = {
                Text("✅ ${result.imported} Pokémon imported.\n" +
                     if (result.invalid > 0)
                         "⚠️ ${result.invalid} entries had invalid signatures and were rejected."
                     else "All entries verified successfully.")
            },
            confirmButton = {
                TextButton(onClick = vm::clearImportResult) { Text("OK") }
            },
        )
    }
}

/* ── Generations sub-screen ─────────────────────────────────────────────── */

@Composable
fun GenerationsSettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    val enabledGens by vm.enabledGens.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Generations", style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp))
        Text(
            "Disabled generations are hidden from the Pokédex and excluded from random spawns.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        (1..9).forEach { gen ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    GenUtil.GEN_LABELS[gen] ?: "Gen $gen",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = gen.toString() in enabledGens,
                    onCheckedChange = { vm.toggleGen(gen) },
                )
            }
            if (gen < 9) HorizontalDivider()
        }
    }
}

/* ── Shared: HourDropdown ───────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HourDropdown(selected: Int, range: IntRange, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        TextField(
            value = "%02d:00".format(selected),
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            range.forEach { hour ->
                DropdownMenuItem(
                    text = { Text("%02d:00".format(hour)) },
                    onClick = { onSelect(hour); expanded = false },
                )
            }
        }
    }
}
