package io.github.tmrtmr.qnet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private data class QnetPalette(
    val ink: Color,
    val canvas: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val mint: Color,
    val mintDeep: Color,
    val amber: Color,
    val text: Color,
    val muted: Color,
    val border: Color,
    val danger: Color,
    val dark: Boolean,
)

private val GlassPalette = QnetPalette(
    ink = Color(0xFF090D10), canvas = Color(0xFF0D1317), surface = Color(0xD9172024),
    surfaceRaised = Color(0xE51A2429), mint = Color(0xFFA8F2DE), mintDeep = Color(0xFF78CDB7),
    amber = Color(0xFFE8B77C), text = Color(0xFFF1F5F3), muted = Color(0xFFA0AFAD),
    border = Color(0x25FFFFFF), danger = Color(0xFFFF8D88), dark = true,
)
private val WarmPalette = QnetPalette(
    ink = Color(0xFFEAE3D8), canvas = Color(0xFFF4EFE6), surface = Color(0xFFFDFBF6),
    surfaceRaised = Color(0xFFFFFEFA), mint = Color(0xFF477E6C), mintDeep = Color(0xFF32614F),
    amber = Color(0xFFA26033), text = Color(0xFF242A25), muted = Color(0xFF626D66),
    border = Color(0x24313D35), danger = Color(0xFFB84242), dark = false,
)
private val MidnightPalette = QnetPalette(
    ink = Color(0xFF08070D), canvas = Color(0xFF100D17), surface = Color(0xE51A1622),
    surfaceRaised = Color(0xFF211B2C), mint = Color(0xFFD8B6FF), mintDeep = Color(0xFFB28AE8),
    amber = Color(0xFFFFC38E), text = Color(0xFFF5F0FA), muted = Color(0xFFB4A9BC),
    border = Color(0x2CFFFFFF), danger = Color(0xFFFF9696), dark = true,
)

private val LocalQnetPalette = staticCompositionLocalOf { GlassPalette }
val QnetInk: Color @Composable get() = LocalQnetPalette.current.ink
val QnetCanvas: Color @Composable get() = LocalQnetPalette.current.canvas
val QnetSurface: Color @Composable get() = LocalQnetPalette.current.surface
val QnetSurfaceRaised: Color @Composable get() = LocalQnetPalette.current.surfaceRaised
val QnetMint: Color @Composable get() = LocalQnetPalette.current.mint
val QnetMintDeep: Color @Composable get() = LocalQnetPalette.current.mintDeep
val QnetAmber: Color @Composable get() = LocalQnetPalette.current.amber
val QnetText: Color @Composable get() = LocalQnetPalette.current.text
val QnetMuted: Color @Composable get() = LocalQnetPalette.current.muted
val QnetBorder: Color @Composable get() = LocalQnetPalette.current.border
val QnetDanger: Color @Composable get() = LocalQnetPalette.current.danger

@Composable
fun QnetTheme(themeId: String = "glass", content: @Composable () -> Unit) {
    val palette = when (themeId) {
        "warm" -> WarmPalette
        "midnight" -> MidnightPalette
        else -> GlassPalette
    }
    val scheme = if (palette.dark) {
        darkColorScheme(
            primary = palette.mint, onPrimary = palette.ink, secondary = palette.amber,
            onSecondary = palette.ink, background = palette.ink, onBackground = palette.text,
            surface = palette.canvas, onSurface = palette.text, surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.muted, outline = palette.border, error = palette.danger,
        )
    } else {
        lightColorScheme(
            primary = palette.mint, onPrimary = Color.White, secondary = palette.amber,
            onSecondary = Color.White, background = palette.ink, onBackground = palette.text,
            surface = palette.canvas, onSurface = palette.text, surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.muted, outline = palette.border, error = palette.danger,
        )
    }
    CompositionLocalProvider(LocalQnetPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
