package com.example.thingy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ThingyColors {
    val Background = Color(0xFF0D0C1D)
    val Surface = Color(0xFF17162E)
    val SurfaceElevated = Color(0xFF211F3D)
    val SurfaceDeep = Color(0xFF100F24)
    val Border = Color(0xFF2E2B52)
    val BorderBright = Color(0xFF4C4580)

    val Primary = Color(0xFF6C5CE7)
    val PrimaryLight = Color(0xFFA29BFE)
    val Cyan = Color(0xFF00E5FF)
    val Emerald = Color(0xFF00C896)
    val EmeraldLight = Color(0xFF55E6C1)
    val Pink = Color(0xFFFF4D8D)
    val Amber = Color(0xFFFFC14D)
    val Danger = Color(0xFFFF6B6B)

    val TextPrimary = Color(0xFFF6F5FF)
    val TextSecondary = Color(0xFFB4B2D6)
    val TextMuted = Color(0xFF7D7AA6)
}

private val ThingyDarkColorScheme = darkColorScheme(
    primary = ThingyColors.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2D2561),
    onPrimaryContainer = Color(0xFFE6E1FF),
    secondary = ThingyColors.Emerald,
    onSecondary = Color(0xFF04261C),
    secondaryContainer = Color(0xFF0D3D30),
    onSecondaryContainer = ThingyColors.EmeraldLight,
    tertiary = ThingyColors.Cyan,
    onTertiary = Color(0xFF00272E),
    background = ThingyColors.Background,
    onBackground = ThingyColors.TextPrimary,
    surface = ThingyColors.Surface,
    onSurface = ThingyColors.TextPrimary,
    surfaceVariant = ThingyColors.SurfaceElevated,
    onSurfaceVariant = ThingyColors.TextSecondary,
    outline = ThingyColors.Border,
    error = ThingyColors.Danger,
    onError = Color.White
)

private val ThingyTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = ThingyColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        color = ThingyColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = ThingyColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ThingyColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = ThingyColors.TextSecondary
    )
)

@Composable
fun ThingyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ThingyDarkColorScheme,
        typography = ThingyTypography,
        content = content
    )
}
