package com.mek.cointracker.domain.repository

import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.domain.model.Coin
import kotlinx.coroutines.flow.Flow

interface CoinRepository {
    // Tüm coinleri API'den çek
    fun getCoins(): Flow<Resource<List<Coin>>>

    // WebSocket'ten canlı fiyat güncellemelerini al
    fun getCoinPriceUpdates(): Flow<Map<String, Double>>
}