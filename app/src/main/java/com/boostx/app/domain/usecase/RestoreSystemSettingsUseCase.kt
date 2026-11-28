package com.boostx.app.domain.usecase

import com.boostx.app.domain.repository.SystemSettingsController
import javax.inject.Inject

class RestoreSystemSettingsUseCase @Inject constructor(
    private val systemSettingsController: SystemSettingsController,
) {
    suspend operator fun invoke(): Boolean =
        systemSettingsController.restoreSavedSettings()
}
