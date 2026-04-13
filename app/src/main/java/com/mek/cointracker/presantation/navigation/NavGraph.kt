package com.mek.cointracker.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.mek.cointracker.presentation.auth.LoginScreen
import com.mek.cointracker.presentation.auth.RegisterScreen
import com.mek.cointracker.presentation.coin_list.CoinListScreen
import com.mek.cointracker.presentation.popular.PopularScreen
import com.mek.cointracker.presentation.profile.ProfileScreen
import com.mek.cointracker.presentation.watchlist.WatchlistScreen
import com.mek.cointracker.core.ui.theme.*

@Composable
fun NavGraph(startFromWatchlist: Boolean = false) {
    val navController = rememberNavController()
    val currentUser = FirebaseAuth.getInstance().currentUser

    val startDestination = when {
        currentUser == null -> Screen.Login.route
        startFromWatchlist -> Screen.Watchlist.route
        else -> Screen.Popular.route
    }

    val bottomNavItems = listOf(
        Triple(Screen.Popular.route, Icons.Default.Star, "Popüler"),
        Triple(Screen.CoinList.route, Icons.AutoMirrored.Filled.List, "Coinler"),
        Triple(Screen.Watchlist.route, Icons.Default.Favorite, "Takip"),
        Triple(Screen.Profile.route, Icons.Default.Person, "Profil")
    )

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = currentRoute !in listOf(Screen.Login.route, Screen.Register.route)

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = TopBarColor) {
                    bottomNavItems.forEach { (route, icon, label) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(Screen.Popular.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BinanceYellow,
                                selectedTextColor = BinanceYellow,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = CardBackground
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Popular.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Popular.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Popular.route) { PopularScreen() }
            composable(Screen.CoinList.route) { CoinListScreen() }
            composable(Screen.Watchlist.route) { WatchlistScreen() }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}