package br.com.finsavior.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FinSaviorDarkColorScheme = darkColorScheme(
    primary = PrimaryIndigo,
    onPrimary = TextPrimary,
    secondary = AccentViolet,
    onSecondary = TextPrimary,
    tertiary = SuccessEmerald,
    background = BackgroundVoid,
    onBackground = TextPrimary,
    surface = SurfaceSlate,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = DangerRose,
    onError = TextPrimary,
    outline = GlassBorder
)

@Composable
fun FinSaviorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinSaviorDarkColorScheme,
        typography = FinSaviorTypography,
        content = content
    )
}
