package com.boostx.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.FormatUtils

@Composable
fun SessionMemoryTrendChart(
    samples: List<SessionMemorySample>,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.5.dp,
    descriptionPrefix: String = "Available memory trend",
) {
    if (samples.isEmpty()) return

    val colors = BoostXTheme.colors
    val minAvail = samples.minOf { it.availableMb }
    val maxAvail = samples.maxOf { it.availableMb }
    val firstAvail = samples.first().availableMb
    val lastAvail = samples.last().availableMb

    val chartDescription =
        "$descriptionPrefix from ${FormatUtils.formatMemoryAmountMb(firstAvail)} " +
            "to ${FormatUtils.formatMemoryAmountMb(lastAvail)}, min ${
                FormatUtils.formatMemoryAmountMb(minAvail)
            }, max ${FormatUtils.formatMemoryAmountMb(maxAvail)}."

    Canvas(
        modifier = modifier.semantics { contentDescription = chartDescription },
    ) {
        val w = size.width
        val h = size.height
        val padY = 8.dp.toPx()
        val usableH = (h - padY * 2f).coerceAtLeast(1f)
        val hairline = colors.hairlineBorder

        drawLine(
            color = hairline,
            start = Offset(0f, h - padY),
            end = Offset(w, h - padY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = hairline,
            start = Offset(0f, padY + usableH / 2f),
            end = Offset(w, padY + usableH / 2f),
            strokeWidth = 1.dp.toPx(),
        )

        val spanMb = (maxAvail - minAvail).coerceAtLeast(1L).toFloat()
        val minTime = samples.first().tOffsetSec
        val timeSpan = (samples.last().tOffsetSec - minTime).coerceAtLeast(1).toFloat()

        val points = if (samples.size == 1) {
            listOf(Offset(w / 2f, padY + usableH / 2f))
        } else {
            samples.mapIndexed { index, sample ->
                val x = if (samples.last().tOffsetSec > minTime) {
                    ((sample.tOffsetSec - minTime) / timeSpan) * w
                } else {
                    (index.toFloat() / samples.lastIndex.toFloat()) * w
                }
                val normY = if (maxAvail > minAvail) {
                    (sample.availableMb - minAvail).toFloat() / spanMb
                } else {
                    0.5f
                }
                val y = padY + usableH * (1f - normY)
                Offset(x, y)
            }
        }

        if (points.size >= 2) {
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, h - padY)
                lineTo(points.first().x, h - padY)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = 0.24f),
                        Color.Transparent,
                    ),
                    startY = padY,
                    endY = h - padY,
                ),
            )
            drawPath(
                path = linePath,
                brush = BoostXColors.AccentGradientBrush,
                style = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        } else {
            drawCircle(
                brush = BoostXColors.AccentGradientBrush,
                radius = 5.dp.toPx(),
                center = points.first(),
            )
        }
    }
}
