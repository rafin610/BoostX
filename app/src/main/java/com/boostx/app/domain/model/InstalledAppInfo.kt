package com.boostx.app.domain.model

data class InstalledAppInfo(
    val packageName: String,
    val name: String,
    val isGameCategory: Boolean,
    val isAddedToLibrary: Boolean = false,
)

data class ScanGamesResult(
    val addedCount: Int,
    val totalDetectedGames: Int,
)
