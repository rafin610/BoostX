package com.boostx.app.domain.model

data class SavedSystemSettingsSnapshot(
    val activeSessionActive: Boolean = false,
    val activePackageName: String? = null,
    val activeSessionStartedAt: Long = 0L,
    val activeMemoryFreedMb: Long = 0L,
    val activeStartBatteryPercent: Int = 0,
    val dndModified: Boolean = false,
    val savedInterruptionFilter: Int? = null,
    val brightnessModified: Boolean = false,
    val savedBrightnessMode: Int? = null,
    val savedBrightnessValue: Int? = null,
    val rotationModified: Boolean = false,
    val savedAccelerometerRotation: Int? = null,
    val savedUserRotation: Int? = null,
) {
    val hasPendingRestore: Boolean
        get() = activeSessionActive || dndModified || brightnessModified || rotationModified
}

data class OverlayConfig(
    val xDp: Float = 16f,
    val yDp: Float = 120f,
    val scale: Float = 1.0f,
    val alpha: Float = 0.94f,
    val collapsed: Boolean = false,
)

data class LastBoostStats(
    val beforeUsedMb: Long,
    val afterUsedMb: Long,
    val totalMb: Long,
    val freedMb: Long,
    val timestampMs: Long,
)
