package com.pokecatch.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pokecatch.ui.screens.catching.CatchScreen
import com.pokecatch.ui.screens.collection.CollectionScreen
import com.pokecatch.ui.screens.pokedex.PokedexDetailScreen
import com.pokecatch.ui.screens.pokedex.PokedexScreen
import com.pokecatch.ui.screens.settings.SettingsScreen
import androidx.navigation.NavType.Companion.LongType
import com.pokecatch.ui.screens.collection.CollectionDetailScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(initialSpeciesId: Int? = null) {
    val navController = rememberNavController()
    LaunchedEffect(initialSpeciesId) {
        if (initialSpeciesId != null) navController.navigate("catch/$initialSpeciesId")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PokéCatch") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = {
                        navController.navigate("settings") {
                            launchSingleTop = true
                        }
                    }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNav(navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "pokedex",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("pokedex") { PokedexScreen(onDexClick = { dexNumber -> navController.navigate("pokedex_detail/$dexNumber") }) }
            composable(
                route = "pokedex_detail/{dexNumber}",
                arguments = listOf(navArgument("dexNumber") { type = NavType.IntType })
            ) { backStackEntry ->
                PokedexDetailScreen(dexNumber = backStackEntry.arguments?.getInt("dexNumber") ?: return@composable)
            }
            composable("collection") {
                CollectionScreen(onItemClick = { uid -> navController.navigate("collection_detail/$uid") })
            }
            composable(
                route = "collection_detail/{uid}",
                arguments = listOf(navArgument("uid") { type = LongType })
            ) { backStackEntry ->
                CollectionDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = "catch/{speciesId}",
                arguments = listOf(navArgument("speciesId") { type = NavType.IntType })
            ) { backStackEntry ->
                CatchScreen(speciesId = backStackEntry.arguments?.getInt("speciesId") ?: return@composable)
            }
            composable("settings") {
                SettingsScreen(onGoHome = {
                    navController.navigate("pokedex") {
                        popUpTo("pokedex") { inclusive = false }
                        launchSingleTop = true
                    }
                })
            }
        }
    }
}

@Composable
fun BottomNav(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        BottomNavItem("pokedex", "Pokédex", Icons.Default.List),
        BottomNavItem("collection", "Collection", Icons.Default.Favorite),
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
