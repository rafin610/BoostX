package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.BoostStep
import com.boostx.app.domain.model.BoostStepStatus
import com.boostx.app.domain.model.BoostStepType
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.SystemSettingsController
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.FormatUtils
import javax.inject.Inject

data class BoostStepExecutionResult(
    val step: BoostStep,
    val memoryFreedMb: Long = 0L,
)

class PrepareBoostSessionUseCase @Inject constructor(
    private val systemSettingsController: SystemSettingsController,
    private val memoryCleaner: MemoryCleaner,
    private val preferencesRepository: AppPreferencesRepository,
) {
    fun buildPlannedSteps(profile: Profile): List<BoostStep> {
        val steps = mutableListOf<BoostStep>()
        if (profile.dnd) {
            steps += BoostStep(
                type = BoostStepType.DND,
                label = "Turning on Do not disturb…",
            )
        }
        if (profile.freeMemory) {
            steps += BoostStep(
                type = BoostStepType.MEMORY,
                label = "Freeing background memory…",
            )
        }
        if (profile.keepScreenOn || profile.lockBrightness) {
            steps += BoostStep(
                type = BoostStepType.SCREEN,
                label = "Applying screen settings…",
            )
        }
        if (profile.floatingStats) {
            steps += BoostStep(
                type = BoostStepType.OVERLAY,
                label = "Preparing floating stats…",
            )
        }
        if (steps.isEmpty()) {
            steps += BoostStep(
                type = BoostStepType.SESSION_PREP,
                label = "Preparing session tracker…",
            )
        }
        return steps
    }

    suspend fun executeStep(
        stepType: BoostStepType,
        gamePackageName: String,
        profile: Profile,
        overlayPermissionGranted: Boolean,
        sessionGuardKey: String? = null,
    ): BoostStepExecutionResult = when (stepType) {
        BoostStepType.DND -> {
            val outcome = systemSettingsController.applyDoNotDisturb()
            val step = when {
                outcome.applied -> BoostStep(
                    type = BoostStepType.DND,
                    label = "Do not disturb is on",
                    status = BoostStepStatus.COMPLETED,
                )
                outcome.missingPermission -> BoostStep(
                    type = BoostStepType.DND,
                    label = "Do not disturb skipped (needs access)",
                    status = BoostStepStatus.SKIPPED,
                    missingPermission = BoostXPermission.DND_ACCESS,
                )
                else -> BoostStep(
                    type = BoostStepType.DND,
                    label = "Do not disturb could not be changed",
                    status = BoostStepStatus.SKIPPED,
                )
            }
            BoostStepExecutionResult(step = step)
        }

        BoostStepType.MEMORY -> {
            when (
                val outcome = memoryCleaner(
                    aggressiveness = profile.cleanupAggressiveness,
                    trigger = CleanupTrigger.PRE_LAUNCH,
                    targetGamePackageName = gamePackageName,
                    sessionGuardKey = sessionGuardKey,
                )
            ) {
                is CleanupOutcome.Completed -> {
                    val result = outcome.result
                    preferencesRepository.saveLastBoostStats(
                        LastBoostStats(
                            beforeUsedMb = result.before.usedMb,
                            afterUsedMb = result.after.usedMb,
                            totalMb = result.after.totalMb,
                            freedMb = result.freedMb,
                            timestampMs = System.currentTimeMillis(),
                        ),
                    )
                    val label = when {
                        result.freedMb < 0L -> "Memory checked · ${result.freedMb} MB"
                        result.freedMb == 0L -> "Already lean · nothing freed"
                        result.freedMb < 256L -> "Already lean · freed ${result.freedMb} MB"
                        result.freedMb < 1024L -> "Freed ${result.freedMb} MB of memory"
                        else -> "Freed ${FormatUtils.formatMbAsGb(result.freedMb)} GB of memory"
                    }
                    BoostStepExecutionResult(
                        step = BoostStep(
                            type = BoostStepType.MEMORY,
                            label = label,
                            status = BoostStepStatus.COMPLETED,
                        ),
                        memoryFreedMb = result.freedMb,
                    )
                }

                is CleanupOutcome.Cooldown -> {
                    BoostStepExecutionResult(
                        step = BoostStep(
                            type = BoostStepType.MEMORY,
                            label = outcome.message,
                            status = BoostStepStatus.SKIPPED,
                        ),
                        memoryFreedMb = 0L,
                    )
                }

                is CleanupOutcome.AlreadyCleanedForSession -> {
                    BoostStepExecutionResult(
                        step = BoostStep(
                            type = BoostStepType.MEMORY,
                            label = "Memory already cleaned for this session",
                            status = BoostStepStatus.COMPLETED,
                        ),
                        memoryFreedMb = 0L,
                    )
                }
            }
        }

        BoostStepType.SCREEN -> {
            val outcome = systemSettingsController.applyScreenSettings(
                lockBrightness = profile.lockBrightness,
                brightnessPercent = profile.brightnessPercent,
                orientation = profile.orientation,
            )
            val step = when {
                outcome.missingPermission -> BoostStep(
                    type = BoostStepType.SCREEN,
                    label = if (profile.keepScreenOn) {
                        "Screen stays awake · brightness needs access"
                    } else {
                        "Brightness skipped (needs settings access)"
                    },
                    status = if (profile.keepScreenOn) {
                        BoostStepStatus.COMPLETED
                    } else {
                        BoostStepStatus.SKIPPED
                    },
                    missingPermission = BoostXPermission.WRITE_SETTINGS,
                )
                profile.lockBrightness && profile.keepScreenOn -> BoostStep(
                    type = BoostStepType.SCREEN,
                    label = "Screen stays awake · brightness ${profile.brightnessPercent}%",
                    status = BoostStepStatus.COMPLETED,
                )
                profile.lockBrightness -> BoostStep(
                    type = BoostStepType.SCREEN,
                    label = "Brightness locked at ${profile.brightnessPercent}%",
                    status = BoostStepStatus.COMPLETED,
                )
                else -> BoostStep(
                    type = BoostStepType.SCREEN,
                    label = "Screen set to stay awake",
                    status = BoostStepStatus.COMPLETED,
                )
            }
            BoostStepExecutionResult(step = step)
        }

        BoostStepType.OVERLAY -> {
            val step = if (overlayPermissionGranted) {
                BoostStep(
                    type = BoostStepType.OVERLAY,
                    label = "Floating stats are ready",
                    status = BoostStepStatus.COMPLETED,
                )
            } else {
                BoostStep(
                    type = BoostStepType.OVERLAY,
                    label = "Floating stats skipped (needs overlay access)",
                    status = BoostStepStatus.SKIPPED,
                    missingPermission = BoostXPermission.OVERLAY,
                )
            }
            BoostStepExecutionResult(step = step)
        }

        BoostStepType.SESSION_PREP -> {
            BoostStepExecutionResult(
                step = BoostStep(
                    type = BoostStepType.SESSION_PREP,
                    label = "Session tracker ready",
                    status = BoostStepStatus.COMPLETED,
                ),
            )
        }
    }
}
