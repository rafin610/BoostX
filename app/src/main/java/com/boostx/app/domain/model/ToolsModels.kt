package com.boostx.app.domain.model

data class GameStorageInfo(
    val packageName: String,
    val name: String,
    val appBytes: Long,
    val dataBytes: Long,
    val cacheBytes: Long,
    val totalBytes: Long,
    val statsAvailable: Boolean,
)

data class GameModeInfo(
    val packageName: String,
    val name: String,
    val modeLabel: String,
)
