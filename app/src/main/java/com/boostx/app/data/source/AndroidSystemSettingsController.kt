package com.boostx.app.data.source

import android.app.NotificationManager
import android.content.Context
import android.provider.Settings
import android.view.Surface
import com.boostx.app.domain.model.ScreenOrientation
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.ApplySettingOutcome
import com.boostx.app.domain.repository.SystemSettingsController
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class AndroidSystemSettingsController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: AppPreferencesRepository,
) : SystemSettingsController {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    override suspend fun applyDoNotDisturb(): ApplySettingOutcome {
        val nm = notificationManager ?: return ApplySettingOutcome(applied = false)
        if (!PermissionUtils.isGranted(context, BoostXPermission.DND_ACCESS)) {
            return ApplySettingOutcome(applied = false, missingPermission = true)
        }

        val currentSnapshot = preferencesRepository.getSavedSettingsSnapshot()
        if (!currentSnapshot.dndModified) {
            val originalFilter = runCatching { nm.currentInterruptionFilter }
                .getOrDefault(NotificationManager.INTERRUPTION_FILTER_ALL)
            preferencesRepository.saveSettingsSnapshot(
                currentSnapshot.copy(
                    dndModified = true,
                    savedInterruptionFilter = originalFilter,
                ),
            )
        }

        val applied = runCatching {
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
        }.isSuccess

        return ApplySettingOutcome(applied = applied)
    }

    override suspend fun applyScreenSettings(
        lockBrightness: Boolean,
        brightnessPercent: Int,
        orientation: ScreenOrientation,
    ): ApplySettingOutcome {
        if (!lockBrightness) {
            return ApplySettingOutcome(applied = true)
        }
        if (!PermissionUtils.isGranted(context, BoostXPermission.WRITE_SETTINGS)) {
            return ApplySettingOutcome(applied = false, missingPermission = true)
        }

        val resolver = context.contentResolver
        val currentSnapshot = preferencesRepository.getSavedSettingsSnapshot()

        val origBrightnessMode = runCatching {
            Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS_MODE)
        }.getOrDefault(Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC)

        val origBrightnessValue = runCatching {
            Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS)
        }.getOrDefault(128)

        val origAccelRotation = runCatching {
            Settings.System.getInt(resolver, Settings.System.ACCELEROMETER_ROTATION)
        }.getOrDefault(1)

        val origUserRotation = runCatching {
            Settings.System.getInt(resolver, Settings.System.USER_ROTATION)
        }.getOrDefault(Surface.ROTATION_0)

        preferencesRepository.saveSettingsSnapshot(
            currentSnapshot.copy(
                brightnessModified = true,
                savedBrightnessMode = currentSnapshot.savedBrightnessMode ?: origBrightnessMode,
                savedBrightnessValue = currentSnapshot.savedBrightnessValue ?: origBrightnessValue,
                rotationModified = true,
                savedAccelerometerRotation = currentSnapshot.savedAccelerometerRotation
                    ?: origAccelRotation,
                savedUserRotation = currentSnapshot.savedUserRotation ?: origUserRotation,
            ),
        )

        val targetBrightness = ((brightnessPercent.coerceIn(10, 100) / 100f) * 255f)
            .roundToInt()
            .coerceIn(25, 255)

        val brightnessOk = runCatching {
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS,
                targetBrightness,
            )
        }.isSuccess

        val rotationOk = runCatching {
            when (orientation) {
                ScreenOrientation.AUTO -> {
                    Settings.System.putInt(
                        resolver,
                        Settings.System.ACCELEROMETER_ROTATION,
                        1,
                    )
                }
                ScreenOrientation.PORTRAIT -> {
                    Settings.System.putInt(
                        resolver,
                        Settings.System.ACCELEROMETER_ROTATION,
                        0,
                    )
                    Settings.System.putInt(
                        resolver,
                        Settings.System.USER_ROTATION,
                        Surface.ROTATION_0,
                    )
                }
                ScreenOrientation.LANDSCAPE -> {
                    Settings.System.putInt(
                        resolver,
                        Settings.System.ACCELEROMETER_ROTATION,
                        0,
                    )
                    Settings.System.putInt(
                        resolver,
                        Settings.System.USER_ROTATION,
                        Surface.ROTATION_90,
                    )
                }
            }
        }.isSuccess

        return ApplySettingOutcome(applied = brightnessOk && rotationOk)
    }

    override suspend fun restoreSavedSettings(): Boolean {
        val snapshot = preferencesRepository.getSavedSettingsSnapshot()
        if (!snapshot.hasPendingRestore) return false

        if (snapshot.dndModified &&
            snapshot.savedInterruptionFilter != null &&
            PermissionUtils.isGranted(context, BoostXPermission.DND_ACCESS)
        ) {
            runCatching {
                notificationManager?.setInterruptionFilter(snapshot.savedInterruptionFilter)
            }
        }

        if (PermissionUtils.isGranted(context, BoostXPermission.WRITE_SETTINGS)) {
            val resolver = context.contentResolver
            if (snapshot.brightnessModified) {
                snapshot.savedBrightnessMode?.let { mode ->
                    runCatching {
                        Settings.System.putInt(
                            resolver,
                            Settings.System.SCREEN_BRIGHTNESS_MODE,
                            mode,
                        )
                    }
                }
                snapshot.savedBrightnessValue?.let { value ->
                    runCatching {
                        Settings.System.putInt(
                            resolver,
                            Settings.System.SCREEN_BRIGHTNESS,
                            value.coerceIn(0, 255),
                        )
                    }
                }
            }

            if (snapshot.rotationModified) {
                snapshot.savedAccelerometerRotation?.let { accel ->
                    runCatching {
                        Settings.System.putInt(
                            resolver,
                            Settings.System.ACCELEROMETER_ROTATION,
                            accel,
                        )
                    }
                }
                snapshot.savedUserRotation?.let { rot ->
                    runCatching {
                        Settings.System.putInt(
                            resolver,
                            Settings.System.USER_ROTATION,
                            rot,
                        )
                    }
                }
            }
        }

        preferencesRepository.clearSettingsSnapshot()
        return true
    }
}
