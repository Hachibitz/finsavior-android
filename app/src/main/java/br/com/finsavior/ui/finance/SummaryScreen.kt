package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.finsavior.core.ui.components.CategoryDonutChart
import br.com.finsavior.core.ui.components.CategoryIcons
import br.com.finsavior.core.ui.components.DonutSlice
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.components.MonthlyEvolutionAreaChart
import br.com.finsavior.core.ui.components.SaviIcon
import br.com.finsavior.core.ui.theme.AccentViolet
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.ui.theme.WarningAmber
import br.com.finsavior.core.util.FormatUtils

private enum class ActivityFilter(val label: String) {
    RECENT("Recentes"),
    FIXED("Fixas"),
    INSTALLMENTS("Parcelas"),
    TOP("Maiores")
}

private data class RecentActivityItem(
    val id: String,
    val description: String,
    val amount: Double,
    val categoryId: String,
    val isIncome: Boolean,
    val originLabel: String,
    val isFixed: Boolean,
    val isInstallment: Boolean,
    val dateLabel: String
)

@Composable
fun SummaryScreen(
    state: FinanceUiState,
    onRefreshInsight: () -> Unit,
    onNavigateToDebits: () -> Unit,
    onNavigateToAi: () -> Unit,
    onGenerateReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBalanceVisible by remember { mutableStateOf(true) }
    var showInsightDialog by remember { mutableStateOf(false) }
    var activitySearch by remember { mutableStateOf("") }
    var activityFilter by remember { mutableStateOf(ActivityFilter.RECENT) }

    val savingsRate = remember(state.summary) { SummaryCalculator.savingsRate(state.summary) }
    val savingsColor = when {
        savingsRate > 30 -> SuccessEmerald
        savingsRate > 10 -> WarningAmber
        else -> DangerRose
    }
    val savingsLabel = when {
        savingsRate > 30 -> "EXCELENTE"
        savingsRate > 10 -> "BOM"
        else -> "ATENÇÃO"
    }

    val donutSlices = remember(state.bills, state.cardTransactions, state.categories) {
        SummaryCalculator.categoryBreakdown(state.bills, state.cardTransactions).map { (catId, amount) ->
            val cat = state.categories.firstOrNull {
                it.id.equals(catId, ignoreCase = true) || it.name.equals(catId, ignoreCase = true)
            }
            DonutSlice(
                label = FormatUtils.categoryLabel(cat?.id ?: catId),
                value = amount,
                color = FormatUtils.parseHexColor(cat?.color)
            )
        }
    }

    val recentItems = remember(state.bills, state.cardTransactions, state.assets, activitySearch, activityFilter) {
        val combined = buildList {
            state.bills.forEach { b ->
                add(
                    RecentActivityItem(
                        id = "bill_${b.id}",
                        description = b.description,
                        amount = b.amount,
                        categoryId = b.category,
                        isIncome = false,
                        originLabel = "DÉBITO",
                        isFixed = b.isRecurrent || b.fixedBillId != null,
                        isInstallment = (b.installments?.total ?: 0) > 1,
                        dateLabel = b.purchaseDate?.take(10) ?: b.date
                    )
                )
            }
            state.cardTransactions.forEach { tx ->
                add(
                    RecentActivityItem(
                        id = "card_${tx.id}",
                        description = tx.description,
                        amount = tx.amount,
                        categoryId = tx.category,
                        isIncome = false,
                        originLabel = "CARTÃO",
                        isFixed = tx.isRecurrent || tx.fixedBillId != null,
                        isInstallment = (tx.installments?.total ?: 0) > 1,
                        dateLabel = tx.purchaseDate?.take(10) ?: tx.date
                    )
                )
            }
            state.assets.forEach { a ->
                add(
                    RecentActivityItem(
                        id = "asset_${a.id}",
                        description = a.description,
                        amount = a.amount,
                        categoryId = "salary",
                        isIncome = true,
                        originLabel = "ENTRADA",
                        isFixed = false,
                        isInstallment = false,
                        dateLabel = a.purchaseDate?.take(10) ?: a.date
                    )
                )
            }
        }

        val query = activitySearch.trim().lowercase()
        val filtered = combined.filter { item ->
            if (query.isNotEmpty() && !item.description.lowercase().contains(query)) return@filter false
            when (activityFilter) {
                ActivityFilter.RECENT -> true
                ActivityFilter.FIXED -> !item.isIncome && item.isFixed
                ActivityFilter.INSTALLMENTS -> !item.isIncome && item.isInstallment
                ActivityFilter.TOP -> !item.isIncome
            }
        }

        when (activityFilter) {
            ActivityFilter.TOP -> filtered.sortedByDescending { it.amount }.take(8)
            ActivityFilter.RECENT -> if (query.isEmpty()) filtered.take(6) else filtered
            else -> filtered
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Card (Patrimônio Líquido + Entradas/Saídas + Restante do mês + Taxa de economia)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))
                        )
                    )
                    .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "PATRIMÔNIO LÍQUIDO",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color(0xFFA5B4FC)
                            )
                        }
                        IconButton(
                            onClick = { isBalanceVisible = !isBalanceVisible },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (isBalanceVisible) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = "Mostrar/ocultar saldo",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isBalanceVisible) {
                            FormatUtils.formatCurrency(state.summary.totalBalance)
                        } else "R$ ••••••••",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroBadge(
                            text = if (isBalanceVisible) "+${FormatUtils.formatCurrency(state.summary.totalIncome)}" else "R$ ••••",
                            color = SuccessEmerald,
                            isIncome = true
                        )
                        HeroBadge(
                            text = if (isBalanceVisible) "-${FormatUtils.formatCurrency(state.summary.totalExpense)}" else "R$ ••••",
                            color = DangerRose,
                            isIncome = false
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Restante do mês",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = if (isBalanceVisible) {
                                    FormatUtils.formatCurrency(state.remainingMonthValue)
                                } else "R$ ••••",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = TextPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "TAXA DE ECONOMIA",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                                color = TextMuted
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${"%.1f".format(savingsRate)}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = savingsColor
                                )
                                TagChip(savingsLabel, savingsColor)
                            }
                        }
                    }
                }
            }
        }

        // 2. Savi AI Quick Insight Card (com logo oficial da Savi!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(PrimaryIndigo.copy(alpha = 0.14f), AccentViolet.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.dp, PrimaryIndigo.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                    .clickable { showInsightDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SaviIcon(size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "INSIGHT DA SAVI",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = PrimaryIndigo
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (state.loadingTip) {
                            "Analisando seus padrões financeiros..."
                        } else {
                            state.aiTip ?: "Mantenha o foco nos seus objetivos financeiros!"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onRefreshInsight, enabled = !state.loadingTip) {
                    if (state.loadingTip) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryIndigo
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Atualizar insight",
                            tint = TextSecondary
                        )
                    }
                }
            }
        }

        // 3. Gráfico de Evolução Mensal (6 meses)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShowChart,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryIndigo.copy(alpha = 0.14f))
                            .padding(7.dp)
                    )
                    Text(
                        text = "Evolução mensal (6 meses)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (state.isLoadingHistory && state.historicalData.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryIndigo)
                    }
                } else {
                    MonthlyEvolutionAreaChart(data = state.historicalData)
                }
            }
        }

        // 4. Gráfico Donut de Gastos por Categoria
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = AccentViolet,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentViolet.copy(alpha = 0.14f))
                            .padding(7.dp)
                    )
                    Text(
                        text = "Gastos por categoria",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                CategoryDonutChart(slices = donutSlices)
            }
        }

        // 5. Card Previsão de Fechamento + Saúde Financeira
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarningAmber.copy(alpha = 0.14f))
                            .padding(7.dp)
                    )
                    Text(
                        text = "Previsão de fechamento",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isBalanceVisible) {
                        FormatUtils.formatCurrency(state.summary.forecastBalance)
                    } else "R$ ••••••••",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = if (state.summary.forecastBalance < 0) DangerRose else TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SAÚDE FINANCEIRA", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Text(savingsLabel, style = MaterialTheme.typography.labelMedium, color = savingsColor)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (savingsRate / 100.0 * 1.5).toFloat().coerceIn(0.05f, 1f) },
                    color = savingsColor,
                    trackColor = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // 6. Atividade Recente com busca e filtros
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Atividade recente",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    TextButton(onClick = onNavigateToDebits) {
                        Text("VER TUDO", color = PrimaryIndigo, style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedTextField(
                    value = activitySearch,
                    onValueChange = { activitySearch = it },
                    placeholder = { Text("Filtrar transações...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryIndigo,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ActivityFilter.entries) { filter ->
                        FilterChip(
                            selected = activityFilter == filter,
                            onClick = { activityFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (recentItems.isEmpty()) {
                    Text(
                        text = "Nenhuma transação encontrada para este filtro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        recentItems.forEach { item ->
                            val cat = state.categories.firstOrNull {
                                it.id.equals(item.categoryId, ignoreCase = true)
                            }
                            val catColor = if (item.isIncome) SuccessEmerald else FormatUtils.parseHexColor(cat?.color)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(catColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.isIncome) {
                                            Icons.Rounded.TrendingUp
                                        } else {
                                            CategoryIcons.resolve(cat?.icon ?: item.categoryId)
                                        },
                                        contentDescription = null,
                                        tint = catColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.dateLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (item.isIncome) "+" else "-"}${FormatUtils.formatCurrency(item.amount)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (item.isIncome) SuccessEmerald else TextPrimary
                                    )
                                    Text(
                                        text = item.originLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                GradientPrimaryButton(
                    text = if (state.generatingReport) "Gerando relatório..." else "Gerar relatório completo (IA)",
                    loading = state.generatingReport,
                    trailingIcon = Icons.Rounded.AutoAwesome,
                    onClick = onGenerateReport
                )
            }
        }
    }

    if (showInsightDialog) {
        AlertDialog(
            onDismissRequest = { showInsightDialog = false },
            containerColor = SurfaceSlate,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SaviIcon(size = 44.dp)
                    Column {
                        Text("Insight da Savi", color = TextPrimary, fontWeight = FontWeight.Black)
                        Text(
                            state.selectedMonth,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            },
            text = {
                Text(
                    text = state.aiTip ?: "Mantenha o foco nos seus objetivos financeiros!",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = TextPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showInsightDialog = false
                    onNavigateToAi()
                }) {
                    Text("Abrir Consultor IA", color = PrimaryIndigo)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onRefreshInsight()
                    showInsightDialog = false
                }) {
                    Text("Atualizar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun HeroBadge(text: String, color: Color, isIncome: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (isIncome) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
