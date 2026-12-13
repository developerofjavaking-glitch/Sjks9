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
    Font(R.font.barlow_condensed, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

private val ApexDarkColors = darkColorScheme(
    primary = Color(0xFFFF9F1C),
    onPrimary = Color(0xFF07090F),
    primaryContainer = Color(0xFF3A2306),
    onPrimaryContainer = Color(0xFFFFD8A6),
    secondary = Color(0xFF22D3EE),
    onSecondary = Color(0xFF051821),
    secondaryContainer = Color(0xFF0E293B),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFF10B981),
    onTertiary = Color(0xFF032218),
    background = Color(0xFF07090F),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0E1420),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF161F30),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    error = Color(0xFFFB3758),
    onError = Color(0xFFFFFFFF)
)

private val ApexTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.6.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.4.sp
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
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        letterSpacing = 0.9.sp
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
