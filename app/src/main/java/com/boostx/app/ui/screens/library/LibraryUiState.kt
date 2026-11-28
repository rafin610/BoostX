package com.boostx.app.ui.screens.library

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.MemorySnapshot

@Immutable
data class LibraryGameItem(
    val packageName: String,
    val name: String,
    val lastPlayedAt: Long?,
    val totalPlayMs: Long,
    val profileId: Long,
    val profileName: String,
    val pingHost: String,
    val icon: ImageBitmap? = null,
)

sealed interface ScanStatus {
    data object Idle : ScanStatus
    data object Scanning : ScanStatus
    data class Result(val addedCount: Int) : ScanStatus
}

@Immutable
data class LibraryUiState(
    val memory: MemorySnapshot = MemorySnapshot.Empty,
    val battery: BatterySnapshot = BatterySnapshot.Empty,
    val network: LiveNetworkStats = LiveNetworkStats.Empty,
    val games: List<LibraryGameItem> = emptyList(),
    val searchQuery: String = "",
    val scanStatus: ScanStatus = ScanStatus.Idle,
    val showInstalledAppsSheet: Boolean = false,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val installedAppsSearchQuery: String = "",
    val isLoadingInstalledApps: Boolean = false,
    val icons: Map<String, ImageBitmap> = emptyMap(),
) {
    val filteredGames: List<LibraryGameItem>
        get() {
            val q = searchQuery.trim()
            return if (q.isEmpty()) {
                games
            } else {
                games.filter { it.name.contains(q, ignoreCase = true) }
            }
        }

    val heroGame: LibraryGameItem?
        get() = if (searchQuery.isBlank()) games.firstOrNull() else null

    val listGames: List<LibraryGameItem>
        get() = if (searchQuery.isBlank()) games.drop(1) else filteredGames

    val filteredInstalledApps: List<InstalledAppInfo>
        get() {
            val q = installedAppsSearchQuery.trim()
            return if (q.isEmpty()) {
                installedApps
            } else {
                installedApps.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.packageName.contains(q, ignoreCase = true)
                }
            }
        }
}
