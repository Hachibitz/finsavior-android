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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.components.CategoryIcons
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.CreditCard

@Composable
fun CardsScreen(
    state: FinanceUiState,
    onSelectCard: (String) -> Unit,
    onCreateCard: (name: String, styleKey: String) -> Unit,
    onEditCard: (CreditCard) -> Unit,
    onDeleteCard: (String) -> Unit,
    onAddCardExpense: (CreditCard?) -> Unit,
    onPayInvoice: (CreditCard, Double) -> Unit,
    onEditTransaction: (CardTransaction) -> Unit,
    onDeleteTransaction: (CardTransaction, Boolean) -> Unit,
    onOpenRecurring: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCardDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<CreditCard?>(null) }
    var cardToDelete by remember { mutableStateOf<CreditCard?>(null) }
    var txToDelete by remember { mutableStateOf<CardTransaction?>(null) }
    var deleteAllChecked by remember { mutableStateOf(false) }

    val activeCard = state.cards.firstOrNull { it.id == state.selectedCardId }

    val cardEntries = remember(state.cardTransactions, state.paymentCardBills, state.selectedCardId, activeCard) {
        val expenses = if (state.selectedCardId == null) {
            state.cardTransactions
        } else {
            state.cardTransactions.filter { it.cardId == state.selectedCardId }
        }
        val payments = state.paymentCardBills.filter { p ->
            state.selectedCardId == null ||
                p.cardId == state.selectedCardId ||
                (activeCard != null && p.description.contains(activeCard.name, ignoreCase = true))
        }
        (expenses + payments)
    }

    val totalExpenses = cardEntries.filter { it.billType != "PAYMENT" }.sumOf { it.amount }
    val totalPaid = cardEntries.filter { it.billType == "PAYMENT" }.sumOf { it.amount }
    val remainingInvoice = totalExpenses - totalPaid

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Seletor de cartões em pills + botão adicionar
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(state.cards, key = { it.id }) { card ->
                    val isSelected = card.id == state.selectedCardId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCard(card.id) },
                        label = { Text(card.name, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.White,
                            selectedLabelColor = Color(0xFF0F172A),
                            containerColor = SurfaceSlate,
                            labelColor = TextSecondary
                        )
                    )
                }
                item {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(1.dp, GlassBorder, CircleShape)
                            .clickable { showAddCardDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, "Novo cartão", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Cartão 3D visual
        item {
            if (activeCard != null) {
                val gradient = FormatUtils.cardGradientColors(activeCard.styleKey)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(gradient))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(26.dp))
                        .padding(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CreditCard, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(32.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("•••• ${activeCard.last4Digits}", color = Color.White.copy(alpha = 0.9f))
                                IconButton(
                                    onClick = { cardToEdit = activeCard },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    Icon(Icons.Rounded.Settings, "Editar cartão", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "FATURA ATUAL",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = FormatUtils.formatCurrency(remainingInvoice),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                            if (totalPaid > 0) {
                                Text(
                                    text = "Pago: ${FormatUtils.formatCurrency(totalPaid)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeCard.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarToday, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
                                Text("Venc. dia ${activeCard.dueDateStr}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAddCardDialog = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AddCard, null, tint = PrimaryIndigo, modifier = Modifier.size(40.dp))
                        Text("Adicionar primeiro cartão", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Grade de Ações (Pagar Fatura | Nova Despesa | Fixas & Parceladas)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CardActionTile(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Pagar Fatura",
                    tint = SuccessEmerald,
                    enabled = activeCard != null,
                    onClick = { activeCard?.let { onPayInvoice(it, remainingInvoice.coerceAtLeast(0.0)) } },
                    modifier = Modifier.weight(1f)
                )
                CardActionTile(
                    icon = Icons.Rounded.Add,
                    label = "Nova Despesa",
                    tint = DangerRose,
                    enabled = activeCard != null,
                    onClick = { onAddCardExpense(activeCard) },
                    modifier = Modifier.weight(1f)
                )
                CardActionTile(
                    icon = Icons.Rounded.Repeat,
                    label = "Fixas",
                    tint = Color(0xFF60A5FA),
                    enabled = true,
                    onClick = onOpenRecurring,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Cabeçalho lançamentos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lançamentos da fatura",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                IconButton(onClick = { onAddCardExpense(activeCard) }) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Adicionar gasto no cartão",
                        tint = PrimaryIndigo
                    )
                }
            }
        }

        if (cardEntries.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhum lançamento neste cartão no mês selecionado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(cardEntries, key = { "${it.billType}_${it.id}" }) { tx ->
                val isPayment = tx.billType == "PAYMENT"
                val cat = state.categories.firstOrNull { it.id.equals(tx.category, ignoreCase = true) }
                val tint = if (isPayment) SuccessEmerald else FormatUtils.parseHexColor(cat?.color)

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = 14.dp,
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPayment) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    CategoryIcons.resolve(cat?.icon ?: tx.category)
                                },
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.description,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TagChip(
                                    text = if (isPayment) "Pagamento" else FormatUtils.categoryLabel(tx.category),
                                    color = if (isPayment) SuccessEmerald else TextSecondary
                                )
                                tx.installments?.takeIf { it.total > 1 }?.let { inst ->
                                    TagChip("${inst.current}/${inst.total}", PrimaryIndigo)
                                }
                                if (tx.isRecurrent || tx.fixedBillId != null) {
                                    TagChip("Fixa", PrimaryIndigo)
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = (if (isPayment) "-" else "") + FormatUtils.formatCurrency(tx.amount),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isPayment) SuccessEmerald else TextPrimary
                            )
                            Row {
                                IconButton(
                                    onClick = { onEditTransaction(tx) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, "Editar", tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        deleteAllChecked = false
                                        txToDelete = tx
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCardDialog) {
        CardFormDialog(
            title = "Novo cartão",
            initialName = "",
            initialStyle = CreditCard.AVAILABLE_STYLES.first(),
            onDismiss = { showAddCardDialog = false },
            onSave = { name, style ->
                onCreateCard(name, style)
                showAddCardDialog = false
            }
        )
    }

    cardToEdit?.let { card ->
        CardFormDialog(
            title = "Editar cartão",
            initialName = card.name,
            initialStyle = card.styleKey,
            onDismiss = { cardToEdit = null },
            onDelete = {
                cardToEdit = null
                cardToDelete = card
            },
            onSave = { name, style ->
                onEditCard(card.copy(name = name, styleKey = style))
                cardToEdit = null
            }
        )
    }

    cardToDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { cardToDelete = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir cartão?", color = TextPrimary) },
            text = { Text("Deseja excluir \"${card.name}\"?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCard(card.id)
                    cardToDelete = null
                }) {
                    Text("Excluir", color = DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { cardToDelete = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    txToDelete?.let { tx ->
        val hasSeries = (tx.installments?.total ?: 0) > 1 || tx.isRecurrent || tx.fixedBillId != null
        AlertDialog(
            onDismissRequest = { txToDelete = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir lançamento?", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Deseja excluir \"${tx.description}\"?", color = TextSecondary)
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
                            Text("Excluir todas as ocorrências", color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTransaction(tx, deleteAllChecked)
                    txToDelete = null
                }) {
                    Text("Excluir", color = DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { txToDelete = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CardActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceSlate.copy(alpha = if (enabled) 0.9f else 0.45f))
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) tint else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) TextPrimary else TextMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun CardFormDialog(
    title: String,
    initialName: String,
    initialStyle: String,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedStyle by remember { mutableStateOf(initialStyle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceSlate,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FinSaviorTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nome do cartão",
                    placeholder = "Ex: Nubank, XP Infinite"
                )
                Text("COR", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CreditCard.AVAILABLE_STYLES) { key ->
                        val colors = FormatUtils.cardGradientColors(key)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .then(
                                    if (selectedStyle == key) {
                                        Modifier.border(2.dp, Color.White, CircleShape)
                                    } else Modifier
                                )
                                .clickable { selectedStyle = key }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave(name.trim(), selectedStyle) }
            ) {
                Text("Salvar", color = PrimaryIndigo)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Excluir", color = DangerRose)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        }
    )
}
