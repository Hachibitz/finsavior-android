package br.com.finsavior.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.FixedBill

@Composable
fun RecurringAndInstallmentsScreen(
    state: FinanceUiState,
    onLoadData: () -> Unit,
    onToggleFixedActive: (FixedBill) -> Unit,
    onDeleteFixed: (Long) -> Unit,
    onDeleteInstallment: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        onLoadData()
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = PrimaryIndigo
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Fixas (${state.fixedBills.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Parcelas (${state.installments.size})") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedTab == 0) {
                if (state.fixedBills.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Nenhuma conta fixa cadastrada.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(state.fixedBills, key = { it.id }) { fixed ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fixed.billName,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = FormatUtils.formatCurrency(fixed.billValue),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DangerRose
                                        )
                                        TagChip(
                                            text = if (fixed.active) "Ativa" else "Pausada",
                                            color = if (fixed.active) SuccessEmerald else TextMuted
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleFixedActive(fixed) }) {
                                    Icon(
                                        imageVector = if (fixed.active) {
                                            Icons.Rounded.PauseCircle
                                        } else {
                                            Icons.Rounded.PlayCircle
                                        },
                                        contentDescription = "Pausar/Ativar",
                                        tint = if (fixed.active) PrimaryIndigo else SuccessEmerald
                                    )
                                }
                                IconButton(onClick = { onDeleteFixed(fixed.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            } else {
                if (state.installments.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Nenhum parcelamento ativo encontrado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(state.installments, key = { it.id }) { inst ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inst.billName,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${inst.paidCount}/${inst.totalInstallments} pagas • Restante: ${FormatUtils.formatCurrency(inst.remainingValue)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = FormatUtils.formatCurrency(inst.billValue),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = DangerRose
                                )
                                IconButton(onClick = { onDeleteInstallment(inst.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
