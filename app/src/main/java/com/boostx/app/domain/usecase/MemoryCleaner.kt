package com.boostx.app.domain.usecase

import android.os.Build
import com.boostx.app.data.di.DefaultDispatcher
import com.boostx.app.data.shizuku.ShizukuCommandValidator
import com.boostx.app.data.source.DumpsysMemInfoParser
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.AppMemoryUsageItem
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.RecentAppsUsageResult
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.util.FormatUtils
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class AppCloseResult(
    val closed: Boolean,
    val usedShizuku: Boolean,
    val message: String,
)

data class TopMemoryUsersResult(
    val items: List<AppMemoryUsageItem>,
    val errorMessage: String? = null,
)

@Singleton
open class MemoryCleaner @Inject constructor(
    private val memoryRepository: MemoryRepository,
    private val cleanupGateway: MemoryCleanupGateway,
    private val shizukuGateway: ShizukuMemoryGateway,
    private val timeProvider: TimeProvider,
    @DefaultDispatcher private val workerDispatcher: CoroutineDispatcher,
    private val analyticsTracker: AnalyticsTracker,
) {
    constructor(
        memoryRepository: MemoryRepository,
        cleanupGateway: MemoryCleanupGateway,
        shizukuGateway: ShizukuMemoryGateway,
        timeProvider: TimeProvider,
        workerDispatcher: CoroutineDispatcher,
    ) : this(
        memoryRepository = memoryRepository,
        cleanupGateway = cleanupGateway,
        shizukuGateway = shizukuGateway,
        timeProvider = timeProvider,
        workerDispatcher = workerDispatcher,
        analyticsTracker = NoOpAnalyticsTracker,
    )

    private val cleanupMutex = Mutex()
    private val cleanedPreLaunchSessionKeys = HashSet<String>()

    @Volatile
    private var lastCompletedElapsedMs: Long? = null

    open suspend operator fun invoke(
        aggressiveness: CleanupAggressiveness = CleanupAggressiveness.BALANCED,
        trigger: CleanupTrigger = CleanupTrigger.MANUAL,
        targetGamePackageName: String? = null,
        sessionGuardKey: String? = null,
    ): CleanupOutcome = cleanupMutex.withLock {
        withContext(workerDispatcher) {
            if (
                trigger == CleanupTrigger.PRE_LAUNCH &&
                !sessionGuardKey.isNullOrBlank() &&
                sessionGuardKey in cleanedPreLaunchSessionKeys
            ) {
                return@withContext CleanupOutcome.AlreadyCleanedForSession(
                    message = "Memory was already cleaned for this session.",
                )
            }

            val cooldownRemainingSec = computeRemainingCooldownSeconds()
            if (cooldownRemainingSec > 0) {
                return@withContext CleanupOutcome.Cooldown(
                    remainingSeconds = cooldownRemainingSec,
                    message = "Just cleaned. Try again in $cooldownRemainingSec s",
                )
            }

            val shizukuActive = shizukuGateway.isReadyAndEnabled()
            val intendedMode = if (shizukuActive) CleanupMode.SHIZUKU else CleanupMode.NORMAL
            analyticsTracker.logCleanupStarted(
                trigger = trigger,
                aggressiveness = aggressiveness,
                mode = intendedMode,
            )

            try {
                val startedWallMs = timeProvider.nowWallMs()
                val startedElapsedMs = timeProvider.elapsedRealtimeMs()

                // Step 1: Baseline — 3 samples over 600 ms, take median availableMb.
                val before = takeMedianSample()

                // Step 2: Build target list with safety protections and aggressiveness filter.
                val allLaunchableApps = cleanupGateway.getLaunchableApps()
                if (allLaunchableApps.isNotEmpty()) {
                    val defaultKeepPackages = allLaunchableApps
                        .asSequence()
                        .filter { it.isKeepDefaultCategory }
                        .map { it.packageName }
                        .toList()
                    memoryRepository.seedKeepListIfNeeded(defaultKeepPackages)
                }

                val keepPackages = memoryRepository.getKeepPackageNames()
                val builtInProtected = cleanupGateway.getBuiltInProtectedPackages()
                val foregroundPackage = cleanupGateway.getForegroundPackage(startedWallMs)
                val usageResult = cleanupGateway.getUsageTimestamps(startedWallMs)

                val usageMissingFallback =
                    !usageResult.usageAccessGranted && aggressiveness != CleanupAggressiveness.STRONG
                val effectiveAggressiveness = if (usageMissingFallback) {
                    CleanupAggressiveness.STRONG
                } else {
                    aggressiveness
                }

                val targets = filterTargets(
                    candidates = allLaunchableApps,
                    builtInProtected = builtInProtected,
                    keepPackages = keepPackages,
                    foregroundPackage = foregroundPackage,
                    targetGamePackage = targetGamePackageName,
                    effectiveAggressiveness = effectiveAggressiveness,
                    lastUsedByPackageMs = usageResult.lastUsedByPackageMs,
                    nowWallMs = startedWallMs,
                )

                val androidBackgroundRestricted =
                    !shizukuActive && cleanupGateway.isBackgroundKillRestrictedByPlatform()

                // When Shizuku is active and dumpsys meminfo reports live processes, focus only
                // on candidate packages that actually have running processes in memory.
                val shizukuRunningPackages: Set<String>? = if (shizukuActive) {
                    val entries = shizukuGateway.queryProcessMemory().getOrNull().orEmpty()
                    if (entries.isNotEmpty()) {
                        entries.mapNotNull { DumpsysMemInfoParser.extractPackageName(it.processName) }
                            .toSet()
                    } else {
                        null
                    }
                } else {
                    null
                }

                val executionTargets = if (shizukuRunningPackages != null) {
                    targets.filter { it.packageName in shizukuRunningPackages }
                } else {
                    targets
                }

                // Step 3: Signal stop/kill with a small spacing delay to avoid system spikes.
                var killedCount = 0
                var shizukuSucceededCount = 0
                if (!androidBackgroundRestricted) {
                    for (index in executionTargets.indices) {
                        val pkg = executionTargets[index].packageName
                        var handled = false
                        if (shizukuActive && ShizukuCommandValidator.isValidPackageName(pkg)) {
                            val stopResult = shizukuGateway.forceStopPackage(pkg)
                            if (stopResult.getOrDefault(false)) {
                                killedCount++
                                shizukuSucceededCount++
                                handled = true
                            } else {
                                // Optional trim attempt + automatic fallback to Normal killBackgroundProcesses
                                shizukuGateway.trimMemory(pkg, "COMPLETE")
                            }
                        }
                        if (!handled && cleanupGateway.killBackgroundPackage(pkg)) {
                            killedCount++
                        }
                        if (index < executionTargets.lastIndex) {
                            delay(PER_PACKAGE_KILL_DELAY_MS)
                        }
                    }
                }

                // Step 4: Wait 1500 ms for process reaper, then measure 3 samples over 600 ms.
                delay(POST_KILL_SETTLE_DELAY_MS)
                val after = takeMedianSample()

                // Step 5: Compute measured delta (may be 0 or negative) and save CleanupRun.
                val availableBeforeMb = before.availableMb
                val availableAfterMb = after.availableMb
                val freedMb = availableAfterMb - availableBeforeMb
                val durationMs = (timeProvider.elapsedRealtimeMs() - startedElapsedMs).coerceAtLeast(0L)

                val previousRun = memoryRepository.getRecentCleanups(limit = 1).firstOrNull()
                val hint = when {
                    androidBackgroundRestricted -> HINT_ANDROID_14_RESTRICTED
                    freedMb <= 0L && previousRun != null && previousRun.freedMb <= 0L -> HINT_NOT_HELPING
                    else -> null
                }

                val mode = if (shizukuActive && (executionTargets.isEmpty() || shizukuSucceededCount > 0)) {
                    CleanupMode.SHIZUKU
                } else {
                    CleanupMode.NORMAL
                }
                memoryRepository.recordCleanupRun(
                    CleanupRun(
                        startedAt = startedWallMs,
                        availableBeforeMb = availableBeforeMb,
                        availableAfterMb = availableAfterMb,
                        freedMb = freedMb,
                        killedCount = killedCount,
                        durationMs = durationMs,
                        mode = mode,
                        aggressiveness = effectiveAggressiveness,
                        trigger = trigger,
                    ),
                )

                lastCompletedElapsedMs = timeProvider.elapsedRealtimeMs()
                if (trigger == CleanupTrigger.PRE_LAUNCH && !sessionGuardKey.isNullOrBlank()) {
                    cleanedPreLaunchSessionKeys += sessionGuardKey
                }

                val verdict = buildVerdict(
                    freedMb = freedMb,
                    availableAfterMb = availableAfterMb,
                    killedCount = killedCount,
                    androidBackgroundKillRestricted = androidBackgroundRestricted,
                )

                val result = CleanupResult(
                    before = before,
                    after = after,
                    availableBeforeMb = availableBeforeMb,
                    availableAfterMb = availableAfterMb,
                    freedMb = freedMb,
                    killedCount = killedCount,
                    durationMs = durationMs,
                    mode = mode,
                    requestedAggressiveness = aggressiveness,
                    effectiveAggressiveness = effectiveAggressiveness,
                    trigger = trigger,
                    verdict = verdict,
                    hint = hint,
                    usageAccessMissingFallback = usageMissingFallback,
                    androidBackgroundKillRestricted = androidBackgroundRestricted,
                )
                analyticsTracker.logCleanupCompleted(result)
                CleanupOutcome.Completed(result)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                analyticsTracker.logCleanupFailed(
                    trigger = trigger,
                    aggressiveness = aggressiveness,
                    mode = intendedMode,
                    reason = error::class.java.simpleName,
                )
                throw error
            }
        }
    }

    suspend fun loadRecentAppsUsage(limit: Int = 12): RecentAppsUsageResult =
        withContext(workerDispatcher) {
            val nowMs = timeProvider.nowWallMs()
            val protectedSet = loadProtectedPackageSet(nowWallMs = nowMs)
            cleanupGateway.getRecentAppsUsage(
                nowWallMs = nowMs,
                protectedPackages = protectedSet,
                limit = limit,
            )
        }

    suspend fun loadTopMemoryUsers(limit: Int = 20): TopMemoryUsersResult = withContext(workerDispatcher) {
        if (!shizukuGateway.isReadyAndEnabled()) {
            return@withContext TopMemoryUsersResult(
                items = emptyList(),
                errorMessage = "Shizuku is not ready.",
            )
        }
        val processResult = shizukuGateway.queryProcessMemory()
        val processEntries = processResult.getOrElse { error ->
            analyticsTracker.logNonFatalError(
                component = "shizuku_dumpsys",
                errorType = error::class.java.simpleName,
            )
            return@withContext TopMemoryUsersResult(
                items = emptyList(),
                errorMessage = "Could not read app memory via Shizuku. Try refreshing.",
            )
        }

        val candidates = cleanupGateway.getLaunchableApps()
        val protectedSet = loadProtectedPackageSet(nowWallMs = timeProvider.nowWallMs())
        val ranked = DumpsysMemInfoParser.aggregateTopMemoryUsers(
            entries = processEntries,
            candidatesByPackage = candidates.associateBy { it.packageName },
            protectedPackages = protectedSet,
            limit = limit,
        )
        TopMemoryUsersResult(items = ranked, errorMessage = null)
    }

    suspend fun closeAppFromTopList(packageName: String): AppCloseResult = withContext(workerDispatcher) {
        if (!ShizukuCommandValidator.isValidPackageName(packageName)) {
            return@withContext AppCloseResult(
                closed = false,
                usedShizuku = false,
                message = "Invalid app package.",
            )
        }

        val candidates = cleanupGateway.getLaunchableApps()
        val candidate = candidates.firstOrNull { it.packageName == packageName }
        val protectedSet = loadProtectedPackageSet(nowWallMs = timeProvider.nowWallMs())
        if (candidate == null || candidate.isSystemApp || packageName in protectedSet) {
            return@withContext AppCloseResult(
                closed = false,
                usedShizuku = false,
                message = "Protected apps cannot be closed.",
            )
        }

        val shizukuClosed = if (shizukuGateway.isReadyAndEnabled()) {
            shizukuGateway.forceStopPackage(packageName).getOrDefault(false)
        } else {
            false
        }

        val closed = if (shizukuClosed) {
            true
        } else {
            cleanupGateway.killBackgroundPackage(packageName)
        }
        memoryRepository.readSnapshot()

        val label = candidate.name
        val message = when {
            shizukuClosed -> "Closed $label via Shizuku."
            closed -> "Shizuku was unavailable; asked background $label to close."
            cleanupGateway.isBackgroundKillRestrictedByPlatform() ->
                "Android ${Build.VERSION.RELEASE} restricts force-stopping $label without Shizuku. Open App info to stop it manually."
            else -> "Could not close $label right now."
        }
        AppCloseResult(
            closed = closed,
            usedShizuku = shizukuClosed,
            message = message,
        )
    }

    private suspend fun loadProtectedPackageSet(nowWallMs: Long): Set<String> {
        val protectedSet = HashSet<String>()
        protectedSet += memoryRepository.getKeepPackageNames()
        protectedSet += cleanupGateway.getBuiltInProtectedPackages()
        cleanupGateway.getForegroundPackage(nowWallMs)
            ?.takeIf { it.isNotBlank() }
            ?.let { protectedSet += it }
        return protectedSet
    }

    suspend fun remainingCooldownSeconds(): Int = computeRemainingCooldownSeconds()

    fun remainingCooldownSecondsFast(): Int {
        val lastElapsed = lastCompletedElapsedMs ?: return 0
        val elapsedSince = timeProvider.elapsedRealtimeMs() - lastElapsed
        return remainingSecondsFromElapsed(elapsedSince)
    }

    private suspend fun computeRemainingCooldownSeconds(): Int {
        val lastElapsed = lastCompletedElapsedMs
        if (lastElapsed != null) {
            val elapsedSince = timeProvider.elapsedRealtimeMs() - lastElapsed
            return remainingSecondsFromElapsed(elapsedSince)
        }

        val latestRun = memoryRepository.getLatestCleanup() ?: return 0
        val finishedWallMs = latestRun.startedAt + latestRun.durationMs
        val elapsedWallMs = timeProvider.nowWallMs() - finishedWallMs
        return remainingSecondsFromElapsed(elapsedWallMs)
    }

    private fun remainingSecondsFromElapsed(elapsedSinceMs: Long): Int {
        if (elapsedSinceMs < 0L || elapsedSinceMs >= COOLDOWN_MS) return 0
        val remainingMs = COOLDOWN_MS - elapsedSinceMs
        return ceil(remainingMs / 1_000.0).toInt().coerceIn(1, 60)
    }

    private suspend fun takeMedianSample(): MemorySnapshot {
        val samples = ArrayList<MemorySnapshot>(MEDIAN_SAMPLE_COUNT)
        for (i in 0 until MEDIAN_SAMPLE_COUNT) {
            samples += memoryRepository.readSnapshot()
            if (i < MEDIAN_SAMPLE_COUNT - 1) {
                delay(SAMPLE_INTERVAL_MS)
            }
        }
        return selectMedianSnapshot(samples)
    }

    companion object {
        const val COOLDOWN_MS = 60_000L
        const val MEDIAN_SAMPLE_COUNT = 3
        const val SAMPLE_INTERVAL_MS = 300L
        const val PER_PACKAGE_KILL_DELAY_MS = 15L
        const val POST_KILL_SETTLE_DELAY_MS = 1_500L

        const val LIGHT_IDLE_THRESHOLD_MS = 24L * 60L * 60L * 1_000L
        const val BALANCED_IDLE_THRESHOLD_MS = 15L * 60L * 1_000L
        const val SMALL_FREED_THRESHOLD_MB = 256L

        const val HINT_NOT_HELPING =
            "Cleanup isn’t helping on this phone right now. Closing apps you don’t need yourself works better."
        const val HINT_ANDROID_14_RESTRICTED =
            "Android 14+ prevents apps from closing other apps in the background without Shizuku. Turn on optional Shizuku mode or close heavy apps in App info."

        fun computeMedian(values: List<Long>): Long {
            if (values.isEmpty()) return 0L
            val sorted = values.sorted()
            val mid = sorted.size / 2
            return if (sorted.size % 2 == 1) {
                sorted[mid]
            } else {
                (sorted[mid - 1] + sorted[mid]) / 2L
            }
        }

        fun selectMedianSnapshot(samples: List<MemorySnapshot>): MemorySnapshot {
            if (samples.isEmpty()) return MemorySnapshot.Empty
            val sorted = samples.sortedBy { it.availableMb }
            return sorted[sorted.size / 2]
        }

        fun filterTargets(
            candidates: List<CleanableAppCandidate>,
            builtInProtected: Set<String>,
            keepPackages: Set<String>,
            foregroundPackage: String?,
            targetGamePackage: String?,
            effectiveAggressiveness: CleanupAggressiveness,
            lastUsedByPackageMs: Map<String, Long>,
            nowWallMs: Long,
        ): List<CleanableAppCandidate> {
            val excluded = HashSet<String>(builtInProtected.size + keepPackages.size + 2)
            excluded += builtInProtected
            excluded += keepPackages
            foregroundPackage?.takeIf { it.isNotBlank() }?.let { excluded += it }
            targetGamePackage?.takeIf { it.isNotBlank() }?.let { excluded += it }

            return candidates.filter { candidate ->
                if (!candidate.isLaunchable || candidate.isSystemApp) return@filter false
                if (candidate.packageName in excluded) return@filter false

                when (effectiveAggressiveness) {
                    CleanupAggressiveness.STRONG -> true
                    CleanupAggressiveness.BALANCED -> {
                        val lastUsed = lastUsedByPackageMs[candidate.packageName]
                        lastUsed == null || lastUsed <= 0L ||
                            (nowWallMs - lastUsed) >= BALANCED_IDLE_THRESHOLD_MS
                    }
                    CleanupAggressiveness.LIGHT -> {
                        val lastUsed = lastUsedByPackageMs[candidate.packageName]
                        lastUsed == null || lastUsed <= 0L ||
                            (nowWallMs - lastUsed) >= LIGHT_IDLE_THRESHOLD_MS
                    }
                }
            }
        }

        fun buildVerdict(
            freedMb: Long,
            availableAfterMb: Long,
            killedCount: Int,
            androidBackgroundKillRestricted: Boolean = false,
        ): String = when {
            androidBackgroundKillRestricted -> {
                "Android 14+ restricts background app closing without Shizuku. $availableAfterMb MB currently available."
            }
            freedMb < 0L -> {
                "Other activity used ${-freedMb} MB while checking. $availableAfterMb MB available."
            }
            freedMb == 0L -> {
                if (killedCount == 0) {
                    "Your phone was already running lean. No background apps needed closing."
                } else {
                    "Your phone was already running lean. Freed 0 MB."
                }
            }
            freedMb < SMALL_FREED_THRESHOLD_MB -> {
                if (killedCount == 0) {
                    "Available memory rose by $freedMb MB."
                } else {
                    "Your phone was already running lean. Freed $freedMb MB."
                }
            }
            else -> {
                val formatted = if (freedMb >= 1024L) {
                    "${FormatUtils.formatMbAsGb(freedMb)} GB"
                } else {
                    "$freedMb MB"
                }
                if (killedCount == 0) {
                    "Available memory rose by $formatted."
                } else {
                    val appWord = if (killedCount == 1) "app" else "apps"
                    "Freed $formatted across $killedCount background $appWord."
                }
            }
        }
    }
}
