package com.flexina.rustlearn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RustOrange = Color(0xFFE8593B)
val RustDeep = Color(0xFFB7410E)
val BgTop = Color(0xFF0E1116)
val Surface = Color(0xFF161B22)
val SurfaceAlt = Color(0xFF1C2430)
val Outline = Color(0xFF2B3440)
val TextMain = Color(0xFFE6EDF3)
val TextDim = Color(0xFF9BA7B4)
val Success = Color(0xFF3FB950)
val Danger = Color(0xFFF85149)
val Warning = Color(0xFFD29922)
val Info = Color(0xFF58A6FF)

val Mono = FontFamily.Monospace

private val Scheme = darkColorScheme(
    primary = RustOrange,
    onPrimary = Color.White,
    primaryContainer = RustDeep,
    onPrimaryContainer = Color.White,
    secondary = Info,
    onSecondary = Color.Black,
    tertiary = Success,
    onTertiary = Color.Black,
    background = BgTop,
    onBackground = TextMain,
    surface = Surface,
    onSurface = TextMain,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextDim,
    outline = Outline,
    error = Danger,
    onError = Color.White,
)

private val Type = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 25.sp,
        color = TextMain,
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = TextDim,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
)

@Composable
fun RustLearnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = Type,
        content = content,
    )
}