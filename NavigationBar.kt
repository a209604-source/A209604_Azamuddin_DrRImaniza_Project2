package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// ─────────────────────────────────────────────
// ROUTES
// ─────────────────────────────────────────────
object Routes {
    const val EXPLORE         = "explore"
    const val FAVOURITE       = "favourite"
    const val PROFILE         = "profile"
    const val SETTINGS        = "settings"
    const val BOOK_FORM       = "book_form"
    const val BOOKING_PREVIEW = "booking_preview"
    const val TRIP_CONFIRMED  = "trip_confirmed"
    const val HISTORY         = "history"
    const val PARKING         = "parking"
    const val COMMUNITY = "community"
    const val WEATHER = "weather"
}

// ─────────────────────────────────────────────
// NAVIGATION HOST
// ─────────────────────────────────────────────
@Composable
fun AppNavigation(viewModel: AppViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.EXPLORE) {
        composable(Routes.EXPLORE) {
            ExploreScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.FAVOURITE) {
            FavouriteScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.BOOK_FORM) {
            BookFormScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.BOOKING_PREVIEW) {
            BookingPreviewScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.TRIP_CONFIRMED) {
            TripConfirmedScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.HISTORY) {
            HistoryScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.PARKING) {
            ParkingScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.WEATHER) {
            WeatherScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.COMMUNITY) {
            CommunityScreen(navController = navController, viewModel = viewModel)
        }
    }
}

// ─────────────────────────────────────────────
// SHARED BOTTOM NAV BAR
// ─────────────────────────────────────────────
@Composable
fun AppBottomBar(navController: NavController, isDarkMode: Boolean) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar(
        containerColor = if (isDarkMode) Color(0xFF121212) else Color(0xFFF8F9FA)
    ) {
        NavigationBarItem(
            selected = currentRoute == Routes.EXPLORE,
            onClick = {
                navController.navigate(Routes.EXPLORE) {
                    popUpTo(Routes.EXPLORE) { inclusive = true }
                }
            },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Explore") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.FAVOURITE,
            onClick = { navController.navigate(Routes.FAVOURITE) },
            icon = { Icon(Icons.Default.Favorite, null) },
            label = { Text("Favourite") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.PROFILE,
            onClick = { navController.navigate(Routes.PROFILE) },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}
