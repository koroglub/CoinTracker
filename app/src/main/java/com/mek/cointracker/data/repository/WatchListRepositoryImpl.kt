package com.mek.cointracker.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.mek.cointracker.domain.model.Coin
import com.mek.cointracker.domain.repository.WatchlistRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class WatchlistRepositoryImpl @Inject constructor() : WatchlistRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val messaging = FirebaseMessaging.getInstance()

    private fun getUserWatchlistRef() = firestore
        .collection("users")
        .document(auth.currentUser?.uid ?: "anonymous")
        .collection("watchlist")

    override fun getWatchlist(): Flow<List<Coin>> = callbackFlow {
        val listener = getUserWatchlistRef().addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val coins = snapshot?.documents?.mapNotNull { doc ->
                Coin(
                    id = doc.getString("id") ?: "",
                    name = doc.getString("name") ?: "",
                    symbol = doc.getString("symbol") ?: "",
                    price = doc.getDouble("price") ?: 0.0,
                    changePercent24h = doc.getDouble("changePercent24h") ?: 0.0,
                    marketCapUsd = doc.getDouble("marketCapUsd") ?: 0.0,
                    rank = doc.getLong("rank")?.toInt() ?: 0,
                    logoUrl = doc.getString("logoUrl") ?: ""
                )
            } ?: emptyList()
            trySend(coins)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun addCoin(coin: Coin) {
        val data = mapOf(
            "id" to coin.id,
            "name" to coin.name,
            "symbol" to coin.symbol,
            "price" to coin.price,
            "changePercent24h" to coin.changePercent24h,
            "marketCapUsd" to coin.marketCapUsd,
            "rank" to coin.rank,
            "logoUrl" to coin.logoUrl
        )
        getUserWatchlistRef().document(coin.id).set(data).await()

        // Coin takip listesine eklenince o coinin topic'ine abone olucak
        messaging.subscribeToTopic("coin_${coin.symbol.lowercase()}").await()
    }

    override suspend fun removeCoin(coinId: String) {
        // Önce coin bilgisini al, topic aboneliğini iptal etti
        val doc = getUserWatchlistRef().document(coinId).get().await()
        val symbol = doc.getString("symbol") ?: coinId

        getUserWatchlistRef().document(coinId).delete().await()

        // Coin takip listesinden çıkarılınca topic aboneliğinin iptali
        messaging.unsubscribeFromTopic("coin_${symbol.lowercase()}").await()
    }

    override suspend fun isCoinInWatchlist(coinId: String): Boolean {
        return try {
            getUserWatchlistRef().document(coinId).get().await().exists()
        } catch (e: Exception) {
            false
        }
    }
}