package com.boostx.app.data.source

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.ActivityManager
import android.app.WallpaperManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.AlarmClock
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import android.view.accessibility.AccessibilityManager
import android.view.inputmethod.InputMethodManager
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.RecentAppUsageItem
import com.boostx.app.domain.model.RecentAppsUsageResult
import com.boostx.app.domain.model.UsageTimestampsResult
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.service.ForegroundAppDetector
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowWallMs(): Long = System.currentTimeMillis()
    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
}

@Singleton
class AndroidMemoryCleanupGateway @Inject constructor(
    @ApplicationContext private val context: Context,
    private val foregroundAppDetector: ForegroundAppDetector,
) : MemoryCleanupGateway {

    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    override fun isBackgroundKillRestrictedByPlatform(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    override suspend fun getLaunchableApps(): List<CleanableAppCandidate> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = queryActivities(pm, launcherIntent)
            val smsPackages = resolvePackagesForIntent(
                pm,
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            )
            val seen = HashSet<String>()
            val results = ArrayList<CleanableAppCandidate>(resolveInfos.size)

            for (info in resolveInfos) {
                val appInfo = info.activityInfo?.applicationInfo ?: continue
                val pkg = appInfo.packageName ?: continue
                if (!seen.add(pkg)) continue

                val label = runCatching {
                    info.loadLabel(pm).toString().trim()
                }.getOrNull().orEmpty().ifEmpty { pkg }

                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (appInfo.flags and ApplicationInfo.FLAG_PERSISTENT) != 0

                val isKeepDefault = !isSystem && isKeepDefaultApp(
                    appInfo = appInfo,
                    packageName = pkg,
                    smsPackages = smsPackages,
                )

                results += CleanableAppCandidate(
                    packageName = pkg,
                    name = label,
                    isSystemApp = isSystem,
                    isLaunchable = true,
                    isKeepDefaultCategory = isKeepDefault,
                )
            }

            results.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
            results
        }

    override suspend fun getBuiltInProtectedPackages(): Set<String> = withContext(Dispatchers.IO) {
        val protected = LinkedHashSet<String>()
        val pm = context.packageManager

        // Always protect BoostX itself.
        protected += context.packageName

        // Protect all launchers (default and installed home apps).
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        protected += resolvePackagesForIntent(pm, homeIntent)

        // Protect default IME and enabled keyboards.
        runCatching {
            val defaultIme = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD,
            )
            if (!defaultIme.isNullOrBlank()) {
                ComponentName.unflattenFromString(defaultIme)?.packageName?.let { pkg ->
                    protected += pkg
                }
            }
        }
        runCatching {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.enabledInputMethodList?.forEach { info ->
                info.packageName?.takeIf { it.isNotBlank() }?.let { protected += it }
            }
        }

        // Protect default dialer and dial handlers.
        runCatching {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            telecom?.defaultDialerPackage?.takeIf { it.isNotBlank() }?.let { protected += it }
        }
        resolveDefaultActivityPackage(pm, Intent(Intent.ACTION_DIAL))?.let { protected += it }

        // Protect default SMS app and SMS handlers.
        runCatching {
            Telephony.Sms.getDefaultSmsPackage(context)
                ?.takeIf { it.isNotBlank() }
                ?.let { protected += it }
        }
        resolveDefaultActivityPackage(
            pm,
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
        )?.let { protected += it }

        // Protect clock and alarm apps.
        protected += resolvePackagesForIntent(pm, Intent(AlarmClock.ACTION_SET_ALARM))
        protected += resolvePackagesForIntent(pm, Intent(AlarmClock.ACTION_SHOW_ALARMS))

        // Protect active accessibility services (screen readers, password managers, assistive tools).
        runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                ?.forEach { serviceInfo ->
                    serviceInfo.resolveInfo?.serviceInfo?.packageName
                        ?.takeIf { it.isNotBlank() }
                        ?.let { protected += it }
                }
        }

        // Protect active live wallpaper provider if set.
        runCatching {
            WallpaperManager.getInstance(context).wallpaperInfo?.packageName
                ?.takeIf { it.isNotBlank() }
                ?.let { protected += it }
        }

        protected
    }

    @Suppress("DEPRECATION")
    override suspend fun getForegroundPackage(nowWallMs: Long): String? =
        withContext(Dispatchers.IO) {
            if (!PermissionUtils.hasUsageStatsAccess(context)) return@withContext null

            val recent = foregroundAppDetector.detectForegroundPackage(
                sinceEpochMs = (nowWallMs - FOREGROUND_EVENT_LOOKBACK_MS).coerceAtLeast(0L),
            )
            if (recent != null) return@withContext recent

            val manager = usageStatsManager ?: return@withContext null
            val stats = runCatching {
                manager.queryUsageStats(
                    UsageStatsManager.INTERVAL_DAILY,
                    (nowWallMs - STATS_DAILY_LOOKBACK_MS).coerceAtLeast(0L),
                    nowWallMs,
                )
            }.getOrNull().orEmpty()

            stats
                .asSequence()
                .filter { !it.packageName.isNullOrBlank() && it.packageName !in TRANSIENT_PACKAGES }
                .maxByOrNull { maxOf(it.lastTimeUsed, it.lastTimeVisible) }
                ?.packageName
        }

    @Suppress("DEPRECATION")
    override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
        withContext(Dispatchers.IO) {
            if (!PermissionUtils.hasUsageStatsAccess(context)) {
                return@withContext UsageTimestampsResult(
                    usageAccessGranted = false,
                    lastUsedByPackageMs = emptyMap(),
                )
            }
            val manager = usageStatsManager ?: return@withContext UsageTimestampsResult(
                usageAccessGranted = false,
                lastUsedByPackageMs = emptyMap(),
            )

            val lastUsed = HashMap<String, Long>()
            val stats = runCatching {
                manager.queryUsageStats(
                    UsageStatsManager.INTERVAL_DAILY,
                    (nowWallMs - STATS_WEEKLY_LOOKBACK_MS).coerceAtLeast(0L),
                    nowWallMs,
                )
            }.getOrNull().orEmpty()

            for (stat in stats) {
                val pkg = stat.packageName ?: continue
                val timestamp = maxOf(stat.lastTimeUsed, stat.lastTimeVisible)
                if (timestamp > 0L) {
                    val prev = lastUsed[pkg] ?: 0L
                    if (timestamp > prev) {
                        lastUsed[pkg] = timestamp
                    }
                }
            }

            // Refine with granular usage events from the last 30 minutes so recently used apps
            // are never misclassified due to UsageStats bucket lag.
            val events = runCatching {
                manager.queryEvents(
                    (nowWallMs - RECENT_EVENT_LOOKBACK_MS).coerceAtLeast(0L),
                    nowWallMs,
                )
            }.getOrNull()

            if (events != null) {
                val event = UsageEvents.Event()
                while (events.hasNextEvent()) {
                    if (!events.getNextEvent(event)) break
                    val pkg = event.packageName ?: continue
                    val isActivityBoundary =
                        event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                            event.eventType == UsageEvents.Event.ACTIVITY_PAUSED ||
                            event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                            event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND
                    if (isActivityBoundary && event.timeStamp > 0L) {
                        val prev = lastUsed[pkg] ?: 0L
                        if (event.timeStamp > prev) {
                            lastUsed[pkg] = event.timeStamp
                        }
                    }
                }
            }

            UsageTimestampsResult(
                usageAccessGranted = true,
                lastUsedByPackageMs = lastUsed,
            )
        }

    override suspend fun getRecentAppsUsage(
        nowWallMs: Long,
        protectedPackages: Set<String>,
        limit: Int,
    ): RecentAppsUsageResult = withContext(Dispatchers.IO) {
        if (!PermissionUtils.hasUsageStatsAccess(context)) {
            return@withContext RecentAppsUsageResult(
                usageAccessGranted = false,
                items = emptyList(),
            )
        }
        val manager = usageStatsManager ?: return@withContext RecentAppsUsageResult(
            usageAccessGranted = false,
            items = emptyList(),
        )

        val candidatesByPkg = getLaunchableApps()
            .asSequence()
            .filter { !it.isSystemApp && it.packageName != context.packageName }
            .associateBy { it.packageName }

        val startOfDayMs = Instant.ofEpochMilli(nowWallMs)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val aggregated = runCatching {
            manager.queryAndAggregateUsageStats(
                minOf(startOfDayMs, nowWallMs - STATS_DAILY_LOOKBACK_MS).coerceAtLeast(0L),
                nowWallMs,
            )
        }.getOrNull().orEmpty()

        val recentEvents = getUsageTimestamps(nowWallMs).lastUsedByPackageMs

        val items = candidatesByPkg.values.mapNotNull { candidate ->
            val stat = aggregated[candidate.packageName]
            val lastFromStats = stat?.let { maxOf(it.lastTimeUsed, it.lastTimeVisible) } ?: 0L
            val lastUsed = maxOf(lastFromStats, recentEvents[candidate.packageName] ?: 0L)
            val foregroundMs = stat?.totalTimeInForeground ?: 0L
            if (lastUsed <= 0L && foregroundMs <= 0L) return@mapNotNull null

            val isRecent = lastUsed > 0L && (nowWallMs - lastUsed) <= RECENTLY_ACTIVE_WINDOW_MS
            RecentAppUsageItem(
                packageName = candidate.packageName,
                appName = candidate.name,
                lastUsedAtMs = lastUsed,
                totalTimeInForegroundMs = foregroundMs.coerceAtLeast(0L),
                isRecentlyActive = isRecent,
                isProtected = candidate.packageName in protectedPackages,
            )
        }
            .sortedWith(
                compareByDescending<RecentAppUsageItem> { it.lastUsedAtMs }
                    .thenByDescending { it.totalTimeInForegroundMs },
            )
            .take(limit)

        RecentAppsUsageResult(
            usageAccessGranted = true,
            items = items,
        )
    }

    @Suppress("DEPRECATION")
    override suspend fun killBackgroundPackage(packageName: String): Boolean =
        withContext(Dispatchers.Default) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                packageName != context.packageName
            ) {
                // Starting in Android 14 (API 34), ActivityManager.killBackgroundProcesses()
                // is restricted to the calling app's own processes and is a no-op for other apps.
                return@withContext false
            }

            val manager = activityManager ?: return@withContext false

            // On Android 10-13 when Usage Access is available, avoid signaling cold apps that
            // have not even run since last reboot.
            if (PermissionUtils.hasUsageStatsAccess(context)) {
                val bootWallMs = (System.currentTimeMillis() - SystemClock.elapsedRealtime())
                    .coerceAtLeast(0L)
                val timestamps = getUsageTimestamps(System.currentTimeMillis()).lastUsedByPackageMs
                val lastUsed = timestamps[packageName] ?: 0L
                val inRunningList = runCatching {
                    manager.runningAppProcesses?.any { proc ->
                        proc.pkgList?.contains(packageName) == true
                    } == true
                }.getOrDefault(false)
                if (!inRunningList && lastUsed < bootWallMs) {
                    return@withContext false
                }
            }

            runCatching {
                manager.killBackgroundProcesses(packageName)
            }.isSuccess
        }

    private fun isKeepDefaultApp(
        appInfo: ApplicationInfo,
        packageName: String,
        smsPackages: Set<String>,
    ): Boolean {
        if (packageName in smsPackages) return true
        if (appInfo.category == ApplicationInfo.CATEGORY_AUDIO ||
            appInfo.category == ApplicationInfo.CATEGORY_MAPS ||
            appInfo.category == ApplicationInfo.CATEGORY_SOCIAL
        ) {
            return true
        }
        return packageName in KNOWN_KEEP_DEFAULT_PACKAGES
    }

    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())

    private fun resolvePackagesForIntent(pm: PackageManager, intent: Intent): Set<String> {
        val packages = LinkedHashSet<String>()
        resolveDefaultActivityPackage(pm, intent)?.let { packages += it }
        queryActivities(pm, intent).forEach { info ->
            info.activityInfo?.packageName?.takeIf { it.isNotBlank() }?.let { packages += it }
        }
        return packages
    }

    private fun resolveDefaultActivityPackage(pm: PackageManager, intent: Intent): String? =
        runCatching {
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolved?.activityInfo?.packageName?.takeIf { it.isNotBlank() }
        }.getOrNull()

    private companion object {
        const val FOREGROUND_EVENT_LOOKBACK_MS = 60L * 60L * 1000L
        const val RECENT_EVENT_LOOKBACK_MS = 30L * 60L * 1000L
        const val STATS_DAILY_LOOKBACK_MS = 25L * 60L * 60L * 1000L
        const val STATS_WEEKLY_LOOKBACK_MS = 7L * 24L * 60L * 60L * 1000L
        const val RECENTLY_ACTIVE_WINDOW_MS = 15L * 60L * 1000L

        val TRANSIENT_PACKAGES = setOf(
            "com.android.systemui",
            "com.google.android.permissioncontroller",
            "com.android.permissioncontroller",
            "com.android.packageinstaller",
        )

        val KNOWN_KEEP_DEFAULT_PACKAGES = setOf(
            // Music / audio
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.apple.android.music",
            "com.soundcloud.android",
            "deezer.android.app",
            "com.aspiro.tidal",
            "com.maxmpz.audioplayer",
            "org.videolan.vlc",
            "in.krosbits.musicolet",
            "com.amazon.mp3",
            // Navigation
            "com.google.android.apps.maps",
            "com.waze",
            "net.osmand",
            "com.sygic.aura",
            "com.here.app.maps",
            // Messaging / communication
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thoughtcrime.securesms",
            "com.discord",
            "com.facebook.orca",
            "com.viber.voip",
            "jp.naver.line.android",
            "com.Slack",
            "com.microsoft.teams",
            "com.tencent.mm",
            "com.kakao.talk",
            "com.snapchat.android",
        )
    }
}
