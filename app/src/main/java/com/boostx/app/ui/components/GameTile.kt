package com.boostx.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.abs

/**
 * Game icon tile with 15dp rounded corners (configurable for hero size) and a 1dp inner top
 * highlight. Renders the real installed app icon when available, or a deterministic gradient tile
 * with two-letter initials.
 */
@Composable
fun GameTile(
    name: String,
    packageName: String = "",
    iconBitmap: ImageBitmap? = null,
    size: Dp = 52.dp,
    cornerRadius: Dp = BoostXShapeTokens.GameTileRadius,
    modifier: Modifier = Modifier,
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val gradient = remember(packageName, name) {
        gameTileGradient(packageName.ifBlank { name })
    }
    val initials = remember(name) { extractGameInitials(name) }
    val fontSize = remember(size) { (size.value * 0.33f).coerceIn(13f, 22f).sp }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(brush = gradient)
            .glassTopHighlight(
                cornerRadius = cornerRadius,
                color = BoostXColors.TileInnerHighlight,
            )
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initials,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

fun extractGameInitials(name: String): String {
    val parts = name.trim()
        .split(Regex("[\\s:\\-_]+"))
        .filter { it.isNotBlank() }

    return when {
        parts.isEmpty() -> "BX"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

private fun gameTileGradient(seed: String): Brush {
    val hue = (abs(seed.hashCode()) % 360).toFloat()
    val secondaryHue = (hue + 40f) % 360f
    return Brush.linearGradient(
        colors = listOf(
            Color.hsv(hue = hue, saturation = 0.72f, value = 0.78f),
            Color.hsv(hue = secondaryHue, saturation = 0.70f, value = 0.42f),
        ),
    )
}
