package com.mek.cointracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mek.cointracker.core.ui.theme.PriceGreen
import com.mek.cointracker.core.ui.theme.PriceRed
import com.mek.cointracker.core.ui.theme.TextSecondary
import com.mek.cointracker.domain.model.Coin
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CoinListItem(
    coin: Coin,
    onCoinClick: (Coin) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCoinClick(coin) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Coin logosu
        AsyncImage(
            model = coin.logoUrl,
            contentDescription = coin.name,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // İsim ve sembol
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = coin.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = coin.name,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Fiyat ve değişim
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatPrice(coin.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            val changeColor = if (coin.changePercent24h >= 0) PriceGreen else PriceRed
            val changePrefix = if (coin.changePercent24h >= 0) "+" else ""
            Text(
                text = "$changePrefix${"%.2f".format(coin.changePercent24h)}%",
                style = MaterialTheme.typography.bodySmall,
                color = changeColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

fun formatPrice(price: Double): String {
    return when {
        price >= 1000 -> NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
        }.format(price).let { "$$it" }
        price >= 1 -> "$${"%.4f".format(price)}"
        else -> "$${"%.8f".format(price)}"  // küçük coinler için
    }
}