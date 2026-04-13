package com.mek.cointracker.data.remote.websocket

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mek.cointracker.core.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject

class CoinSocketDataSource @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    fun observePrices(): Flow<Map<String, Double>> = callbackFlow {
        val request = Request.Builder()
            .url(Constants.WEBSOCKET_URL)
            .build()

        val webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    // Binance liste olarak gönderiyor List<Map> parse ediyoruz
                    val type = object : TypeToken<List<Map<String, String>>>() {}.type
                    val tickerList: List<Map<String, String>> = gson.fromJson(text, type)

                    // Her elemandan symbol("s") ve lastPrice("c") alıyoruz
                    // Sadece USDT çiftlerini alıyoruz
                    val priceMap = tickerList
                        .filter { it["s"]?.endsWith("USDT") == true }
                        .associate { ticker ->
                            val symbol = ticker["s"] ?: ""
                            val price = ticker["c"]?.toDoubleOrNull() ?: 0.0
                            symbol to price
                        }

                    trySend(priceMap)
                } catch (e: Exception) {
                    // parse hatası olursa sessizce geç
                }
            }

            override fun onFailure(
                webSocket: WebSocket,
                t: Throwable,
                response: okhttp3.Response?
            ) {
                close(t)
            }
        })

        awaitClose { webSocket.close(1000, "Flow cancelled") }
    }
}