package com.apexhighway.game.boom.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.apexhighway.game.boom.R

val DisplayFontFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Bold)
)

val TelemetryFontFamily = FontFamily(
    Font(R.font.rajdhani, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

object ApexColors {
    val Obsidian = Color(0xFF05070B)
    val CarbonPanel = Color(0xD80B101A)
    val CarbonElevated = Color(0xEB131B2B)
    val CarbonGlass = Color(0xB8090D16)
    val Hairline = Color(0x28FFFFFF)
    val Gold = Color(0xFFFACC15)
    val NitroCoral = Color(0xFFFB3758)
    val Amber = Color(0xFFFF9F1C)
    val Cyan = Color(0xFF22D3EE)
    val Emerald = Color(0xFF10B981)
    val MutedText = Color(0xFF94A3B8)
}

private val ApexDarkColors = darkColorScheme(
    primary = ApexColors.Amber,
    onPrimary = Color(0xFF06080D),
    primaryContainer = Color(0xFF3A2306),
    onPrimaryContainer = Color(0xFFFFD8A6),
    secondary = ApexColors.Cyan,
    onSecondary = Color(0xFF041720),
    secondaryContainer = Color(0xFF0E293B),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = ApexColors.Emerald,
    onTertiary = Color(0xFF032218),
    background = ApexColors.Obsidian,
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0B101A),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF131B2B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    error = ApexColors.NitroCoral,
    onError = Color(0xFFFFFFFF)
)

private val ApexTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 42.sp,
        letterSpacing = 1.2.sp
    ),
    displaySmall = TextStyle(
        fontFamily = TelemetryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.6.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.8.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = TelemetryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.5.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = TelemetryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        letterSpacing = 1.1.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun ApexHighwayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexDarkColors,
        typography = ApexTypography,
        content = content
    )
}
