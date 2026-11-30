package com.boostx.app.ui.screens.profiles

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.ScreenOrientation
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.usecase.TestConnectionUseCase
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfilesEvent {
    data class ShowToast(val message: String) : ProfilesEvent
    data class ExecuteRouteNavigation(val route: String) : ProfilesEvent
    data object ExecuteBackNavigation : ProfilesEvent
}

@HiltViewModel
class ProfilesViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileRepository: ProfileRepository,
    private val gameRepository: GameRepository,
    private val memoryRepository: MemoryRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val testConnectionUseCase: TestConnectionUseCase,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    private val selectedProfileId = MutableStateFlow(Profile.DEFAULT_ID)
    private val draftProfile = MutableStateFlow(Profile.createDefault())
    private val savedProfile = MutableStateFlow(Profile.createDefault())
    private val customHostMode = MutableStateFlow(false)
    private val connectionCheck = MutableStateFlow<ConnectionCheckState>(ConnectionCheckState.Idle)
    private val showAddSheet = MutableStateFlow(false)
    private val pendingLeaveAction = MutableStateFlow<PendingLeaveAction?>(null)
    private val permissionsState = MutableStateFlow(readPermissions())

    private val _events = MutableSharedFlow<ProfilesEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<ProfilesEvent> = _events.asSharedFlow()

    private var connectionTestJob: Job? = null

    private val draftAndSavedFlow = combine(
        selectedProfileId,
        savedProfile,
        draftProfile,
        customHostMode,
    ) { selId, saved, draft, customMode ->
        DraftSnapshot(selId, saved, draft, customMode)
    }

    private val prefsFlow = combine(
        memoryRepository.observeLatestCleanup(),
        memoryRepository.observeKeepCount(),
        appPreferencesRepository.observeOverlayConfig(),
    ) { latestRun, keepCount, overlay ->
        MemoryPrefsSnapshot(latestRun, keepCount, overlay)
    }

    private val modalFlow = combine(
        connectionCheck,
        showAddSheet,
        pendingLeaveAction,
        permissionsState,
    ) { check, addVisible, pendingLeave, perms ->
        ModalSnapshot(check, addVisible, pendingLeave, perms)
    }

    val uiState: StateFlow<ProfilesUiState> = combine(
        profileRepository.observeProfiles(),
        gameRepository.observeGames(),
        draftAndSavedFlow,
        prefsFlow,
        modalFlow,
    ) { profiles, games, draftSnap, prefs, modal ->
        val safeProfiles = profiles.ifEmpty { listOf(Profile.createDefault()) }
        val customProfileIds = safeProfiles
            .filter { !it.isDefault }
            .map { it.id }
            .toSet()

        val gamesWithoutCustom = games.filter { it.profileId !in customProfileIds }

        ProfilesUiState(
            profiles = safeProfiles,
            selectedProfileId = draftSnap.selectedId,
            savedProfile = draftSnap.saved,
            draftProfile = draftSnap.draft,
            customHostMode = draftSnap.customHostMode,
            gamesWithoutCustomProfile = gamesWithoutCustom,
            latestCleanupRun = prefs.latestRun,
            protectedAppsCount = prefs.protectedAppsCount,
            overlayConfig = prefs.overlayConfig,
            connectionCheck = modal.check,
            showAddCustomProfileSheet = modal.showAddSheet,
            pendingLeaveAction = modal.pendingLeave,
            dndGranted = modal.perms.dnd,
            writeSettingsGranted = modal.perms.writeSettings,
            overlayGranted = modal.perms.overlay,
            notificationsGranted = modal.perms.notifications,
            usageAccessGranted = modal.perms.usageAccess,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ProfilesUiState(),
    )

    init {
        viewModelScope.launch {
            val defaultProfile = profileRepository.ensureDefaultProfile()
            loadProfileIntoEditor(defaultProfile)
        }
        viewModelScope.launch {
            profileRepository.observeProfiles().collect { profiles ->
                val activeId = selectedProfileId.value
                val latestSaved = profiles.firstOrNull { it.id == activeId }
                if (latestSaved != null) {
                    val hadUnsaved = draftProfile.value != savedProfile.value
                    savedProfile.value = latestSaved
                    if (!hadUnsaved) {
                        draftProfile.value = latestSaved
                        customHostMode.value = isCustomHost(latestSaved.pingHost)
                    }
                } else if (profiles.isNotEmpty()) {
                    loadProfileIntoEditor(profiles.first())
                }
            }
        }
    }

    fun refreshPermissions() {
        permissionsState.value = readPermissions()
    }

    fun openPermissionSettings(permission: BoostXPermission) {
        PermissionUtils.openSystemSettings(context, permission)
    }

    fun onProfilePillClick(profile: Profile) {
        if (profile.id == selectedProfileId.value) return
        if (uiState.value.hasUnsavedChanges) {
            pendingLeaveAction.value = PendingLeaveAction.SelectProfile(profile.id)
        } else {
            loadProfileIntoEditor(profile)
        }
    }

    fun onAttemptNavigateAway(route: String): Boolean {
        if (!uiState.value.hasUnsavedChanges) return true
        pendingLeaveAction.value = PendingLeaveAction.NavigateToRoute(route)
        return false
    }

    fun onAttemptBackNavigation(): Boolean {
        if (!uiState.value.hasUnsavedChanges) return true
        pendingLeaveAction.value = PendingLeaveAction.NavigateBack
        return false
    }

    fun dismissLeaveDialog() {
        pendingLeaveAction.value = null
    }

    fun confirmDiscardAndProceed() {
        val action = pendingLeaveAction.value ?: return
        pendingLeaveAction.value = null
        resetDraftSilently()
        when (action) {
            is PendingLeaveAction.SelectProfile -> {
                uiState.value.profiles.firstOrNull { it.id == action.profileId }
                    ?.let(::loadProfileIntoEditor)
            }
            is PendingLeaveAction.NavigateToRoute -> {
                _events.tryEmit(ProfilesEvent.ExecuteRouteNavigation(action.route))
            }
            PendingLeaveAction.NavigateBack -> {
                _events.tryEmit(ProfilesEvent.ExecuteBackNavigation)
            }
        }
    }

    fun saveAndProceed() {
        val action = pendingLeaveAction.value
        viewModelScope.launch {
            val savedOk = persistDraftInternal()
            if (!savedOk) return@launch
            pendingLeaveAction.value = null
            when (action) {
                is PendingLeaveAction.SelectProfile -> {
                    uiState.value.profiles.firstOrNull { it.id == action.profileId }
                        ?.let(::loadProfileIntoEditor)
                }
                is PendingLeaveAction.NavigateToRoute -> {
                    _events.tryEmit(ProfilesEvent.ExecuteRouteNavigation(action.route))
                }
                PendingLeaveAction.NavigateBack -> {
                    _events.tryEmit(ProfilesEvent.ExecuteBackNavigation)
                }
                null -> Unit
            }
        }
    }

    fun onDndChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(dnd = enabled)
    }

    fun onFreeMemoryChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(freeMemory = enabled)
    }

    fun onCleanupAggressivenessChanged(aggressiveness: CleanupAggressiveness) {
        draftProfile.value = draftProfile.value.copy(cleanupAggressiveness = aggressiveness)
    }

    fun onFloatingStatsChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(floatingStats = enabled)
    }

    fun onKeepScreenOnChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(keepScreenOn = enabled)
    }

    fun onLockBrightnessChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(lockBrightness = enabled)
    }

    fun onBrightnessPercentChanged(percent: Int) {
        draftProfile.value = draftProfile.value.copy(
            brightnessPercent = percent.coerceIn(10, 100),
        )
    }

    fun onOrientationChanged(orientation: ScreenOrientation) {
        draftProfile.value = draftProfile.value.copy(orientation = orientation)
    }

    fun onOverheatAlertChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(overheatAlert = enabled)
    }

    fun onOverheatTempChanged(tempC: Int) {
        draftProfile.value = draftProfile.value.copy(overheatTempC = tempC.coerceIn(36, 48))
    }

    fun onLowBatteryAlertChanged(enabled: Boolean) {
        draftProfile.value = draftProfile.value.copy(lowBatteryAlert = enabled)
    }

    fun onLowBatteryPercentChanged(percent: Int) {
        draftProfile.value = draftProfile.value.copy(lowBatteryPercent = percent.coerceIn(10, 40))
    }

    fun onSelectPingOption(option: PingHostOption) {
        connectionCheck.value = ConnectionCheckState.Idle
        when (option) {
            PingHostOption.GOOGLE -> {
                customHostMode.value = false
                draftProfile.value = draftProfile.value.copy(pingHost = Profile.DEFAULT_PING_HOST)
            }
            PingHostOption.CLOUDFLARE -> {
                customHostMode.value = false
                draftProfile.value = draftProfile.value.copy(pingHost = Profile.CLOUDFLARE_PING_HOST)
            }
            PingHostOption.CUSTOM -> {
                customHostMode.value = true
                if (!isCustomHost(draftProfile.value.pingHost)) {
                    draftProfile.value = draftProfile.value.copy(pingHost = "")
                }
            }
        }
    }

    fun onCustomPingHostChanged(host: String) {
        customHostMode.value = true
        draftProfile.value = draftProfile.value.copy(pingHost = host)
    }

    fun onTestConnectionClick() {
        val hostToTest = draftProfile.value.pingHost.trim()
        if (hostToTest.isEmpty()) {
            _events.tryEmit(ProfilesEvent.ShowToast("Enter a server address to test."))
            return
        }
        analyticsTracker.logFeatureUsed("profile_connection_test")
        connectionTestJob?.cancel()
        connectionTestJob = viewModelScope.launch {
            connectionCheck.value = ConnectionCheckState.Testing(hostToTest)
            val result = testConnectionUseCase(host = hostToTest, samples = 5)
            connectionCheck.value = ConnectionCheckState.Completed(result)
        }
    }

    fun onOverlayAppearanceChanged(scale: Float, alpha: Float) {
        viewModelScope.launch {
            appPreferencesRepository.updateOverlayAppearance(scale = scale, alpha = alpha)
        }
    }

    fun onResetOverlayPosition() {
        viewModelScope.launch {
            appPreferencesRepository.updateOverlayPosition(xDp = 16f, yDp = 120f)
            analyticsTracker.logFeatureUsed("overlay_position_reset")
            _events.tryEmit(ProfilesEvent.ShowToast("Overlay position reset"))
        }
    }

    fun onSaveProfileClick() {
        viewModelScope.launch {
            persistDraftInternal()
        }
    }

    fun onResetProfileClick() {
        resetDraftSilently()
        _events.tryEmit(ProfilesEvent.ShowToast("Changes discarded"))
    }

    fun openAddCustomProfileSheet() {
        showAddSheet.value = true
    }

    fun dismissAddCustomProfileSheet() {
        showAddSheet.value = false
    }

    fun createCustomProfileForGame(game: Game) {
        showAddSheet.value = false
        viewModelScope.launch {
            val base = profileRepository.getDefaultProfile()
            val newId = profileRepository.saveGameCustomProfile(
                packageName = game.packageName,
                gameName = game.name,
                profile = base,
            )
            analyticsTracker.logFeatureUsed("custom_profile_created")
            profileRepository.getProfile(newId)?.let { created ->
                loadProfileIntoEditor(created)
                _events.tryEmit(ProfilesEvent.ShowToast("${game.name} profile created"))
            }
        }
    }

    fun deleteSelectedCustomProfile() {
        val current = savedProfile.value
        if (current.isDefault) return
        viewModelScope.launch {
            profileRepository.deleteCustomProfile(current.id)
            analyticsTracker.logFeatureUsed("custom_profile_deleted")
            val defaultProfile = profileRepository.getDefaultProfile()
            loadProfileIntoEditor(defaultProfile)
            _events.tryEmit(ProfilesEvent.ShowToast("Switched back to Default"))
        }
    }

    private suspend fun persistDraftInternal(): Boolean {
        val current = draftProfile.value
        val cleanedHost = current.pingHost.trim().ifEmpty { Profile.DEFAULT_PING_HOST }
        val normalized = current.copy(pingHost = cleanedHost)
        val savedId = profileRepository.saveProfile(normalized)
        val persisted = profileRepository.getProfile(savedId) ?: normalized.copy(id = savedId)
        loadProfileIntoEditor(persisted)
        analyticsTracker.logFeatureUsed(
            "profile_saved",
            if (persisted.isDefault) "default" else "custom",
        )
        _events.tryEmit(ProfilesEvent.ShowToast("Profile saved"))
        return true
    }

    private fun resetDraftSilently() {
        val currentSaved = savedProfile.value
        draftProfile.value = currentSaved
        customHostMode.value = isCustomHost(currentSaved.pingHost)
        connectionCheck.value = ConnectionCheckState.Idle
    }

    private fun loadProfileIntoEditor(profile: Profile) {
        selectedProfileId.value = profile.id
        savedProfile.value = profile
        draftProfile.value = profile
        customHostMode.value = isCustomHost(profile.pingHost)
        connectionCheck.value = ConnectionCheckState.Idle
    }

    private fun isCustomHost(host: String): Boolean =
        host != Profile.DEFAULT_PING_HOST && host != Profile.CLOUDFLARE_PING_HOST

    private fun readPermissions(): PermissionFlags = PermissionFlags(
        dnd = PermissionUtils.isGranted(context, BoostXPermission.DND_ACCESS),
        writeSettings = PermissionUtils.isGranted(context, BoostXPermission.WRITE_SETTINGS),
        overlay = PermissionUtils.isGranted(context, BoostXPermission.OVERLAY),
        notifications = PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS),
        usageAccess = PermissionUtils.isGranted(context, BoostXPermission.USAGE_ACCESS),
    )

    private data class PermissionFlags(
        val dnd: Boolean,
        val writeSettings: Boolean,
        val overlay: Boolean,
        val notifications: Boolean,
        val usageAccess: Boolean,
    )

    private data class MemoryPrefsSnapshot(
        val latestRun: CleanupRun?,
        val protectedAppsCount: Int,
        val overlayConfig: OverlayConfig,
    )

    private data class DraftSnapshot(
        val selectedId: Long,
        val saved: Profile,
        val draft: Profile,
        val customHostMode: Boolean,
    )

    private data class ModalSnapshot(
        val check: ConnectionCheckState,
        val showAddSheet: Boolean,
        val pendingLeave: PendingLeaveAction?,
        val perms: PermissionFlags,
    )
}
