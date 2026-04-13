package com.mek.cointracker.presentation.popular

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mek.cointracker.core.ui.theme.TextSecondary
import com.mek.cointracker.presentation.components.CoinListItem
import com.mek.cointracker.presentation.components.LoadingIndicator

@Composable
fun PopularScreen(
    viewModel: PopularViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        Text(
            text = "Popüler Coinler",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Text(
            text = "${state.coins.size} coin listeleniyor",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            state.isLoading -> LoadingIndicator()

            state.error != null -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = state.error ?: "Hata oluştu",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            else -> {
                LazyColumn {
                    items(
                        items = state.coins,
                        key = { it.id }
                    ) { coin ->
                        CoinListItem(
                            coin = coin,
                            onCoinClick = {
                                viewModel.onEvent(PopularEvent.OnCoinSelected(it.id))
                            }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.surface,
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}