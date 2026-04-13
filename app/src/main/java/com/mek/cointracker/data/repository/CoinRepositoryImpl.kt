package com.mek.cointracker.data.repository

import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.data.local.mapper.toCoin
import com.mek.cointracker.data.remote.api.CoinApi
import com.mek.cointracker.data.remote.websocket.CoinSocketDataSource
import com.mek.cointracker.domain.model.Coin
import com.mek.cointracker.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CoinRepositoryImpl @Inject constructor(
    private val api: CoinApi,
    private val socketDataSource: CoinSocketDataSource
) : CoinRepository {

    override fun getCoins(): Flow<Resource<List<Coin>>> = flow {
        emit(Resource.Loading())
        try {
            val coins = api.getCoins()
                .filter { it.symbol.endsWith("USDT") } // sadece USDT çiftleri
                .map { it.toCoin() }
                .sortedByDescending { it.marketCapUsd } // hacme göre sırala
            emit(Resource.Success(coins))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Beklenmeyen bir hata oluştu"))
        }
    }

    override fun getCoinPriceUpdates(): Flow<Map<String, Double>> {
        return socketDataSource.observePrices()
    }
}