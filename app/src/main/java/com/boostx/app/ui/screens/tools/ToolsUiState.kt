package com.boostx.app.ui.screens.tools

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.GameModeInfo
import com.boostx.app.domain.model.GameStorageInfo
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.ThermalSnapshot

@Immutable
data class ToolsUiState(
    val liveNetwork: LiveNetworkStats = LiveNetworkStats.Empty,
    val battery: BatterySnapshot = BatterySnapshot.Empty,
    val thermal: ThermalSnapshot = ThermalSnapshot.Empty,
    val analyticsEnabled: Boolean = true,
    val isTestingConnection: Boolean = false,
    val lastConnectionTest: ConnectionTestResult? = null,
    val usageAccessGranted: Boolean = true,
    val storageByGame: List<GameStorageInfo> = emptyList(),
    val isLoadingStorage: Boolean = false,
    val supportsSystemClearCache: Boolean = false,
    val isGameModeSupported: Boolean = false,
    val gameModes: List<GameModeInfo> = emptyList(),
    val isRecordingScreen: Boolean = false,
    val grantedPermissionsCount: Int = 0,
    val totalPermissionsCount: Int = 6,
    val icons: Map<String, ImageBitmap> = emptyMap(),
)
