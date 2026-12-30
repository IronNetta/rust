package com.flexina.rustlearn.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class SyntaxColors(
    val plain: Color,
    val keyword: Color,
    val type: Color,
    val text: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val lifetime: Color,
)

@Immutable
data class Palette(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val outline: Color,
    val text: Color,
    val textDim: Color,
    val accent: Color,
    val success: Color,
    val danger: Color,
    val warning: Color,
    val syntax: SyntaxColors,
)

private val DarkPalette = Palette(
    dark = true,
    background = Color(0xFF0E1116),
    surface = Color(0xFF181D25),
    surfaceAlt = Color(0xFF222A35),
    outline = Color(0xFF303A47),
    text = Color(0xFFE6EDF3),
    textDim = Color(0xFF9BA7B4),
    accent = Color(0xFFF4775A),
    success = Color(0xFF4CC38A),
    danger = Color(0xFFFF7B72),
    warning = Color(0xFFE3B341),
    syntax = SyntaxColors(
        plain = Color(0xFFD7E0EA),
        keyword = Color(0xFFFF7B72),
        type = Color(0xFFFFA657),
        text = Color(0xFFA5D6FF),
        number = Color(0xFF79C0FF),
        comment = Color(0xFF8B98A5),
        function = Color(0xFFD2A8FF),
        lifetime = Color(0xFF7EE787),
    ),
)

private val LightPalette = Palette(
    dark = false,
    background = Color(0xFFF5F6F8),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFE9ECF0),
    outline = Color(0xFFD5DAE1),
    text = Color(0xFF1B2028),
    textDim = Color(0xFF566270),
    accent = Color(0xFFB93A17),
    success = Color(0xFF14704A),
    danger = Color(0xFFB42318),
    warning = Color(0xFF8A5A00),
    syntax = SyntaxColors(
        plain = Color(0xFF24292F),
        keyword = Color(0xFFB4232C),
        type = Color(0xFF8A4600),
        text = Color(0xFF0A3069),
        number = Color(0xFF0550AE),
        comment = Color(0xFF59636E),
        function = Color(0xFF7340BF),
        lifetime = Color(0xFF116329),
    ),
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }

val RustOrange: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.accent
val Surface: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surface
val SurfaceAlt: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surfaceAlt
val Outline: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.outline
val TextDim: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.textDim
val Success: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.success
val Danger: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.danger
val Warning: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.warning

val Mono = FontFamily.Monospace

private fun schemeOf(p: Palette) = (if (p.dark) darkColorScheme() else lightColorScheme()).copy(
    primary = p.accent,
    onPrimary = if (p.dark) Color(0xFF2A0E06) else Color.White,
    secondaryContainer = p.accent.copy(alpha = 0.18f),
    onSecondaryContainer = p.accent,
    background = p.background,
    onBackground = p.text,
    surface = p.surface,
    onSurface = p.text,
    surfaceVariant = p.surfaceAlt,
    onSurfaceVariant = p.textDim,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surface,
    outline = p.outline,
    outlineVariant = p.outline,
    error = p.danger,
)

private fun typographyOf(p: Palette) = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    // Sans couleur : Material l'utilise comme style par défaut, elle écraserait celle des boutons.
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = p.textDim),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun RustLearnTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (dark) DarkPalette else LightPalette
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = schemeOf(palette),
            typography = typographyOf(palette),
            content = content,
        )
    }
}
