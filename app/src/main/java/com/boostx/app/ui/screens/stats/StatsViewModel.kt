package com.boostx.app.ui.screens.stats

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.Session
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class StatsViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    gameRepository: GameRepository,
    memoryRepository: MemoryRepository,
    private val appIconLoader: AppIconLoader,
) : ViewModel() {

    private val iconsMap = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())

    private val sessionsAndGamesFlow = combine(
        sessionRepository.observeAllSessions(),
        gameRepository.observeGames(),
    ) { sessions, games ->
        sessions to games
    }

    val uiState: StateFlow<StatsUiState> = combine(
        sessionsAndGamesFlow,
        memoryRepository.observeAllSessionMemorySamples(),
        iconsMap,
    ) { (sessions, games), allSamples, icons ->
        buildStatsUiState(
            sessions = sessions,
            games = games,
            samplesBySessionId = allSamples.groupBy { it.sessionId },
            icons = icons,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = buildStatsUiState(
            sessions = emptyList(),
            games = emptyList(),
            samplesBySessionId = emptyMap(),
            icons = emptyMap(),
        ),
    )

    init {
        viewModelScope.launch {
            sessionsAndGamesFlow.collect { (sessions, games) ->
                val packages = (sessions.map { it.packageName } + games.map { it.packageName }).distinct()
                val current = iconsMap.value
                packages.filter { it !in current }.forEach { pkg ->
                    appIconLoader.loadIcon(pkg)?.let { bitmap ->
                        iconsMap.update { existing -> existing + (pkg to bitmap) }
                    }
                }
            }
        }
    }

    private fun buildStatsUiState(
        sessions: List<Session>,
        games: List<Game>,
        samplesBySessionId: Map<Long, List<SessionMemorySample>>,
        icons: Map<String, ImageBitmap>,
    ): StatsUiState {
        val validTemps = sessions.map { it.avgTempC }.filter { it > 0f }
        val avgTemp = if (validTemps.isNotEmpty()) {
            validTemps.average().toFloat()
        } else {
            null
        }
        val avgFreed = if (sessions.isNotEmpty()) {
            sessions.map { it.memoryFreedMb }.average().roundToLong()
        } else {
            null
        }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val weekStart = today.minusDays(6)

        val durationByDate = HashMap<LocalDate, Long>()
        for (session in sessions) {
            val date = Instant.ofEpochMilli(session.startedAt).atZone(zone).toLocalDate()
            if (!date.isBefore(weekStart) && !date.isAfter(today)) {
                durationByDate[date] = (durationByDate[date] ?: 0L) + session.durationMs
            }
        }

        val rawDays = (0L..6L).map { offset ->
            val date = weekStart.plusDays(offset)
            val durationMs = durationByDate[date] ?: 0L
            val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            val initial = dayName.firstOrNull()?.uppercaseChar()?.toString() ?: ""
            Triple(initial, dayName, durationMs)
        }
        val maxDayDuration = rawDays.maxOfOrNull { it.third } ?: 0L
        val weeklyDays = rawDays.map { (initial, fullName, durationMs) ->
            DailyPlayStat(
                dayLabel = initial,
                fullDayName = fullName,
                durationMs = durationMs,
                hoursFloat = durationMs.toFloat() / 3_600_000f,
                isHighest = maxDayDuration > 0L && durationMs == maxDayDuration,
            )
        }
        val weeklyTotalMs = weeklyDays.sumOf { it.durationMs }

        val gamesByPkg = games.associateBy { it.packageName }
        val durationByGame = HashMap<String, Long>()
        for (session in sessions) {
            durationByGame[session.packageName] =
                (durationByGame[session.packageName] ?: 0L) + session.durationMs
        }
        for (game in games) {
            if (game.totalPlayMs > 0L && game.packageName !in durationByGame) {
                durationByGame[game.packageName] = game.totalPlayMs
            }
        }

        val sortedGameEntries = durationByGame.entries
            .filter { it.value > 0L }
            .sortedByDescending { it.value }
        val maxGameDuration = sortedGameEntries.firstOrNull()?.value ?: 0L

        val byGame = sortedGameEntries.map { (pkg, durationMs) ->
            val game = gamesByPkg[pkg]
            GamePlayStat(
                packageName = pkg,
                name = game?.name ?: pkg,
                durationMs = durationMs,
                progressFraction = if (maxGameDuration > 0L) {
                    (durationMs.toFloat() / maxGameDuration.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                },
                icon = icons[pkg] ?: appIconLoader.getCachedIcon(pkg),
            )
        }

        val recentSessions = sessions
            .sortedByDescending { it.startedAt }
            .take(RECENT_SESSIONS_LIMIT)
            .map { session ->
                RecentSessionStat(
                    id = session.id,
                    packageName = session.packageName,
                    gameName = gamesByPkg[session.packageName]?.name ?: session.packageName,
                    startedAtMs = session.startedAt,
                    durationMs = session.durationMs,
                    avgTempC = session.avgTempC.takeIf { it > 0f },
                    batteryDropPercent = session.batteryDropPercent,
                    memoryFreedMb = session.memoryFreedMb,
                    memorySamples = samplesBySessionId[session.id].orEmpty().sortedBy { it.tOffsetSec },
                    icon = icons[session.packageName] ?: appIconLoader.getCachedIcon(session.packageName),
                )
            }

        return StatsUiState(
            sessionCount = sessions.size,
            averageTempC = avgTemp,
            averageMemoryFreedMb = avgFreed,
            weeklyDays = weeklyDays,
            weeklyTotalMs = weeklyTotalMs,
            byGame = byGame,
            recentSessions = recentSessions,
        )
    }

    private companion object {
        const val RECENT_SESSIONS_LIMIT = 10
    }
}
