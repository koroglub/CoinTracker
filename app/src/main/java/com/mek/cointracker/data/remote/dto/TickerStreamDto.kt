package com.mek.cointracker.data.remote.dto

// WebSocket'ten gelen mesaj şöyle:
// {"bitcoin":"43521.23","ethereum":"2341.12"}
// Bunu Map<String, String> olarak parse edeceğiz
typealias TickerStreamDto = Map<String, String>