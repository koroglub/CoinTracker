package com.mek.cointracker.presentation.watchlist

import com.mek.cointracker.domain.model.Coin

data class WatchlistState(
    val watchlistCoins: List<Coin> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)