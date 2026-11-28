package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.ScreenOrientation
import com.boostx.app.domain.repository.ApplySettingOutcome
import com.boostx.app.domain.repository.SystemSettingsController
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestoreSystemSettingsUseCaseTest {

    @Test
    fun invoke_delegatesToControllerAndReturnsTrueWhenRestored() = runTest {
        val controller = RecordingController(result = true)
        val useCase = RestoreSystemSettingsUseCase(controller)

        val restored = useCase()

        assertTrue(restored)
        assertTrue(controller.restoreCalled)
    }

    @Test
    fun invoke_returnsFalseWhenControllerHasNoRestoreNeededOrFails() = runTest {
        val controller = RecordingController(result = false)
        val useCase = RestoreSystemSettingsUseCase(controller)

        val restored = useCase()

        assertFalse(restored)
        assertTrue(controller.restoreCalled)
    }

    private class RecordingController(private val result: Boolean) : SystemSettingsController {
        var restoreCalled = false

        override suspend fun applyDoNotDisturb(): ApplySettingOutcome =
            ApplySettingOutcome(applied = true)

        override suspend fun applyScreenSettings(
            lockBrightness: Boolean,
            brightnessPercent: Int,
            orientation: ScreenOrientation,
        ): ApplySettingOutcome = ApplySettingOutcome(applied = true)

        override suspend fun restoreSavedSettings(): Boolean {
            restoreCalled = true
            return result
        }
    }
}
