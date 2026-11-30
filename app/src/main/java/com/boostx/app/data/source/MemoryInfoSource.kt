package com.boostx.app.data.source

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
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

        // Keep total and available measurements consistent within the chosen source when both
        // /proc/meminfo fields exist, falling back cleanly to ActivityManager.MemoryInfo.
        val procTotalBytes = proc?.memTotalKb?.takeIf { it > 0L }?.times(BYTES_PER_KB)
        val procAvailBytes = proc?.memAvailableKb?.takeIf { it >= 0L }?.times(BYTES_PER_KB)
        val amTotalBytes = memInfo?.totalMem?.takeIf { it > 0L }
        val amAvailBytes = memInfo?.availMem?.takeIf { it >= 0L }

        val (total, rawAvail, usesProc) = when {
            procTotalBytes != null && procAvailBytes != null ->
                Triple(procTotalBytes, procAvailBytes, true)
            amTotalBytes != null && procAvailBytes != null ->
                Triple(amTotalBytes, procAvailBytes, true)
            amTotalBytes != null && amAvailBytes != null ->
                Triple(amTotalBytes, amAvailBytes, false)
            else ->
                Triple(
                    amTotalBytes ?: procTotalBytes ?: 0L,
                    amAvailBytes ?: procAvailBytes ?: 0L,
                    procAvailBytes != null,
                )
        }

        val avail = if (total > 0L) rawAvail.coerceIn(0L, total) else rawAvail.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)
        val usedPercent = if (total > 0L) {
            (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val thresholdBytes = memInfo?.threshold?.coerceAtLeast(0L) ?: 0L
        val lowMemory = memInfo?.lowMemory ?: (thresholdBytes > 0L && avail <= thresholdBytes)

        MemorySnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            usedPercent = usedPercent,
            lowMemory = lowMemory,
            thresholdBytes = thresholdBytes,
            cachedMb = proc?.cachedKb?.div(KB_PER_MB),
            swapTotalMb = proc?.swapTotalKb?.div(KB_PER_MB),
            swapFreeMb = proc?.swapFreeKb?.div(KB_PER_MB),
            ownFootprintMb = readOwnFootprintMbSync(),
            fromProcMemInfo = usesProc,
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

    private companion object {
        const val BYTES_PER_KB = 1024L
        const val KB_PER_MB = 1024L
    }
}
