package com.boostx.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme

/**
 * Glass KPI tile for summary stats (e.g., Sessions, Avg temp, Avg freed) with tabular numeric
 * typography and an optional gradient progress bar.
 */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    icon: ImageVector? = null,
    progress: Float? = null,
    progressDescription: String? = null,
    valueColor: Color = BoostXColors.TextPrimary,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
    ) {
        if (icon != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = label,
                    style = textStyles.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = value,
                style = textStyles.kpiValue.copy(color = valueColor),
                maxLines = 1,
            )
            if (!unit.isNullOrBlank()) {
                Text(
                    text = unit,
                    style = textStyles.statUnit,
                    maxLines = 1,
                )
            }
        }

        if (icon == null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = textStyles.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (progress != null) {
            Spacer(modifier = Modifier.height(9.dp))
            StatProgressBar(
                progress = progress,
                contentDescription = progressDescription,
            )
        }
    }
}

/**
 * Compact stat column for grouped multi-stat glass cards (such as Library's live status card).
 */
@Composable
fun StatReadout(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    icon: ImageVector? = null,
    progress: Float? = null,
    progressDescription: String? = null,
    valueColor: Color = BoostXColors.TextPrimary,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.Bottom,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = label,
                style = textStyles.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = value,
                style = textStyles.statValue.copy(color = valueColor),
                maxLines = 1,
            )
            if (!unit.isNullOrBlank()) {
                Text(
                    text = unit,
                    style = textStyles.statUnit,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (progress != null) {
            Spacer(modifier = Modifier.height(9.dp))
            StatProgressBar(
                progress = progress,
                contentDescription = progressDescription,
            )
        }
    }
}

@Composable
fun StatProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    contentDescription: String? = null,
) {
    val colors = BoostXTheme.colors
    val reduceMotion = BoostXTheme.reduceMotion
    val clamped = progress.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "statProgress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(BoostXShapeTokens.PillShape)
            .background(colors.surface3)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clamped,
                    range = 0f..1f,
                )
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            },
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(BoostXShapeTokens.PillShape)
                    .background(brush = BoostXColors.AccentGradientBrush),
            )
        }
    }
}
