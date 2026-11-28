package com.boostx.app.domain.model

import com.boostx.app.util.BoostXPermission

enum class BoostStepStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    SKIPPED,
}

enum class BoostStepType {
    DND,
    MEMORY,
    SCREEN,
    OVERLAY,
    SESSION_PREP,
}

data class BoostStep(
    val type: BoostStepType,
    val label: String,
    val status: BoostStepStatus = BoostStepStatus.PENDING,
    val missingPermission: BoostXPermission? = null,
) {
    val isFinished: Boolean
        get() = status == BoostStepStatus.COMPLETED || status == BoostStepStatus.SKIPPED
}

data class ActiveSessionState(
    val isActive: Boolean = false,
    val packageName: String = "",
    val gameName: String = "",
    val profile: Profile = Profile.createDefault(),
    val startedAtMs: Long = 0L,
    val memoryFreedMb: Long = 0L,
    val peakTempC: Float = 0f,
    val overheatWarningTempC: Float? = null,
    val lowBatteryWarningPercent: Int? = null,
    val usageAccessAvailable: Boolean = true,
    val showCriticalMemoryHint: Boolean = false,
    val isCleaningMemoryFromOverlay: Boolean = false,
    val overlayCleanupStatusMessage: String? = null,
)
