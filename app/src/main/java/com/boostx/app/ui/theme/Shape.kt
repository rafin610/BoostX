package com.boostx.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

object BoostXShapeTokens {
    val CardRadius: Dp = 22.dp
    val GameTileRadius: Dp = 15.dp
    val HeroTileRadius: Dp = 19.dp
    val BottomSheetTopRadius: Dp = 28.dp
    val NavItemRadius: Dp = 16.dp
    val GainBannerRadius: Dp = 14.dp
    val MaxContentWidth: Dp = 460.dp

    val PillShape = CircleShape
    val CardShape = RoundedCornerShape(CardRadius)
    val GameTileShape = RoundedCornerShape(GameTileRadius)
    val HeroTileShape = RoundedCornerShape(HeroTileRadius)
    val BottomSheetShape = RoundedCornerShape(
        topStart = BottomSheetTopRadius,
        topEnd = BottomSheetTopRadius,
    )
    val NavItemShape = RoundedCornerShape(NavItemRadius)
    val GainBannerShape = RoundedCornerShape(GainBannerRadius)

    val SwitchSize = DpSize(width = 50.dp, height = 30.dp)
    val SwitchThumbSize: Dp = 22.dp
}

val BoostXShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(15.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = CircleShape,
)
