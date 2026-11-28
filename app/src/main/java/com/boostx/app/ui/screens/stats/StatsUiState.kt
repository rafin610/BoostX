package com.boostx.app.ui.screens.stats

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.domain.model.SessionMemorySample

@Immutable
data class DailyPlayStat(
    val dayLabel: String,
    val fullDayName: String,
    val durationMs: Long,
    val hoursFloat: Float,
    val isHighest: Boolean,
)

@Immutable
data class GamePlayStat(
    val packageName: String,
    val name: String,
    val durationMs: Long,
    val progressFraction: Float,
    val icon: ImageBitmap? = null,
)

@Immutable
data class RecentSessionStat(
    val id: Long,
    val packageName: String,
    val gameName: String,
    val startedAtMs: Long,
    val durationMs: Long,
    val avgTempC: Float?,
    val batteryDropPercent: Int,
    val memoryFreedMb: Long,
    val memorySamples: List<SessionMemorySample> = emptyList(),
    val icon: ImageBitmap? = null,
)

@Immutable
data class StatsUiState(
    val sessionCount: Int = 0,
    val averageTempC: Float? = null,
    val averageMemoryFreedMb: Long? = null,
    val weeklyDays: List<DailyPlayStat> = emptyList(),
    val weeklyTotalMs: Long = 0L,
    val byGame: List<GamePlayStat> = emptyList(),
    val recentSessions: List<RecentSessionStat> = emptyList(),
)
