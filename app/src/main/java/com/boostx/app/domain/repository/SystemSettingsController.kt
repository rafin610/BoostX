package com.boostx.app.domain.repository

import com.boostx.app.domain.model.ScreenOrientation

data class ApplySettingOutcome(
    val applied: Boolean,
    val missingPermission: Boolean = false,
)

interface SystemSettingsController {
    suspend fun applyDoNotDisturb(): ApplySettingOutcome
    suspend fun applyScreenSettings(
        lockBrightness: Boolean,
        brightnessPercent: Int,
        orientation: ScreenOrientation,
    ): ApplySettingOutcome
    suspend fun restoreSavedSettings(): Boolean
}
