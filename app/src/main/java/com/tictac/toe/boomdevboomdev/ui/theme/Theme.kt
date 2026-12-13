package com.tictac.toe.boomdevboomdev.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tictac.toe.boomdevboomdev.R
import com.tictac.toe.boomdevboomdev.model.BoardTheme

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold)
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

data class TicTacToePalette(
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val boardSurface: Color,
    val cellSurface: Color,
    val cellHover: Color,
    val gridLine: Color,
    val border: Color,
    val xColor: Color,
    val xContainer: Color,
    val oColor: Color,
    val oContainer: Color,
    val drawColor: Color,
    val winGlow: Color,
    val hintColor: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

fun paletteFor(theme: BoardTheme): TicTacToePalette = when (theme) {
    BoardTheme.SLATE_CLASSIC -> TicTacToePalette(
        bgTop = Color(0xFF0F172A),
        bgBottom = Color(0xFF17233B),
        surface = Color(0xFF18243E),
        surfaceElevated = Color(0xFF21304F),
        boardSurface = Color(0xFF131D33),
        cellSurface = Color(0xFF1B2844),
        cellHover = Color(0xFF243456),
        gridLine = Color(0xFF33476E),
        border = Color(0x33F8F4EC),
        xColor = Color(0xFFEF476F),
        xContainer = Color(0x2CEF476F),
        oColor = Color(0xFFFFB703),
        oContainer = Color(0x2CFFB703),
        drawColor = Color(0xFF94A3B8),
        winGlow = Color(0xFF38BDF8),
        hintColor = Color(0xFF34D399),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    )

    BoardTheme.IVORY_PAPER -> TicTacToePalette(
        bgTop = Color(0xFFF7F3EA),
        bgBottom = Color(0xFFEDE5D5),
        surface = Color(0xFFFFFCF6),
        surfaceElevated = Color(0xFFF2EADF),
        boardSurface = Color(0xFFE7DEC9),
        cellSurface = Color(0xFFFFFBF2),
        cellHover = Color(0xFFF4ECDD),
        gridLine = Color(0xFFD0C3AB),
        border = Color(0x331E293B),
        xColor = Color(0xFFD93848),
        xContainer = Color(0x22D93848),
        oColor = Color(0xFF1D6FA5),
        oContainer = Color(0x221D6FA5),
        drawColor = Color(0xFF64748B),
        winGlow = Color(0xFF0F9D58),
        hintColor = Color(0xFF059669),
        textPrimary = Color(0xFF1B2432),
        textSecondary = Color(0xFF5B6577)
    )

    BoardTheme.MIDNIGHT_NEON -> TicTacToePalette(
        bgTop = Color(0xFF070A12),
        bgBottom = Color(0xFF0E1324),
        surface = Color(0xFF11182C),
        surfaceElevated = Color(0xFF18223D),
        boardSurface = Color(0xFF0B1020),
        cellSurface = Color(0xFF131C35),
        cellHover = Color(0xFF1C294A),
        gridLine = Color(0xFF283A66),
        border = Color(0x3322D3EE),
        xColor = Color(0xFFFF3E7F),
        xContainer = Color(0x2EFF3E7F),
        oColor = Color(0xFF22D3EE),
        oContainer = Color(0x2E22D3EE),
        drawColor = Color(0xFFA78BFA),
        winGlow = Color(0xFFA3E635),
        hintColor = Color(0xFF4ADE80),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    )

    BoardTheme.WALNUT_CLUB -> TicTacToePalette(
        bgTop = Color(0xFF1D1410),
        bgBottom = Color(0xFF291C16),
        surface = Color(0xFF2D2019),
        surfaceElevated = Color(0xFF3A2920),
        boardSurface = Color(0xFF221712),
        cellSurface = Color(0xFF32231C),
        cellHover = Color(0xFF402D24),
        gridLine = Color(0xFF5A4033),
        border = Color(0x33FDE68A),
        xColor = Color(0xFFF97316),
        xContainer = Color(0x2CF97316),
        oColor = Color(0xFFFACC15),
        oContainer = Color(0x2CFACC15),
        drawColor = Color(0xFFD6C2B5),
        winGlow = Color(0xFF34D399),
        hintColor = Color(0xFF34D399),
        textPrimary = Color(0xFFFAF5F0),
        textSecondary = Color(0xFFCBB8AB)
    )
}

val LocalTicTacToePalette = staticCompositionLocalOf { paletteFor(BoardTheme.SLATE_CLASSIC) }

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun TicTacToeTheme(
    boardTheme: BoardTheme,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(boardTheme)
    val colorScheme = if (boardTheme.isDark) {
        darkColorScheme(
            primary = palette.xColor,
            onPrimary = Color.White,
            secondary = palette.oColor,
            onSecondary = Color(0xFF0F172A),
            tertiary = palette.hintColor,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.gridLine
        )
    } else {
        lightColorScheme(
            primary = palette.xColor,
            onPrimary = Color.White,
            secondary = palette.oColor,
            onSecondary = Color.White,
            tertiary = palette.hintColor,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.gridLine
        )
    }

    CompositionLocalProvider(LocalTicTacToePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
