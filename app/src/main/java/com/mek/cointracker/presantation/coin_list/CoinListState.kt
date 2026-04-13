package com.mek.cointracker.presentation.coin_list

import com.mek.cointracker.domain.model.Coin

data class CoinListState(
    val coins: List<Coin> = emptyList(),          // API'den gelen tüm coinler
    val filteredCoins: List<Coin> = emptyList(),   // arama sonucu
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)