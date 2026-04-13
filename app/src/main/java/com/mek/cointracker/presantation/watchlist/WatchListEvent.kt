package com.mek.cointracker.presentation.watchlist

sealed class WatchlistEvent {
    data class OnRemoveCoin(val coinId: String) : WatchlistEvent()
}