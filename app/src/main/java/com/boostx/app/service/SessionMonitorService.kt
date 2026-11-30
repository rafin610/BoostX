package com.boostx.app.service

import android.app.Service
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import com.boostx.app.data.source.AppIconSource
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemoryPressure
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.Session
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ThermalLevel
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.SessionRepository
import com.boostx.app.domain.usecase.MemoryCleaner
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase
import com.boostx.app.util.FormatUtils
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class SessionMonitorService : Service() {

    @Inject
    lateinit var profileRepository: ProfileRepository

    @Inject
    lateinit var sessionRepository: SessionRepository

    @Inject
    lateinit var preferencesRepository: AppPreferencesRepository

    @Inject
    lateinit var telemetryRepository: DeviceTelemetryRepository

    @Inject
    lateinit var restoreSystemSettingsUseCase: RestoreSystemSettingsUseCase

    @Inject
    lateinit var activeSessionHolder: ActiveSessionHolder

    @Inject
    lateinit var notificationHelper: BoostNotificationHelper

    @Inject
    lateinit var foregroundAppDetector: ForegroundAppDetector

    @Inject
    lateinit var floatingOverlayController: FloatingOverlayController

    @Inject
    lateinit var appIconSource: AppIconSource

    @Inject
    lateinit var memoryRepository: MemoryRepository

    @Inject
    lateinit var memoryCleaner: MemoryCleaner

    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitorJob: Job? = null
    private var liveNetworkJob: Job? = null
    private var overlayCleanJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val isEnding = AtomicBoolean(false)
    private val samplesLock = Any()
    private val sessionMemorySamples = mutableListOf<SessionMemorySample>()

    private var activePackageName: String = ""
    private var activeGameName: String = ""
    private var activeProfile: Profile = Profile.createDefault()
    private var sessionStartedAtMs: Long = 0L
    private var memoryFreedMb: Long = 0L
    private var startBatteryPercent: Int = 0
    private var currentBatteryPercent: Int = 0
    private var tempSumC: Double = 0.0
    private var tempSampleCount: Int = 0
    private var peakTempC: Float = 0f
    private var latestThermalLevel: ThermalLevel = ThermalLevel.NOMINAL
    private var overheatAlertPosted: Boolean = false
    private var lowBatteryAlertPosted: Boolean = false
    private var criticalMemoryHintShown: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_SESSION -> {
                endSession(postSummary = true, stopReason = "user_stop")
                return START_NOT_STICKY
            }

            ACTION_CANCEL_SESSION -> {
                cancelSession()
                return START_NOT_STICKY
            }

            ACTION_CLEAN_MEMORY_NOW -> {
                triggerManualOverlayCleanup()
                return START_NOT_STICKY
            }

            ACTION_START_SESSION -> {
                val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
                val gameName = intent.getStringExtra(EXTRA_GAME_NAME).orEmpty()
                val profileId = intent.getLongExtra(EXTRA_PROFILE_ID, Profile.DEFAULT_ID)
                val freedMb = intent.getLongExtra(EXTRA_MEMORY_FREED_MB, 0L)

                if (packageName.isBlank()) {
                    stopSelf()
                    return START_NOT_STICKY
                }

                startMonitoring(
                    packageName = packageName,
                    gameName = gameName.ifBlank { packageName },
                    profileId = profileId,
                    freedMb = freedMb,
                )
            }
        }
        return START_NOT_STICKY
    }

    private fun startMonitoring(
        packageName: String,
        gameName: String,
        profileId: Long,
        freedMb: Long,
    ) {
        monitorJob?.cancel()
        liveNetworkJob?.cancel()
        liveNetworkJob = null
        overlayCleanJob?.cancel()
        overlayCleanJob = null
        isEnding.set(false)

        activePackageName = packageName
        activeGameName = gameName
        sessionStartedAtMs = System.currentTimeMillis()
        memoryFreedMb = freedMb
        tempSumC = 0.0
        tempSampleCount = 0
        peakTempC = 0f
        overheatAlertPosted = false
        lowBatteryAlertPosted = false
        criticalMemoryHintShown = false
        synchronized(samplesLock) {
            sessionMemorySamples.clear()
        }

        val usageAccessAvailable = PermissionUtils.hasUsageStatsAccess(this)
        val notification = notificationHelper.buildOngoingSessionNotification(
            gameName = gameName,
            usageAccessAvailable = usageAccessAvailable,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                BoostNotificationHelper.NOTIFICATION_ID_SESSION,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(BoostNotificationHelper.NOTIFICATION_ID_SESSION, notification)
        }

        monitorJob = serviceScope.launch {
            val profile = profileRepository.getProfile(profileId)
                ?: profileRepository.getDefaultProfile()
            activeProfile = profile

            val initialBattery = telemetryRepository.readBattery()
            val initialThermal = telemetryRepository.readThermal()
            val initialMemory = memoryRepository.readSnapshot()
            latestThermalLevel = initialThermal.level
            if (initialMemory.totalBytes > 0L) {
                recordSessionMemorySample(tOffsetSec = 0, availableMb = initialMemory.availableMb)
            }

            startBatteryPercent = initialBattery.percent
            currentBatteryPercent = initialBattery.percent
            recordTemperatureSample(initialBattery.temperatureC)

            val currentSnapshot = preferencesRepository.getSavedSettingsSnapshot()
            preferencesRepository.saveSettingsSnapshot(
                currentSnapshot.copy(
                    activeSessionActive = true,
                    activePackageName = packageName,
                    activeSessionStartedAt = sessionStartedAtMs,
                    activeMemoryFreedMb = freedMb,
                    activeStartBatteryPercent = startBatteryPercent,
                ),
            )

            if (profile.keepScreenOn) {
                acquireKeepScreenOnWakeLock()
            }

            if (profile.floatingStats) {
                floatingOverlayController.show(keepScreenOn = profile.keepScreenOn)
            } else {
                floatingOverlayController.hide()
            }

            activeSessionHolder.setSession(
                ActiveSessionState(
                    isActive = true,
                    packageName = packageName,
                    gameName = gameName,
                    profile = profile,
                    startedAtMs = sessionStartedAtMs,
                    memoryFreedMb = freedMb,
                    peakTempC = peakTempC,
                    usageAccessAvailable = usageAccessAvailable,
                ),
            )
            analyticsTracker.logSessionStarted(
                profileType = if (profile.isDefault) "default" else "custom",
                usageAccessAvailable = usageAccessAvailable,
                floatingStatsEnabled = profile.floatingStats,
            )
            activeSessionHolder.updateTelemetry {
                it.copy(memory = initialMemory, battery = initialBattery)
            }

            launch {
                telemetryRepository.observeBattery().collect { battery ->
                    currentBatteryPercent = battery.percent
                    activeSessionHolder.updateTelemetry { it.copy(battery = battery) }
                    evaluateBatteryAlert(battery.percent, battery.isCharging)
                }
            }

            launch {
                telemetryRepository.observeThermal().collect { thermal ->
                    latestThermalLevel = thermal.level
                    recordTemperatureSample(thermal.batteryTempC)
                    evaluateThermalAlert(thermal.batteryTempC, thermal.level)
                }
            }

            val memorySamplingSource = if (profile.floatingStats) {
                MemorySamplingSource.OVERLAY
            } else {
                MemorySamplingSource.ACTIVE_SESSION
            }
            launch {
                memoryRepository.observeMemory(memorySamplingSource).collect { memory ->
                    activeSessionHolder.updateTelemetry { it.copy(memory = memory) }
                    if (
                        profile.floatingStats &&
                        memory.totalBytes > 0L &&
                        memory.pressure == MemoryPressure.CRITICAL &&
                        !criticalMemoryHintShown
                    ) {
                        criticalMemoryHintShown = true
                        activeSessionHolder.updateSession { it.copy(showCriticalMemoryHint = true) }
                    }
                }
            }

            launch {
                while (isActive && !isEnding.get()) {
                    delay(SESSION_MEMORY_SAMPLE_INTERVAL_MS)
                    if (isEnding.get()) break
                    val snap = memoryRepository.snapshots.value.let { current ->
                        if (current.totalBytes > 0L) current else memoryRepository.readSnapshot()
                    }
                    if (snap.totalBytes > 0L) {
                        val offsetSec = ((System.currentTimeMillis() - sessionStartedAtMs) / 1_000L)
                            .toInt()
                            .coerceAtLeast(0)
                        recordSessionMemorySample(tOffsetSec = offsetSec, availableMb = snap.availableMb)
                    }
                }
            }

            if (profile.floatingStats) {
                liveNetworkJob = launch {
                    telemetryRepository.observeLiveNetwork(
                        hostFlow = flowOf(profile.pingHost),
                        intervalMs = 3_000L,
                    ).collect { network ->
                        activeSessionHolder.updateTelemetry { it.copy(network = network) }
                    }
                }
            }

            if (usageAccessAvailable) {
                monitorForegroundExit(targetPackage = packageName)
            }
        }
    }

    private suspend fun monitorForegroundExit(targetPackage: String) {
        // Give the target game time to launch and enter foreground before checking exits.
        delay(LAUNCH_GRACE_MS)

        var lastQueryStartMs = sessionStartedAtMs
        var seenGameInForeground = false
        var consecutiveNonGamePolls = 0

        while (serviceScope.isActive && !isEnding.get()) {
            val nowMs = System.currentTimeMillis()
            val foregroundPkg = foregroundAppDetector.detectForegroundPackage(lastQueryStartMs)
            lastQueryStartMs = (nowMs - 5_000L).coerceAtLeast(sessionStartedAtMs)

            if (foregroundPkg != null) {
                if (foregroundPkg == targetPackage) {
                    seenGameInForeground = true
                    consecutiveNonGamePolls = 0
                } else if (seenGameInForeground || nowMs - sessionStartedAtMs > FORCE_DETECT_MS) {
                    consecutiveNonGamePolls++
                    if (consecutiveNonGamePolls >= EXIT_CONFIRM_POLLS) {
                        endSession(postSummary = true, stopReason = "auto_exit")
                        return
                    }
                }
            }

            delay(FOREGROUND_POLL_INTERVAL_MS)
        }
    }

    private fun recordTemperatureSample(tempC: Float) {
        if (tempC <= 0f) return
        tempSumC += tempC.toDouble()
        tempSampleCount++
        if (tempC > peakTempC) {
            peakTempC = tempC
            activeSessionHolder.updateSession { it.copy(peakTempC = peakTempC) }
        }
    }

    private fun evaluateThermalAlert(tempC: Float, thermalLevel: ThermalLevel) {
        val profile = activeProfile
        if (!profile.overheatAlert) return

        val crossedThreshold = tempC >= profile.overheatTempC.toFloat() ||
            thermalLevel >= ThermalLevel.SEVERE

        if (crossedThreshold) {
            activeSessionHolder.updateSession { it.copy(overheatWarningTempC = tempC) }
            if (!overheatAlertPosted) {
                overheatAlertPosted = true
                notificationHelper.postOverheatWarning(
                    tempC = tempC,
                    thresholdC = profile.overheatTempC,
                )
            }
        } else if (tempC > 0f && tempC <= profile.overheatTempC - 2f && thermalLevel < ThermalLevel.SEVERE) {
            overheatAlertPosted = false
            activeSessionHolder.updateSession { it.copy(overheatWarningTempC = null) }
        }
    }

    private fun evaluateBatteryAlert(percent: Int, isCharging: Boolean) {
        val profile = activeProfile
        if (!profile.lowBatteryAlert || percent <= 0) return

        if (percent <= profile.lowBatteryPercent && !isCharging) {
            activeSessionHolder.updateSession { it.copy(lowBatteryWarningPercent = percent) }
            if (!lowBatteryAlertPosted) {
                lowBatteryAlertPosted = true
                notificationHelper.postLowBatteryWarning(percent = percent)
            }
        } else if (isCharging || percent >= profile.lowBatteryPercent + 5) {
            lowBatteryAlertPosted = false
            activeSessionHolder.updateSession { it.copy(lowBatteryWarningPercent = null) }
        }
    }

    private fun recordSessionMemorySample(tOffsetSec: Int, availableMb: Long) {
        synchronized(samplesLock) {
            sessionMemorySamples += SessionMemorySample(
                sessionId = 0L,
                tOffsetSec = tOffsetSec,
                availableMb = availableMb,
            )
        }
    }

    private fun triggerManualOverlayCleanup() {
        if (isEnding.get() || activePackageName.isBlank()) return
        if (overlayCleanJob?.isActive == true) return

        overlayCleanJob = serviceScope.launch {
            activeSessionHolder.updateSession {
                it.copy(
                    isCleaningMemoryFromOverlay = true,
                    overlayCleanupStatusMessage = null,
                )
            }
            val outcome = runCatching {
                memoryCleaner(
                    aggressiveness = activeProfile.cleanupAggressiveness,
                    trigger = CleanupTrigger.MANUAL,
                    targetGamePackageName = activePackageName,
                )
            }.getOrNull()

            val statusText = when (outcome) {
                is CleanupOutcome.Completed -> {
                    val result = outcome.result
                    if (result.freedMb > 0L) {
                        memoryFreedMb += result.freedMb
                        activeSessionHolder.updateSession { it.copy(memoryFreedMb = memoryFreedMb) }
                    }
                    activeSessionHolder.updateTelemetry { it.copy(memory = result.after) }
                    when {
                        result.freedMb > 0L -> "Freed ${FormatUtils.formatMemoryAmountMb(result.freedMb)}"
                        result.androidBackgroundKillRestricted -> "Restricted on Android 14+"
                        else -> "Already lean · ${result.freedMb} MB"
                    }
                }
                is CleanupOutcome.Cooldown -> outcome.message
                is CleanupOutcome.AlreadyCleanedForSession, null -> "Already cleaned"
            }

            activeSessionHolder.updateSession {
                it.copy(
                    isCleaningMemoryFromOverlay = false,
                    overlayCleanupStatusMessage = statusText,
                )
            }
            delay(OVERLAY_HINT_RESULT_DISPLAY_MS)
            activeSessionHolder.updateSession {
                it.copy(
                    showCriticalMemoryHint = false,
                    overlayCleanupStatusMessage = null,
                )
            }
        }
    }

    private fun cancelSession() {
        if (!isEnding.compareAndSet(false, true)) return
        monitorJob?.cancel()
        liveNetworkJob?.cancel()
        liveNetworkJob = null
        overlayCleanJob?.cancel()
        overlayCleanJob = null
        synchronized(samplesLock) {
            sessionMemorySamples.clear()
        }
        releaseKeepScreenOnWakeLock()
        floatingOverlayController.hide()
        activeSessionHolder.reset()

        serviceScope.launch(NonCancellable + Dispatchers.IO) {
            runCatching { restoreSystemSettingsUseCase() }
            withContext(Dispatchers.Main.immediate) {
                ServiceCompat.stopForeground(
                    this@SessionMonitorService,
                    ServiceCompat.STOP_FOREGROUND_REMOVE,
                )
                stopSelf()
            }
        }
    }

    private fun endSession(postSummary: Boolean, stopReason: String = "stopped") {
        if (!isEnding.compareAndSet(false, true)) return
        monitorJob?.cancel()
        liveNetworkJob?.cancel()
        liveNetworkJob = null
        overlayCleanJob?.cancel()
        overlayCleanJob = null

        val samplesCopy = synchronized(samplesLock) {
            val copy = sessionMemorySamples.toList()
            sessionMemorySamples.clear()
            copy
        }

        val packageName = activePackageName
        val gameName = activeGameName
        val startedAt = sessionStartedAtMs
        val endedAt = System.currentTimeMillis()
        val freedMb = memoryFreedMb
        val avgTemp = if (tempSampleCount > 0) {
            (tempSumC / tempSampleCount).toFloat()
        } else {
            telemetryRepository.readBattery().temperatureC
        }
        val peak = maxOf(peakTempC, avgTemp)
        val batteryDrop = (startBatteryPercent - currentBatteryPercent).coerceAtLeast(0)

        releaseKeepScreenOnWakeLock()
        floatingOverlayController.hide()
        activeSessionHolder.reset()

        val durationMs = (endedAt - startedAt).coerceAtLeast(0L)
        if (packageName.isNotBlank() && startedAt > 0L) {
            analyticsTracker.logSessionStopped(
                durationSec = durationMs / 1_000L,
                batteryDropPercent = batteryDrop,
                memoryFreedMb = freedMb,
                peakTempC = peak,
                stopReason = stopReason,
            )
        }

        serviceScope.launch(NonCancellable + Dispatchers.IO) {
            if (packageName.isNotBlank() && startedAt > 0L) {
                runCatching {
                    val sessionId = sessionRepository.recordSession(
                        Session(
                            packageName = packageName,
                            startedAt = startedAt,
                            endedAt = endedAt,
                            avgTempC = avgTemp,
                            batteryDropPercent = batteryDrop,
                            memoryFreedMb = freedMb,
                        ),
                    )
                    if (sessionId > 0L && samplesCopy.isNotEmpty()) {
                        memoryRepository.saveSessionMemorySamples(
                            sessionId = sessionId,
                            samples = samplesCopy,
                        )
                    }
                }
            }
            runCatching { restoreSystemSettingsUseCase() }

            if (postSummary && gameName.isNotBlank()) {
                notificationHelper.postSessionSummary(
                    gameName = gameName,
                    durationMs = durationMs,
                    peakTempC = peak,
                )
            }

            withContext(Dispatchers.Main.immediate) {
                ServiceCompat.stopForeground(
                    this@SessionMonitorService,
                    ServiceCompat.STOP_FOREGROUND_REMOVE,
                )
                stopSelf()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun acquireKeepScreenOnWakeLock() {
        releaseKeepScreenOnWakeLock()
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        runCatching {
            val lock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ON_AFTER_RELEASE,
                "BoostX:SessionKeepScreenOn",
            )
            lock.setReferenceCounted(false)
            lock.acquire(MAX_WAKELOCK_MS)
            wakeLock = lock
        }
    }

    private fun releaseKeepScreenOnWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        val isRunningPressure =
            level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW &&
                level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        val isBackgroundOrComplete = level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND

        if (::appIconSource.isInitialized) {
            if (isRunningPressure || isBackgroundOrComplete || level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                appIconSource.clearCache()
            } else if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE) {
                appIconSource.trimToHalf()
            }
        }
        if (isRunningPressure || isBackgroundOrComplete) {
            // Stop non-essential network polling when the system reports memory pressure.
            liveNetworkJob?.cancel()
            liveNetworkJob = null
        }
        if (::memoryRepository.isInitialized) {
            memoryRepository.onTrimMemory(level)
        }
    }

    @Suppress("DEPRECATION")
    override fun onLowMemory() {
        super.onLowMemory()
        if (::appIconSource.isInitialized) {
            appIconSource.clearCache()
        }
        liveNetworkJob?.cancel()
        liveNetworkJob = null
        if (::memoryRepository.isInitialized) {
            memoryRepository.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        }
    }

    override fun onDestroy() {
        releaseKeepScreenOnWakeLock()
        floatingOverlayController.hide()
        if (!isEnding.getAndSet(true)) {
            activeSessionHolder.reset()
            CoroutineScope(NonCancellable + Dispatchers.IO).launch {
                runCatching { restoreSystemSettingsUseCase() }
            }
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_SESSION = "com.boostx.app.action.START_SESSION"
        const val ACTION_STOP_SESSION = "com.boostx.app.action.STOP_SESSION"
        const val ACTION_CANCEL_SESSION = "com.boostx.app.action.CANCEL_SESSION"
        const val ACTION_CLEAN_MEMORY_NOW = "com.boostx.app.action.CLEAN_MEMORY_NOW"

        private const val EXTRA_PACKAGE_NAME = "extra_package_name"
        private const val EXTRA_GAME_NAME = "extra_game_name"
        private const val EXTRA_PROFILE_ID = "extra_profile_id"
        private const val EXTRA_MEMORY_FREED_MB = "extra_memory_freed_mb"

        private const val LAUNCH_GRACE_MS = 8_000L
        private const val FORCE_DETECT_MS = 20_000L
        private const val FOREGROUND_POLL_INTERVAL_MS = 2_000L
        private const val SESSION_MEMORY_SAMPLE_INTERVAL_MS = 10_000L
        private const val OVERLAY_HINT_RESULT_DISPLAY_MS = 3_000L
        private const val EXIT_CONFIRM_POLLS = 2
        private const val MAX_WAKELOCK_MS = 4 * 60 * 60 * 1_000L

        fun startIntent(
            context: Context,
            packageName: String,
            gameName: String,
            profileId: Long,
            memoryFreedMb: Long,
        ): Intent = Intent(context, SessionMonitorService::class.java).apply {
            action = ACTION_START_SESSION
            putExtra(EXTRA_PACKAGE_NAME, packageName)
            putExtra(EXTRA_GAME_NAME, gameName)
            putExtra(EXTRA_PROFILE_ID, profileId)
            putExtra(EXTRA_MEMORY_FREED_MB, memoryFreedMb)
        }

        fun stopIntent(context: Context): Intent =
            Intent(context, SessionMonitorService::class.java).apply {
                action = ACTION_STOP_SESSION
            }

        fun cancelIntent(context: Context): Intent =
            Intent(context, SessionMonitorService::class.java).apply {
                action = ACTION_CANCEL_SESSION
            }

        fun cleanNowIntent(context: Context): Intent =
            Intent(context, SessionMonitorService::class.java).apply {
                action = ACTION_CLEAN_MEMORY_NOW
            }
    }
}
