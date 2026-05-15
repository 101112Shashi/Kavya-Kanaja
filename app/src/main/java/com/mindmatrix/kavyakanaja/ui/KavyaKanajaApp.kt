package com.mindmatrix.kavyakanaja.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.kavyakanaja.data.PoemRepository
import com.mindmatrix.kavyakanaja.ui.screens.*

sealed class Screen(val route: String, val title: String) {
    object PoemOfTheDay : Screen("poem_of_day", "ಇಂದಿನ ಕವನ")
    object PoetsCorner : Screen("poets_corner", "ಕವಿಗಳ ಮೂಲೆ")
    object AllPoems : Screen("all_poems", "ಎಲ್ಲಾ ಕವನಗಳು")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KavyaKanajaApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = remember { PoemRepository(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                    val title = when (currentRoute) {
                        Screen.PoemOfTheDay.route -> Screen.PoemOfTheDay.title
                        Screen.PoetsCorner.route -> Screen.PoetsCorner.title
                        Screen.AllPoems.route -> Screen.AllPoems.title
                        else -> "ಕವ್ಯ-ಕನಜ"
                    }
                    Text(title)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Poem of Day") },
                    label = { Text("ಇಂದು") },
                    selected = currentRoute == Screen.PoemOfTheDay.route,
                    onClick = {
                        navController.navigate(Screen.PoemOfTheDay.route) {
                            popUpTo(Screen.PoemOfTheDay.route) { inclusive = true }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Poets") },
                    label = { Text("ಕವಿಗಳು") },
                    selected = currentRoute == Screen.PoetsCorner.route,
                    onClick = {
                        navController.navigate(Screen.PoetsCorner.route) {
                            popUpTo(Screen.PoemOfTheDay.route)
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "All Poems") },
                    label = { Text("ಕವನಗಳು") },
                    selected = currentRoute == Screen.AllPoems.route,
                    onClick = {
                        navController.navigate(Screen.AllPoems.route) {
                            popUpTo(Screen.PoemOfTheDay.route)
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.PoemOfTheDay.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.PoemOfTheDay.route) {
                PoemOfTheDayScreen(repository = repository)
            }
            composable(Screen.PoetsCorner.route) {
                PoetsCornerScreen(repository = repository)
            }
            composable(Screen.AllPoems.route) {
                AllPoemsScreen(repository = repository)
            }
        }
    }
}
