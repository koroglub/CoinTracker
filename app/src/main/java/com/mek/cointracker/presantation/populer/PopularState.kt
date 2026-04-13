package com.mek.cointracker.presentation.popular

import com.mek.cointracker.domain.model.Coin

data class PopularState(
    val coins: List<Coin> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)