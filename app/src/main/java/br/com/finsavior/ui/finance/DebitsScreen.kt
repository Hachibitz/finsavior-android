package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.components.CategoryIcons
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
    onAddBill: () -> Unit,
    onEditBill: (Bill) -> Unit,
    onTogglePaid: (Bill) -> Unit,
    onDeleteBill: (Bill, Boolean) -> Unit,
    onOpenRecurring: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<Bill?>(null) }
    var deleteAllChecked by remember { mutableStateOf(false) }

    val total = state.bills.sumOf { it.amount }
    val paid = state.bills.filter { it.isPaid }.sumOf { it.amount }
    val progress = if (total > 0) (paid / total).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Total + badge contagem
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL A PAGAR",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = FormatUtils.formatCurrency(total),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(DangerRose, Color(0xFFEA580C)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.bills.size.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Progresso mensal
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Progresso mensal", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        "${(progress * 100).toInt()}% pago (${FormatUtils.formatCurrency(paid)})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SuccessEmerald
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = SuccessEmerald,
                    trackColor = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // Barra de ações
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contas do mês",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenRecurring,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Repeat, null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fixas", color = Color(0xFF93C5FD), style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = onAddBill) {
                        Icon(Icons.Rounded.Add, null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                        Text("Nova", color = PrimaryIndigo)
                    }
                }
            }
        }

        if (state.bills.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhum débito neste mês. Toque em \"Nova\" ou no + para adicionar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.bills, key = { it.id }) { bill ->
                val cat = state.categories.firstOrNull {
                    it.id.equals(bill.category, ignoreCase = true) || it.name.equals(bill.category, ignoreCase = true)
                }
                val catColor = if (bill.isPaid) SuccessEmerald else FormatUtils.parseHexColor(cat?.color)

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = 14.dp,
                    cornerRadius = 18.dp,
                    borderColor = if (bill.isPaid) SuccessEmerald.copy(alpha = 0.28f) else Color(0x14FFFFFF)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Ícone real da categoria
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(catColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = CategoryIcons.resolve(cat?.icon ?: bill.category),
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.description,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (bill.isPaid) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (bill.isPaid) SuccessEmerald.copy(alpha = 0.9f) else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = FormatUtils.categoryLabel(cat?.id ?: bill.category),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                bill.purchaseDate?.takeIf { it.isNotBlank() }?.let {
                                    Text(
                                        text = "• ${it.take(10)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 3.dp)
                            ) {
                                if (bill.isRecurrent || bill.fixedBillId != null) {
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
                                color = if (bill.isPaid) SuccessEmerald else TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onEditBill(bill) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar",
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        deleteAllChecked = false
                                        pendingDelete = bill
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Excluir",
                                        tint = DangerRose.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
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
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { bill ->
        val hasSeries = (bill.installments?.total ?: 0) > 1 || bill.isRecurrent || bill.fixedBillId != null
        val isInstallment = (bill.installments?.total ?: 0) > 1
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir débito?", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Deseja excluir \"${bill.description}\"?",
                        color = TextSecondary
                    )
                    if (hasSeries) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { deleteAllChecked = !deleteAllChecked }
                        ) {
                            Checkbox(
                                checked = deleteAllChecked,
                                onCheckedChange = { deleteAllChecked = it },
                                colors = CheckboxDefaults.colors(checkedColor = DangerRose)
                            )
                            Text(
                                text = if (isInstallment) {
                                    "Excluir todas as parcelas"
                                } else {
                                    "Excluir em todos os meses"
                                },
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteBill(bill, deleteAllChecked)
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
internal fun TagChip(text: String, color: Color) {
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
