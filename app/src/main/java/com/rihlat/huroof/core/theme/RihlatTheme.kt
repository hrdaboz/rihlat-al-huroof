package com.rihlat.huroof.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Typography tokens matching design_system.md.
 * Tip: To bundle custom Changa / IBM Plex Sans Arabic TTF files offline,
 * place them in res/font/ and replace SansSerif with FontFamily(Font(...)).
 */
object AppFonts {
    val Display: FontFamily = FontFamily.SansSerif
    val Body: FontFamily = FontFamily.SansSerif
}

val RihlatTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 46.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AppFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppFonts.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

object AppMotion {
    const val TAP_PRESS_MS = 120
    const val REWARD_POP_MS = 300
    const val SCREEN_ENTER_MS = 240
}

object AppDimens {
    val MinKidTouchTarget = 52.dp
    val GutterXs = 4.dp
    val GutterSm = 8.dp
    val GutterMd = 16.dp
    val GutterLg = 24.dp
    val GutterXl = 32.dp
    val PageMargin = 16.dp
}

private val LightColorScheme = lightColorScheme(
    primary = AppColors.Primary,
    onPrimary = AppColors.SurfaceLowest,
    primaryContainer = AppColors.PrimaryContainer,
    secondary = AppColors.PurplePlay,
    onSecondary = AppColors.OnPurplePlay,
    tertiary = AppColors.OrangePop,
    onTertiary = AppColors.OnOrangePop,
    background = AppColors.Background,
    onBackground = AppColors.OnSurface,
    surface = AppColors.Background,
    onSurface = AppColors.OnSurface,
    surfaceVariant = AppColors.SurfaceLow,
    onSurfaceVariant = AppColors.OnSurfaceVariant,
    outline = AppColors.Outline,
    outlineVariant = AppColors.OutlineVariant
)

@Composable
fun RihlatTheme(
    content: @Composable () -> Unit
) {
    // Kids game UI stays bright & colorful with strict RTL layout.
    @Suppress("UNUSED_VARIABLE")
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = RihlatTypography,
            content = content
        )
    }
}
