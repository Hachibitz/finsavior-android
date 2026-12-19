package br.com.finsavior.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.ui.theme.WarningAmber
import br.com.finsavior.core.util.FormatUtils

data class MonthlyPoint(
    val label: String,
    val income: Double,
    val expense: Double,
    val savings: Double,
    val card: Double
)

data class DonutSlice(
    val label: String,
    val value: Double,
    val color: Color
)

private val ChartSavingsBlue = Color(0xFF3B82F6)

/**
 * Gráfico nativo em Canvas equivalente ao AreaChart do SummaryView (Recharts):
 * 4 séries (Receitas, Despesas, Poupança, Cartão) nos últimos 6 meses.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyEvolutionAreaChart(
    data: List<MonthlyPoint>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Sem dados históricos suficientes ainda.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        return
    }

    val maxValue = data.maxOf {
        maxOf(it.income, it.expense, it.savings, it.card)
    }.coerceAtLeast(100.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 14f
            val padBottom = 14f
            val usableH = h - padTop - padBottom

            // Linhas horizontais sutis de grade
            val gridSteps = 4
            for (i in 0..gridSteps) {
                val y = padTop + (usableH * i / gridSteps)
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f
                )
            }

            fun drawSeries(values: List<Double>, color: Color) {
                if (values.isEmpty()) return
                val stepX = if (values.size > 1) w / (values.size - 1) else w / 2f
                val points = values.mapIndexed { idx, v ->
                    val x = if (values.size > 1) idx * stepX else w / 2f
                    val y = padTop + usableH - ((v / maxValue).toFloat().coerceIn(0f, 1f) * usableH)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.lastIndex) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, h - padBottom)
                    lineTo(points.first().x, h - padBottom)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.22f), Color.Transparent),
                        startY = padTop,
                        endY = h - padBottom
                    )
                )

                drawPath(
                    path = linePath,
                    color = color,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )

                points.forEach { pt ->
                    drawCircle(color = color, radius = 8f, center = pt)
                    drawCircle(color = SurfaceSlate, radius = 4f, center = pt)
                }
            }

            drawSeries(data.map { it.savings }, ChartSavingsBlue)
            drawSeries(data.map { it.card }, WarningAmber)
            drawSeries(data.map { it.expense }, DangerRose)
            drawSeries(data.map { it.income }, SuccessEmerald)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Rótulos do eixo X (meses)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Legenda das 4 séries
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChartLegendDot("Receitas", SuccessEmerald)
            ChartLegendDot("Despesas", DangerRose)
            ChartLegendDot("Poupança", ChartSavingsBlue)
            ChartLegendDot("Cartão", WarningAmber)
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = TextSecondary
        )
    }
}

/**
 * Gráfico de rosca (Donut) nativo em Canvas equivalente ao PieChart do SummaryView.
 */
@Composable
fun CategoryDonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }
    if (slices.isEmpty() || total <= 0.0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nenhuma despesa para exibir no gráfico.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(168.dp)) {
                val strokeWidth = 34f
                val inset = strokeWidth / 2f + 4f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                var startAngle = -90f
                val gap = if (slices.size > 1) 4f else 0f

                slices.forEach { slice ->
                    val rawSweep = ((slice.value / total) * 360f).toFloat()
                    val sweep = (rawSweep - gap).coerceAtLeast(2f)
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = TextMuted
                )
                Text(
                    text = FormatUtils.formatCurrency(total),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    ),
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.take(5).forEach { slice ->
                val pct = ((slice.value / total) * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Text(
                            text = "${slice.label} ($pct%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = FormatUtils.formatCurrency(slice.value),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
