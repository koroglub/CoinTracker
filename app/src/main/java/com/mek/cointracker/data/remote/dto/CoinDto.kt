package com.mek.cointracker.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CoinDto(
    @SerializedName("symbol")
    val symbol: String,
    @SerializedName("lastPrice")
    val lastPrice: String,
    @SerializedName("priceChangePercent")
    val priceChangePercent: String,
    @SerializedName("volume")
    val volume: String,
    @SerializedName("highPrice")
    val highPrice: String,
    @SerializedName("lowPrice")
    val lowPrice: String,
    @SerializedName("quoteVolume")
    val quoteVolume: String
)