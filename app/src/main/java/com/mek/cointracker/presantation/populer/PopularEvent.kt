package com.mek.cointracker.presentation.popular

sealed class PopularEvent {
    data class OnCoinSelected(val coinId: String) : PopularEvent()
    object OnRefresh : PopularEvent()
}