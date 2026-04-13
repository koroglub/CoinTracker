package com.mek.cointracker.domain.repository

import com.mek.cointracker.domain.model.Coin
import kotlinx.coroutines.flow.Flow

interface WatchlistRepository {
    fun getWatchlist(): Flow<List<Coin>>
    suspend fun addCoin(coin: Coin)
    suspend fun removeCoin(coinId: String)
    suspend fun isCoinInWatchlist(coinId: String): Boolean
}
