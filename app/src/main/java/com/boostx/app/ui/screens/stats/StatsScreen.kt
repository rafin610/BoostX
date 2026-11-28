package com.boostx.app.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boostx.app.R
import com.boostx.app.ui.components.BoostXTopBar
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.SessionMemoryTrendChart
import com.boostx.app.ui.components.StatProgressBar
import com.boostx.app.ui.components.StatTile
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.FormatUtils
import java.util.Locale
import kotlin.math.abs

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val avgTempDisplay = uiState.averageTempC?.let {
        FormatUtils.formatTemperatureC(it)
    } ?: "--"

    val (avgFreedValue, avgFreedUnit) = when (val freedMb = uiState.averageMemoryFreedMb) {
        null -> "--" to null
        0L -> "0" to "MB"
        else -> {
            val absMb = abs(freedMb)
            if (absMb <= 101L) {
                freedMb.toString() to "MB"
            } else {
                val sign = if (freedMb < 0L) "-" else ""
                "$sign${FormatUtils.formatMbAsGb(absMb)}" to "GB"
            }
        }
    }

    val weeklyTotalFormatted = formatHoursLabel(uiState.weeklyTotalMs)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "top_bar") {
            BoostXTopBar()
        }

        item(key = "page_title") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 4.dp, bottom = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.nav_stats),
                    style = textStyles.pageTitle,
                )
            }
        }

        item(key = "summary_kpis") {
            Row(
                modifier = Modifier.centeredContentColumn(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile(
                    label = stringResource(R.string.stats_sessions),
                    value = uiState.sessionCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.stats_avg_temp),
                    value = avgTempDisplay,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.stats_avg_freed),
                    value = avgFreedValue,
                    unit = avgFreedUnit,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item(key = "weekly_chart_header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.stats_play_time_week),
                    style = textStyles.sectionTitle,
                )
                Text(
                    text = "$weeklyTotalFormatted total",
                    style = textStyles.caption.tabular(),
                )
            }
        }

        item(key = "weekly_chart") {
            Box(modifier = Modifier.centeredContentColumn()) {
                WeeklyPlayBarChart(days = uiState.weeklyDays)
            }
        }

        item(key = "by_game_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.stats_by_game),
                    style = textStyles.sectionTitle,
                )
            }
        }

        if (uiState.byGame.isEmpty()) {
            item(key = "empty_stats") {
                Box(modifier = Modifier.centeredContentColumn()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.stats_empty_message),
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.byGame,
                key = { it.packageName },
            ) { stat ->
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 8.dp),
                ) {
                    GamePlayStatRow(stat = stat)
                }
            }
        }

        if (uiState.recentSessions.isNotEmpty()) {
            item(key = "recent_sessions_header") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(top = 22.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = "Recent sessions",
                        style = textStyles.sectionTitle,
                    )
                }
            }

            items(
                items = uiState.recentSessions,
                key = { "recent_session_${it.id}" },
            ) { session ->
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 10.dp),
                ) {
                    RecentSessionStatCard(stat = session)
                }
            }
        }
    }
}

@Composable
private fun WeeklyPlayBarChart(days: List<DailyPlayStat>) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val maxHours = days.maxOfOrNull { it.hoursFloat }?.coerceAtLeast(0.1f) ?: 1f

    val barShape = RoundedCornerShape(
        topStart = 9.dp,
        topEnd = 9.dp,
        bottomStart = 5.dp,
        bottomEnd = 5.dp,
    )
    val highestBrush = Brush.verticalGradient(
        colors = listOf(BoostXColors.Accent, BoostXColors.AccentSecondary),
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val heightFraction = if (day.durationMs <= 0L) {
                    0.04f
                } else {
                    (day.hoursFloat / maxHours).coerceIn(0.10f, 0.80f)
                }
                val topLabel = when {
                    day.durationMs <= 0L -> "0"
                    day.hoursFloat < 0.1f -> "<0.1"
                    else -> String.format(Locale.US, "%.1f", day.hoursFloat)
                        .removeSuffix(".0")
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {
                            contentDescription = "${day.fullDayName}: ${
                                FormatUtils.formatDurationShort(day.durationMs)
                            }"
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = topLabel,
                        style = textStyles.caption.tabular().copy(
                            color = if (day.isHighest) colors.textPrimary else colors.textMuted,
                        ),
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(heightFraction)
                                .clip(barShape)
                                .let { mod ->
                                    if (day.isHighest) {
                                        mod.background(brush = highestBrush)
                                    } else {
                                        mod.background(colors.surface3)
                                    }
                                },
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = day.dayLabel,
                        style = textStyles.caption.copy(
                            color = if (day.isHighest) colors.textPrimary else colors.textMuted,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun GamePlayStatRow(stat: GamePlayStat) {
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = stat.name,
                packageName = stat.packageName,
                iconBitmap = stat.icon,
                size = 46.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stat.name,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatProgressBar(
                    progress = stat.progressFraction,
                    contentDescription = "${stat.name} relative play time",
                )
            }

            Text(
                text = formatHoursLabel(stat.durationMs),
                style = textStyles.bodyMedium.tabular(),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RecentSessionStatCard(stat: RecentSessionStat) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val freedColor = when {
        stat.memoryFreedMb > 0L -> colors.success
        stat.memoryFreedMb == 0L -> colors.textMuted
        else -> colors.warning
    }
    val avgTempText = stat.avgTempC?.let { FormatUtils.formatTemperatureC(it) } ?: "--"
    val batteryText = if (stat.batteryDropPercent > 0) "-${stat.batteryDropPercent}%" else "0%"

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = stat.gameName,
                packageName = stat.packageName,
                iconBitmap = stat.icon,
                size = 40.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stat.gameName,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${FormatUtils.formatRelativeCleanupTime(stat.startedAtMs)} · ${
                        FormatUtils.formatDurationShort(stat.durationMs)
                    }",
                    style = textStyles.caption,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = colors.hairlineBorder)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Memory freed",
                    style = textStyles.caption,
                )
                Text(
                    text = FormatUtils.formatFreedDelta(stat.memoryFreedMb),
                    style = textStyles.bodyMedium.tabular().copy(color = freedColor),
                    maxLines = 1,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Avg temp",
                    style = textStyles.caption,
                )
                Text(
                    text = avgTempText,
                    style = textStyles.bodyMedium.tabular(),
                    maxLines = 1,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Battery",
                    style = textStyles.caption,
                )
                Text(
                    text = batteryText,
                    style = textStyles.bodyMedium.tabular(),
                    maxLines = 1,
                )
            }
        }

        if (stat.memorySamples.isNotEmpty()) {
            val minAvail = stat.memorySamples.minOf { it.availableMb }
            val maxAvail = stat.memorySamples.maxOf { it.availableMb }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Available RAM",
                    style = textStyles.caption,
                )
                Text(
                    text = "${FormatUtils.formatMemoryAmountMb(minAvail)} – ${
                        FormatUtils.formatMemoryAmountMb(maxAvail)
                    }",
                    style = textStyles.caption.tabular(),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            SessionMemoryTrendChart(
                samples = stat.memorySamples,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                strokeWidth = 2.dp,
                descriptionPrefix = "${stat.gameName} available memory trend",
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No memory samples recorded for this session",
                style = textStyles.caption.copy(color = colors.textMuted),
            )
        }
    }
}

private fun formatHoursLabel(durationMs: Long): String {
    if (durationMs <= 0L) return "0 h"
    val hours = durationMs.toFloat() / 3_600_000f
    return if (hours < 0.1f) {
        FormatUtils.formatDurationShort(durationMs)
    } else {
        String.format(Locale.US, "%.1f h", hours)
    }
}
