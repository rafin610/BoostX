package com.boostx.app.data.source

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.boostx.app.domain.model.MemoryCleanupResult
import com.boostx.app.domain.model.MemorySnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Singleton
class MemoryInfoSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : MemoryDataSource {
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    fun readSnapshot(): MemorySnapshot = readFastSnapshot()

    override fun readFastSnapshot(): MemorySnapshot {
        val manager = activityManager ?: return MemorySnapshot.Empty
        val memInfo = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memInfo)

        val total = memInfo.totalMem.coerceAtLeast(0L)
        val avail = memInfo.availMem.coerceIn(0L, total)
        val used = (total - avail).coerceAtLeast(0L)
        val usedPercent = if (total > 0L) {
            (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        return MemorySnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            usedPercent = usedPercent,
            lowMemory = memInfo.lowMemory,
            thresholdBytes = memInfo.threshold.coerceAtLeast(0L),
        )
    }

    override suspend fun readDetailedSnapshot(): MemorySnapshot = withContext(Dispatchers.IO) {
        val manager = activityManager
        val memInfo = if (manager != null) {
            ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        } else {
            null
        }
        val proc = ProcMemInfoParser.readProcMemInfo()

        if (memInfo == null && proc == null) {
            return@withContext MemorySnapshot.Empty
        }

        val total = memInfo?.totalMem?.takeIf { it > 0L }
            ?: proc?.memTotalKb?.let { kb -> kb * BYTES_PER_KB }
            ?: 0L
        val rawAvailFromProc = proc?.memAvailableKb?.let { kb -> kb * BYTES_PER_KB }
        val rawAvail = rawAvailFromProc ?: memInfo?.availMem ?: 0L
        val avail = if (total > 0L) rawAvail.coerceIn(0L, total) else rawAvail.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)
        val usedPercent = if (total > 0L) {
            (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        MemorySnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            usedPercent = usedPercent,
            lowMemory = memInfo?.lowMemory ?: false,
            thresholdBytes = memInfo?.threshold?.coerceAtLeast(0L) ?: 0L,
            cachedMb = proc?.cachedKb?.div(KB_PER_MB),
            swapTotalMb = proc?.swapTotalKb?.div(KB_PER_MB),
            swapFreeMb = proc?.swapFreeKb?.div(KB_PER_MB),
            ownFootprintMb = readOwnFootprintMbSync(),
            fromProcMemInfo = proc?.memAvailableKb != null,
        )
    }

    override suspend fun readOwnFootprintMb(): Long? = withContext(Dispatchers.IO) {
        readOwnFootprintMbSync()
    }

    private fun readOwnFootprintMbSync(): Long? = runCatching {
        val debugInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(debugInfo)
        val pssKb = debugInfo.totalPss.toLong()
        if (pssKb <= 0L) {
            null
        } else {
            (pssKb / 1024.0).roundToLong().coerceAtLeast(1L)
        }
    }.getOrNull()

    fun observeMemory(intervalMs: Long = 2_000L): Flow<MemorySnapshot> = flow {
        while (currentCoroutineContext().isActive) {
            emit(readDetailedSnapshot())
            delay(intervalMs)
        }
    }.flowOn(Dispatchers.IO)

    suspend fun freeBackgroundMemory(
        excludedPackages: Set<String> = emptySet(),
    ): MemoryCleanupResult = withContext(Dispatchers.Default) {
        val manager = activityManager
        val before = readDetailedSnapshot()
        if (manager == null) {
            return@withContext MemoryCleanupResult(
                before = before,
                after = before,
                freedBytes = 0L,
                freedMb = 0L,
                processesSignaled = 0,
            )
        }

        val candidates = collectKillablePackages(excludedPackages + context.packageName)
        var signaled = 0
        for (pkg in candidates) {
            val succeeded = runCatching {
                manager.killBackgroundProcesses(pkg)
            }.isSuccess
            if (succeeded) {
                signaled++
            }
        }

        // Allow Android's process reaper a brief moment to reclaim pages before measuring again.
        delay(220L)

        val after = readDetailedSnapshot()
        val freedBytes = (after.availableBytes - before.availableBytes).coerceAtLeast(0L)
        val freedMb = freedBytes / (1024L * 1024L)

        MemoryCleanupResult(
            before = before,
            after = after,
            freedBytes = freedBytes,
            freedMb = freedMb,
            processesSignaled = signaled,
        )
    }

    @Suppress("DEPRECATION")
    private fun collectKillablePackages(excluded: Set<String>): Set<String> {
        val packages = LinkedHashSet<String>()

        activityManager?.runningAppProcesses?.forEach { proc ->
            if (proc.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                proc.pkgList?.forEach { pkg ->
                    if (pkg !in excluded) {
                        packages += pkg
                    }
                }
            }
        }

        runCatching {
            val pm = context.packageManager
            val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                pm.getInstalledApplications(0)
            }
            for (app in apps) {
                if (app.packageName in excluded) continue
                val isPersistent = (app.flags and ApplicationInfo.FLAG_PERSISTENT) != 0
                val isCoreSystem =
                    (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (app.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                if (!isPersistent && !isCoreSystem) {
                    packages += app.packageName
                }
            }
        }

        return packages
    }

    private companion object {
        const val BYTES_PER_KB = 1024L
        const val KB_PER_MB = 1024L
    }
}
