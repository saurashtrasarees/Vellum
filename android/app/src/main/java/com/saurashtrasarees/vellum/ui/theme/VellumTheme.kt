package com.saurashtrasarees.vellum.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RoyalMaroon = Color(0xFF8B1D40)
val DarkMaroon = Color(0xFF5E0F28)
val MaroonSoft = Color(0xFFFBF0F3)
val AntiqueGold = Color(0xFFD4AF37)
val WarmAmber = Color(0xFFF59E0B)
val AmberSoft = Color(0xFFFFFBEB)
val IvoryBg = Color(0xFFFFFDFA)
val EmeraldGreen = Color(0xFF047857)
val EmeraldSoft = Color(0xFFECFDF5)
val CharcoalText = Color(0xFF1C1917)
val MutedStone = Color(0xFF78716C)
val CardBorder = Color(0xFFF1E5D1)

private val VellumColors = lightColorScheme(
    primary = RoyalMaroon,
    onPrimary = Color.White,
    primaryContainer = MaroonSoft,
    onPrimaryContainer = DarkMaroon,
    secondary = WarmAmber,
    onSecondary = CharcoalText,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = CharcoalText,
    tertiary = EmeraldGreen,
    background = IvoryBg,
    onBackground = CharcoalText,
    surface = Color.White,
    onSurface = CharcoalText,
    surfaceVariant = Color(0xFFF5F0E8),
    onSurfaceVariant = MutedStone,
    outline = CardBorder
)

@Composable
fun VellumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VellumColors,
        content = content
    )
}
