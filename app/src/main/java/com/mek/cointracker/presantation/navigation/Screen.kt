package com.mek.cointracker.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Popular : Screen("popular")
    object CoinList : Screen("coin_list")
    object Watchlist : Screen("watchlist")
    object Profile : Screen("profile")
}
