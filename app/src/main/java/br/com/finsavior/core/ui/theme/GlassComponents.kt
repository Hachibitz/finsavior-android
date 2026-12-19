package br.com.finsavior.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Fundo padrão do FinSavior com gradientes radiais suaves em Indigo e Violeta,
 * replicando o background de finsavior-ui/index.html.
 */
@Composable
fun FinSaviorBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(BackgroundVoid)
            .background(
                Brush.radialGradient(
                    colors = listOf(PrimaryIndigo.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(180f, 500f),
                    radius = 700f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(AccentViolet.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(920f, 280f),
                    radius = 650f
                )
            ),
        content = content
    )
}

/**
 * Card translúcido estilo glassmorphism usado em todo o FinSavior.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    padding: Dp = 18.dp,
    backgroundColor: Color = GlassCardFill,
    borderColor: Color = GlassBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(padding),
        content = content
    )
}
