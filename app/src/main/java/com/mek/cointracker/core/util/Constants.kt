package com.mek.cointracker.core.util

object Constants {
    const val BASE_URL = "https://api.binance.com/"
    const val WEBSOCKET_URL = "wss://stream.binance.com:9443/ws/!miniTicker@arr"
    const val LOGO_BASE_URL = "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons/32/color/"

    val POPULAR_COINS = listOf(
        "BTCUSDT",
        "ETHUSDT",
        "BNBUSDT",
        "SOLUSDT",
        "XRPUSDT",
        "ADAUSDT",
        "DOGEUSDT",
        "AVAXUSDT",
        "DOTUSDT",
        "MATICUSDT"
    )
}