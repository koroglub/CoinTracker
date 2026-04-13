package com.mek.cointracker.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mek.cointracker.domain.repository.WatchlistRepository
import com.mek.cointracker.domain.use_case.GetCoinPriceUpdatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository,
    private val getCoinPriceUpdatesUseCase: GetCoinPriceUpdatesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(WatchlistState())
    val state = _state.asStateFlow()

    init {
        observeWatchlist()
        observePriceUpdates()
    }

    fun onEvent(event: WatchlistEvent) {
        when (event) {
            is WatchlistEvent.OnRemoveCoin -> {
                viewModelScope.launch {
                    watchlistRepository.removeCoin(event.coinId)
                }
            }
        }
    }

    private fun observeWatchlist() {
        watchlistRepository.getWatchlist().onEach { coins ->
            _state.update { it.copy(watchlistCoins = coins) }
        }.launchIn(viewModelScope)
    }

    private fun observePriceUpdates() {
        getCoinPriceUpdatesUseCase().onEach { priceMap ->
            _state.update { currentState ->
                val updatedCoins = currentState.watchlistCoins.map { coin ->
                    val newPrice = priceMap[coin.id]
                    if (newPrice != null) coin.copy(price = newPrice) else coin
                }
                currentState.copy(watchlistCoins = updatedCoins)
            }
        }.launchIn(viewModelScope)
    }
}