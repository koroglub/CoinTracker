package com.mek.cointracker.presentation.popular

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.domain.model.Coin
import com.mek.cointracker.domain.repository.WatchlistRepository
import com.mek.cointracker.domain.use_case.GetCoinPriceUpdatesUseCase
import com.mek.cointracker.domain.use_case.GetPopularCoinsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PopularViewModel @Inject constructor(
    private val getPopularCoinsUseCase: GetPopularCoinsUseCase,
    private val getCoinPriceUpdatesUseCase: GetCoinPriceUpdatesUseCase,
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PopularState())
    val state = _state.asStateFlow()

    init {
        loadCoins()
        observePriceUpdates()
    }

    fun onEvent(event: PopularEvent) {
        when (event) {
            is PopularEvent.OnCoinSelected -> {
                viewModelScope.launch {
                    val coin = _state.value.coins.find { it.id == event.coinId }
                    coin?.let { watchlistRepository.addCoin(it) }
                }
            }
            is PopularEvent.OnRefresh -> loadCoins()
        }
    }

    private fun loadCoins() {
        getPopularCoinsUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                is Resource.Success -> _state.update {
                    it.copy(isLoading = false, coins = result.data ?: emptyList())
                }
                is Resource.Error -> _state.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun observePriceUpdates() {
        getCoinPriceUpdatesUseCase().onEach { priceMap ->
            _state.update { currentState ->
                val updatedCoins = currentState.coins.map { coin ->
                    val newPrice = priceMap[coin.id]
                    if (newPrice != null) coin.copy(price = newPrice) else coin
                }
                currentState.copy(coins = updatedCoins)
            }
        }.launchIn(viewModelScope)
    }
}