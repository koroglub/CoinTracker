package com.mek.cointracker.domain.model

data class Coin(
    val id: String,           // "bitcoin"
    val name: String,         // "Bitcoin"
    val symbol: String,       // "BTC"
    val price: Double,        // 43521.23
    val changePercent24h: Double, // -2.34 (son 24 saatteki % değişim)
    val marketCapUsd: Double, // piyasa değeri
    val rank: Int,            // sıralama
    val logoUrl: String       // coin logosu için
)