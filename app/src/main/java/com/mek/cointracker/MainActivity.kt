package com.mek.cointracker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.mek.cointracker.core.ui.theme.CoinTrackerTheme
import com.mek.cointracker.presentation.navigation.NavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var navigateTo: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        navigateTo = intent.getStringExtra("navigate_to")

        setContent {
            CoinTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavGraph(startFromWatchlist = navigateTo == "watchlist")
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        navigateTo = intent.getStringExtra("navigate_to")
        recreate()
    }
}