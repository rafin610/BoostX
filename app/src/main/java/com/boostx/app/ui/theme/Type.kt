package com.boostx.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.boostx.app.R

val PlusJakartaSansFontFamily = FontFamily(
    Font(resId = R.font.plus_jakarta_sans_regular, weight = FontWeight.Normal),
    Font(resId = R.font.plus_jakarta_sans_medium, weight = FontWeight.Medium),
    Font(resId = R.font.plus_jakarta_sans_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.plus_jakarta_sans_bold, weight = FontWeight.Bold),
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

@Immutable
data class BoostXTextStyles(
    val wordmark: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.03).em,
        color = BoostXColors.TextPrimary,
    ),
    val pageTitle: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.03).em,
        color = BoostXColors.TextPrimary,
    ),
    val heroTitle: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.02).em,
        color = BoostXColors.TextPrimary,
    ),
    val sectionTitle: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.015).em,
        color = BoostXColors.TextPrimary,
    ),
    val cardTitle: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.01).em,
        color = BoostXColors.TextPrimary,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = BoostXColors.TextPrimary,
    ),
    val bodyMedium: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = BoostXColors.TextPrimary,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = BoostXColors.TextMuted,
    ),
    val captionMedium: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = BoostXColors.TextMuted,
    ),
    val statValue: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum",
        color = BoostXColors.TextPrimary,
    ),
    val kpiValue: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum",
        color = BoostXColors.TextPrimary,
    ),
    val statUnit: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
        color = BoostXColors.TextMuted,
    ),
    val button: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = BoostXColors.TextPrimary,
    ),
    val chip: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = BoostXColors.AccentChipText,
    ),
    val navLabel: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

val BoostXTypography = Typography(
    displaySmall = BoostXTextStyles().pageTitle,
    headlineMedium = BoostXTextStyles().pageTitle,
    headlineSmall = BoostXTextStyles().heroTitle,
    titleLarge = BoostXTextStyles().heroTitle,
    titleMedium = BoostXTextStyles().sectionTitle,
    titleSmall = BoostXTextStyles().cardTitle,
    bodyLarge = BoostXTextStyles().body,
    bodyMedium = BoostXTextStyles().body,
    bodySmall = BoostXTextStyles().caption,
    labelLarge = BoostXTextStyles().button,
    labelMedium = BoostXTextStyles().chip,
    labelSmall = BoostXTextStyles().navLabel,
)

val LocalBoostXTextStyles = staticCompositionLocalOf { BoostXTextStyles() }
