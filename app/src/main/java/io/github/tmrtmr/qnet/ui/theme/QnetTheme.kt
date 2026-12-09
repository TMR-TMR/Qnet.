package io.github.tmrtmr.qnet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val QnetInk = Color(0xFF090D10)
val QnetCanvas = Color(0xFF0D1317)
val QnetSurface = Color(0xD9172024)
val QnetSurfaceRaised = Color(0xE51A2429)
val QnetMint = Color(0xFFA8F2DE)
val QnetMintDeep = Color(0xFF78CDB7)
val QnetAmber = Color(0xFFE8B77C)
val QnetText = Color(0xFFF1F5F3)
val QnetMuted = Color(0xFFA0AFAD)
val QnetBorder = Color(0x25FFFFFF)
val QnetDanger = Color(0xFFFF8D88)

private val QnetDarkScheme = darkColorScheme(
    primary = QnetMint,
    onPrimary = QnetInk,
    secondary = QnetAmber,
    onSecondary = QnetInk,
    background = QnetInk,
    onBackground = QnetText,
    surface = QnetCanvas,
    onSurface = QnetText,
    surfaceVariant = QnetSurfaceRaised,
    onSurfaceVariant = QnetMuted,
    outline = QnetBorder,
    error = QnetDanger,
)

@Composable
fun QnetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QnetDarkScheme,
        content = content,
    )
}
