package com.mek.cointracker.data.remote.api

import com.mek.cointracker.data.remote.dto.CoinDto
import retrofit2.http.GET

interface CoinApi {
    // Tüm sembollerin 24 saatlik verisi
    //  sadece USDT ile bitenleri filtrelendi
    @GET("api/v3/ticker/24hr")
    suspend fun getCoins(): List<CoinDto>
}