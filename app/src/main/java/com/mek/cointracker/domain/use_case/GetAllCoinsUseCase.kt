package com.mek.cointracker.domain.use_case

import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.domain.model.Coin
import com.mek.cointracker.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllCoinsUseCase @Inject constructor(
    private val repository: CoinRepository
) {
    operator fun invoke(): Flow<Resource<List<Coin>>> {
        return repository.getCoins()
    }
}