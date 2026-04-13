package com.mek.cointracker.domain.use_case

import com.mek.cointracker.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCoinPriceUpdatesUseCase @Inject constructor(
    private val repository: CoinRepository
) {
    operator fun invoke(): Flow<Map<String, Double>> {
        return repository.getCoinPriceUpdates()
    }
}