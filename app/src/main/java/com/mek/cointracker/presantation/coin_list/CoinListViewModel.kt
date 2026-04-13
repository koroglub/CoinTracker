package com.mek.cointracker.presentation.coin_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mek.cointracker.core.util.Resource
import com.mek.cointracker.domain.repository.WatchlistRepository
import com.mek.cointracker.domain.use_case.GetAllCoinsUseCase
import com.mek.cointracker.domain.use_case.GetCoinPriceUpdatesUseCase
import com.mek.cointracker.domain.use_case.SearchCoinsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CoinListViewModel @Inject constructor(
    private val getAllCoinsUseCase: GetAllCoinsUseCase,
    private val searchCoinsUseCase: SearchCoinsUseCase,
    private val getCoinPriceUpdatesUseCase: GetCoinPriceUpdatesUseCase,
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CoinListState())
    val state = _state.asStateFlow()

    init {
        loadCoins()
        observePriceUpdates()
    }

    fun onEvent(event: CoinListEvent) {
        when (event) {
            is CoinListEvent.OnSearchQueryChange -> {
                val query = event.query
                _state.update { it.copy(searchQuery = query) }
                if (query.isEmpty()) {
                    _state.update { it.copy(
                        filteredCoins = it.coins.take(100)
                    )}
                } else {
                    _state.update { it.copy(
                        filteredCoins = it.coins.filter { coin ->
                            coin.name.contains(query, ignoreCase = true) ||
                                    coin.symbol.contains(query, ignoreCase = true)
                        }
                    )}
                }
            }

            is CoinListEvent.OnCoinSelected -> {
                viewModelScope.launch {
                    val coin = _state.value.coins.find { it.id == event.coinId }
                    coin?.let {
                        val isInWatchlist = watchlistRepository.isCoinInWatchlist(it.id)
                        if (isInWatchlist) {
                            watchlistRepository.removeCoin(it.id)
                        } else {
                            watchlistRepository.addCoin(it)
                        }
                    }
                }
            }

            else -> {
                loadCoins()
            }
        }
    }

    private fun loadCoins() {
        getAllCoinsUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                is Resource.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        coins = result.data ?: emptyList(),
                        filteredCoins = (result.data ?: emptyList()).take(100)
                    )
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
                val updatedFilteredCoins = currentState.filteredCoins.map { coin ->
                    val newPrice = priceMap[coin.id]
                    if (newPrice != null) coin.copy(price = newPrice) else coin
                }
                currentState.copy(
                    coins = updatedCoins,
                    filteredCoins = updatedFilteredCoins
                )
            }
        }.launchIn(viewModelScope)
    }
}