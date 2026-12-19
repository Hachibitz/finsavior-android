package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.Bill

@Composable
fun DebitsScreen(
    state: FinanceUiState,
    onTogglePaid: (Bill) -> Unit,
    onDeleteBill: (Bill) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<Bill?>(null) }

    val total = state.bills.sumOf { it.amount }
    val paid = state.bills.filter { it.isPaid }.sumOf { it.amount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Total em débitos",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = FormatUtils.formatCurrency(total),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Pago",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = FormatUtils.formatCurrency(paid),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SuccessEmerald
                        )
                    }
                }
            }
        }

        if (state.bills.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhum débito neste mês. Toque no + para adicionar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.bills, key = { it.id }) { bill ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = 14.dp,
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (bill.isPaid) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = "Alterar pagamento",
                            tint = if (bill.isPaid) SuccessEmerald else TextMuted,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onTogglePaid(bill) }
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.description,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = FormatUtils.categoryLabel(bill.category),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                if (bill.isRecurrent) {
                                    TagChip(text = "Fixa", color = PrimaryIndigo)
                                }
                                bill.installments?.takeIf { it.total > 1 }?.let { inst ->
                                    TagChip(text = "${inst.current}/${inst.total}", color = PrimaryIndigo)
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = FormatUtils.formatCurrency(bill.amount),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (bill.isPaid) SuccessEmerald else DangerRose
                            )
                            Text(
                                text = if (bill.isPaid) "Pago" else "Pendente",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (bill.isPaid) SuccessEmerald else TextMuted
                            )
                        }

                        IconButton(onClick = { pendingDelete = bill }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Excluir",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { bill ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir débito?", color = TextPrimary) },
            text = {
                Text(
                    text = "Deseja excluir \"${bill.description}\"?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteBill(bill)
                    pendingDelete = null
                }) {
                    Text("Excluir", color = DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
internal fun TagChip(text: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
