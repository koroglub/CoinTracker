package com.mek.cointracker.data.local.mapper

import com.mek.cointracker.core.util.Constants
import com.mek.cointracker.data.remote.dto.CoinDto
import com.mek.cointracker.domain.model.Coin

fun CoinDto.toCoin(): Coin {
    // "BTCUSDT"  "BTC" sembolünü çıkarıyoruz
    val coinSymbol = symbol.replace("USDT", "")

    return Coin(
        id = symbol,                  // "BTCUSDT" ID olarak kullanıyoruz
        name = coinSymbol,            // "BTC" — Binance tam isim vermiyor
        symbol = coinSymbol,          // "BTC"
        price = lastPrice.toDoubleOrNull() ?: 0.0,
        changePercent24h = priceChangePercent.toDoubleOrNull() ?: 0.0,
        marketCapUsd = quoteVolume.toDoubleOrNull() ?: 0.0, // piyasa değeri yok, hacim kullanıyoruz
        rank = 0,                     // Binance sıralama vermiyor
        logoUrl = "${Constants.LOGO_BASE_URL}${coinSymbol.lowercase()}.png"
    )
}