package com.mek.cointracker.domain.use_case

import com.mek.cointracker.core.util.Constants
import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.domain.model.Coin
import com.mek.cointracker.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetPopularCoinsUseCase @Inject constructor(
    private val repository: CoinRepository
) {
    operator fun invoke(): Flow<Resource<List<Coin>>> {
        return repository.getCoins().map { resource ->
            when (resource) {
                is Resource.Success -> {
                    val popular = resource.data?.filter { coin ->
                        coin.id in Constants.POPULAR_COINS
                    } ?: emptyList()
                    Resource.Success(popular)
                }
                is Resource.Error -> Resource.Error(resource.message ?: "Hata oluştu")
                is Resource.Loading -> Resource.Loading()
            }
        }
    }
}