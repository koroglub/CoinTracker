package com.mek.cointracker.presentation.coin_list

sealed class CoinListEvent {
    data class OnSearchQueryChange(val query: String) : CoinListEvent()
    data class OnCoinSelected(val coinId: String) : CoinListEvent()
    object OnRefresh : CoinListEvent()
}