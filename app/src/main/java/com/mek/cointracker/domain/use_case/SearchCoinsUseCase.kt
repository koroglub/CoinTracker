package com.mek.cointracker.domain.use_case

import com.mek.cointracker.domain.model.Coin
import javax.inject.Inject

class SearchCoinsUseCase @Inject constructor() {
    operator fun invoke(coins: List<Coin>, query: String): List<Coin> {
        if (query.isBlank()) return coins
        return coins.filter { coin ->
            coin.name.contains(query, ignoreCase = true) ||
                    coin.symbol.contains(query, ignoreCase = true)
        }
    }
}