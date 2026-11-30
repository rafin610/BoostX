package com.boostx.app.ui.screens.boost

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.BoostStep
import com.boostx.app.domain.model.BoostStepStatus
import com.boostx.app.domain.model.BoostStepType
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.usecase.PrepareBoostSessionUseCase
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase
import com.boostx.app.service.ActiveSessionHolder
import com.boostx.app.service.SessionMonitorService
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import com.boostx.app.util.isReduceMotionEnabled
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class BoostSheetUiState(
    val visible: Boolean = false,
    val packageName: String = "",
    val gameName: String = "",
    val profile: Profile = Profile.createDefault(),
    val steps: List<BoostStep> = emptyList(),
    val memoryFreedMb: Long = 0L,
    val isReadyToLaunch: Boolean = false,
)

@HiltViewModel
class BoostViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileRepository: ProfileRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val prepareBoostSessionUseCase: PrepareBoostSessionUseCase,
    private val restoreSystemSettingsUseCase: RestoreSystemSettingsUseCase,
    private val activeSessionHolder: ActiveSessionHolder,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    private val _sheetState = MutableStateFlow(BoostSheetUiState())
    val sheetState: StateFlow<BoostSheetUiState> = _sheetState.asStateFlow()

    val activeSessionState: StateFlow<ActiveSessionState> = activeSessionHolder.sessionState

    private var boostJob: Job? = null

    fun startBoost(packageName: String, gameName: String) {
        boostJob?.cancel()
        boostJob = viewModelScope.launch {
            val profile = profileRepository.getProfileForGame(packageName)
            analyticsTracker.logBoostStarted(
                profileType = if (profile.isDefault) "default" else "custom",
                dndEnabled = profile.dnd,
                freeMemoryEnabled = profile.freeMemory,
                floatingStatsEnabled = profile.floatingStats,
            )
            val plannedSteps = prepareBoostSessionUseCase.buildPlannedSteps(profile)

            _sheetState.value = BoostSheetUiState(
                visible = true,
                packageName = packageName,
                gameName = gameName,
                profile = profile,
                steps = plannedSteps,
                memoryFreedMb = 0L,
                isReadyToLaunch = false,
            )

            val reduceMotion = isReduceMotionEnabled(context)
            val activeSession = activeSessionHolder.sessionState.value
            val sessionGuardKey = if (activeSession.isActive && activeSession.packageName == packageName) {
                "active:${activeSession.startedAtMs}"
            } else {
                "$packageName:${System.currentTimeMillis()}"
            }
            var totalFreedMb = 0L
            val workingSteps = plannedSteps.toMutableList()

            for (index in workingSteps.indices) {
                val current = workingSteps[index]
                workingSteps[index] = current.copy(status = BoostStepStatus.RUNNING)
                _sheetState.update { it.copy(steps = workingSteps.toList()) }

                val overlayGranted = PermissionUtils.isGranted(context, BoostXPermission.OVERLAY)
                val outcome = prepareBoostSessionUseCase.executeStep(
                    stepType = current.type,
                    gamePackageName = packageName,
                    profile = profile,
                    overlayPermissionGranted = overlayGranted,
                    sessionGuardKey = sessionGuardKey,
                )

                if (current.type == BoostStepType.MEMORY) {
                    totalFreedMb = outcome.memoryFreedMb
                }
                if (!reduceMotion && current.type != BoostStepType.MEMORY) {
                    delay(STEP_REVEAL_DELAY_MS)
                }

                workingSteps[index] = outcome.step
                _sheetState.update {
                    it.copy(
                        steps = workingSteps.toList(),
                        memoryFreedMb = totalFreedMb,
                    )
                }
            }

            _sheetState.update { it.copy(isReadyToLaunch = true) }
        }
    }

    fun cancelBoostAndRestore() {
        boostJob?.cancel()
        boostJob = null
        _sheetState.value = BoostSheetUiState()
        viewModelScope.launch {
            withContext(NonCancellable) {
                restoreSystemSettingsUseCase()
            }
        }
    }

    fun launchPreparedGame(): Boolean {
        val state = _sheetState.value
        if (!state.isReadyToLaunch || state.packageName.isBlank()) return false

        val serviceIntent = SessionMonitorService.startIntent(
            context = context,
            packageName = state.packageName,
            gameName = state.gameName,
            profileId = state.profile.id,
            memoryFreedMb = state.memoryFreedMb,
        )
        ContextCompat.startForegroundService(context, serviceIntent)

        val launched = installedAppsRepository.launchApp(state.packageName)
        analyticsTracker.logGameLaunchResult(
            launched = launched,
            profileType = if (state.profile.isDefault) "default" else "custom",
        )
        if (!launched) {
            analyticsTracker.logNonFatalError(component = "game_launch", errorType = "launch_failed")
            context.startService(SessionMonitorService.cancelIntent(context))
            viewModelScope.launch {
                withContext(NonCancellable) {
                    restoreSystemSettingsUseCase()
                }
            }
        }
        _sheetState.value = BoostSheetUiState()
        return launched
    }

    fun stopActiveSession() {
        context.startService(SessionMonitorService.stopIntent(context))
    }

    fun openPermissionSettings(permission: BoostXPermission) {
        PermissionUtils.openSystemSettings(context, permission)
    }

    private companion object {
        const val STEP_REVEAL_DELAY_MS = 280L
    }
}
