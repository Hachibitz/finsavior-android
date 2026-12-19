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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import br.com.finsavior.core.ui.theme.WarningAmber
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.FixedBill
import br.com.finsavior.data.model.FixedBillGenerationStrategy
import br.com.finsavior.data.model.InstallmentGroup
import br.com.finsavior.data.model.UpdateFixedBillPayload
import br.com.finsavior.data.model.UpdateInstallmentPayload
import java.util.Calendar

@Composable
fun RecurringAndInstallmentsScreen(
    state: FinanceUiState,
    onLoadData: () -> Unit,
    onToggleFixedActive: (FixedBill) -> Unit,
    onMigrateStrategy: (Long, FixedBillGenerationStrategy) -> Unit,
    onUpdateFixed: (Long, UpdateFixedBillPayload) -> Unit,
    onDeleteFixed: (Long, Boolean) -> Unit,
    onUpdateInstallment: (Long, UpdateInstallmentPayload) -> Unit,
    onDeleteInstallment: (Long, Boolean) -> Unit,
    onGenerateNextYear: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var tableFilter by remember { mutableStateOf("ALL") }
    var search by remember { mutableStateOf("") }
    var expandedInstallmentId by remember { mutableStateOf<Long?>(null) }

    var editingFixed by remember { mutableStateOf<FixedBill?>(null) }
    var deletingFixed by remember { mutableStateOf<FixedBill?>(null) }
    var deleteFutureOnly by remember { mutableStateOf(true) }

    var editingInstallment by remember { mutableStateOf<InstallmentGroup?>(null) }
    var deletingInstallment by remember { mutableStateOf<InstallmentGroup?>(null) }
    var deleteUnpaidOnly by remember { mutableStateOf(true) }

    val nextYear = remember { Calendar.getInstance().get(Calendar.YEAR) + 1 }

    LaunchedEffect(Unit) { onLoadData() }

    val filteredFixed = remember(state.fixedBills, tableFilter, search) {
        val q = search.trim().lowercase()
        state.fixedBills.filter { fb ->
            (tableFilter == "ALL" || fb.billTable.name == tableFilter) &&
                (q.isEmpty() || fb.billName.lowercase().contains(q))
        }
    }

    val filteredInstallments = remember(state.installments, tableFilter, search) {
        val q = search.trim().lowercase()
        state.installments.filter { inst ->
            (tableFilter == "ALL" || inst.billTable.name == tableFilter) &&
                (q.isEmpty() || inst.billName.lowercase().contains(q))
        }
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
                text = { Text("Fixas (${filteredFixed.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Parceladas (${filteredInstallments.size})") }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Buscar por nome...", color = TextMuted) },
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

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf(
                    "ALL" to "Todas",
                    "MAIN" to "Débito",
                    "CREDIT_CARD" to "Cartão",
                    "ASSETS" to "Renda"
                )
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = tableFilter == key,
                        onClick = { tableFilter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryIndigo.copy(alpha = 0.25f),
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
            }

            if (selectedTab == 0) {
                OutlinedButton(
                    onClick = { onGenerateNextYear(nextYear) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                    Text("  Gerar contas fixas de $nextYear", color = PrimaryIndigo)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedTab == 0) {
                if (filteredFixed.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Nenhuma conta fixa encontrada.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(filteredFixed, key = { it.id }) { fb ->
                        val cat = state.categories.firstOrNull {
                            it.id.equals(fb.billCategory, ignoreCase = true)
                        }
                        val catColor = FormatUtils.parseHexColor(cat?.color)
                        val originLabel = when (fb.billTable) {
                            BillTable.CREDIT_CARD -> state.cards.firstOrNull { it.id == fb.cardId }?.name ?: "Cartão"
                            BillTable.ASSETS -> "Renda"
                            else -> "Débito"
                        }
                        val strategyLabel = if (fb.generationStrategy == FixedBillGenerationStrategy.YEARLY_UPFRONT) {
                            "Anual"
                        } else {
                            "Mensal"
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp, cornerRadius = 20.dp) {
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
                                        imageVector = CategoryIcons.resolve(cat?.icon ?: fb.billCategory),
                                        contentDescription = null,
                                        tint = catColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fb.billName,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = FormatUtils.formatCurrency(fb.billValue),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (fb.billTable == BillTable.ASSETS) SuccessEmerald else DangerRose
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TagChip(originLabel, if (fb.billTable == BillTable.CREDIT_CARD) WarningAmber else PrimaryIndigo)
                                        TagChip(strategyLabel, Color(0xFF60A5FA))
                                        TagChip(
                                            text = if (fb.active) "Ativa" else "Pausada",
                                            color = if (fb.active) SuccessEmerald else TextMuted
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    val nextStrategy = if (fb.generationStrategy == FixedBillGenerationStrategy.YEARLY_UPFRONT) {
                                        FixedBillGenerationStrategy.MONTHLY_FIRST_DAY
                                    } else {
                                        FixedBillGenerationStrategy.YEARLY_UPFRONT
                                    }
                                    onMigrateStrategy(fb.id, nextStrategy)
                                }) {
                                    Text(
                                        text = if (fb.generationStrategy == FixedBillGenerationStrategy.YEARLY_UPFRONT) {
                                            "Mudar p/ Mensal"
                                        } else {
                                            "Gerar ano todo"
                                        },
                                        color = Color(0xFF93C5FD),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Row {
                                    IconButton(onClick = { onToggleFixedActive(fb) }) {
                                        Icon(
                                            imageVector = if (fb.active) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                            contentDescription = "Pausar/Ativar",
                                            tint = if (fb.active) PrimaryIndigo else SuccessEmerald
                                        )
                                    }
                                    IconButton(onClick = { editingFixed = fb }) {
                                        Icon(Icons.Rounded.Edit, "Editar", tint = PrimaryIndigo)
                                    }
                                    IconButton(onClick = {
                                        deleteFutureOnly = true
                                        deletingFixed = fb
                                    }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (filteredInstallments.isEmpty()) {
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
                    items(filteredInstallments, key = { it.id }) { inst ->
                        val isExpanded = expandedInstallmentId == inst.id
                        val cat = state.categories.firstOrNull {
                            it.id.equals(inst.billCategory, ignoreCase = true)
                        }
                        val catColor = FormatUtils.parseHexColor(cat?.color)

                        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp, cornerRadius = 20.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedInstallmentId = if (isExpanded) null else inst.id
                                    },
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
                                        imageVector = if (inst.billTable == BillTable.CREDIT_CARD) {
                                            Icons.Rounded.CreditCard
                                        } else {
                                            CategoryIcons.resolve(cat?.icon ?: inst.billCategory)
                                        },
                                        contentDescription = null,
                                        tint = catColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inst.billName,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${inst.paidCount}/${inst.totalInstallments} pagas • Restam ${FormatUtils.formatCurrency(inst.remainingValue)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = FormatUtils.formatCurrency(inst.billValue),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DangerRose
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = TextMuted
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { editingInstallment = inst }) {
                                    Icon(Icons.Rounded.Edit, "Editar", tint = PrimaryIndigo)
                                }
                                IconButton(onClick = {
                                    deleteUnpaidOnly = true
                                    deletingInstallment = inst
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f))
                                }
                            }

                            if (isExpanded && inst.bills.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    inst.bills.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.White.copy(alpha = 0.04f))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (item.paid) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (item.paid) SuccessEmerald else TextMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "${item.currentInstallment ?: "?"}/${item.installmentCount ?: inst.totalInstallments} • ${item.billDate}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                            Text(
                                                text = FormatUtils.formatCurrency(item.billValue),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (item.paid) SuccessEmerald else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Editar Fixa
    editingFixed?.let { fb ->
        var name by remember { mutableStateOf(fb.billName) }
        var valueText by remember { mutableStateOf(fb.billValue.toString()) }
        var applyFuture by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { editingFixed = null },
            containerColor = SurfaceSlate,
            title = { Text("Editar conta fixa", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FinSaviorTextField(name, { name = it }, "Nome", "Ex: Aluguel")
                    FinSaviorTextField(
                        valueText, { valueText = it }, "Valor (R$)", "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { applyFuture = !applyFuture }
                    ) {
                        Checkbox(checked = applyFuture, onCheckedChange = { applyFuture = it })
                        Text("Aplicar às parcelas futuras abertas", color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && (valueText.replace(",", ".").toDoubleOrNull() ?: 0.0) > 0,
                    onClick = {
                        onUpdateFixed(
                            fb.id,
                            UpdateFixedBillPayload(
                                billName = name.trim(),
                                billValue = valueText.replace(",", ".").toDoubleOrNull() ?: fb.billValue,
                                billCategory = fb.billCategory,
                                billTable = fb.billTable,
                                cardId = fb.cardId,
                                dayOfMonth = fb.dayOfMonth,
                                generationStrategy = fb.generationStrategy,
                                active = fb.active,
                                applyToFutureOpenBills = applyFuture
                            )
                        )
                        editingFixed = null
                    }
                ) {
                    Text("Salvar", color = PrimaryIndigo)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingFixed = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Modal Excluir Fixa
    deletingFixed?.let { fb ->
        AlertDialog(
            onDismissRequest = { deletingFixed = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir conta fixa?", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Deseja excluir \"${fb.billName}\"?", color = TextSecondary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { deleteFutureOnly = !deleteFutureOnly }
                    ) {
                        Checkbox(checked = deleteFutureOnly, onCheckedChange = { deleteFutureOnly = it })
                        Text("Excluir apenas lançamentos futuros em aberto", color = TextPrimary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteFixed(fb.id, deleteFutureOnly)
                    deletingFixed = null
                }) {
                    Text("Excluir", color = DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingFixed = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Modal Editar Parcelamento
    editingInstallment?.let { inst ->
        var name by remember { mutableStateOf(inst.billName) }
        var valueText by remember { mutableStateOf(inst.billValue.toString()) }
        var unpaidOnly by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { editingInstallment = null },
            containerColor = SurfaceSlate,
            title = { Text("Editar parcelamento", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FinSaviorTextField(name, { name = it }, "Nome", "Ex: Notebook")
                    FinSaviorTextField(
                        valueText, { valueText = it }, "Valor da parcela (R$)", "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { unpaidOnly = !unpaidOnly }
                    ) {
                        Checkbox(checked = unpaidOnly, onCheckedChange = { unpaidOnly = it })
                        Text("Aplicar apenas às parcelas não pagas", color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && (valueText.replace(",", ".").toDoubleOrNull() ?: 0.0) > 0,
                    onClick = {
                        onUpdateInstallment(
                            inst.id,
                            UpdateInstallmentPayload(
                                billName = name.trim(),
                                billValue = valueText.replace(",", ".").toDoubleOrNull() ?: inst.billValue,
                                billCategory = inst.billCategory,
                                billTable = inst.billTable,
                                cardId = inst.cardId,
                                applyToUnpaidOnly = unpaidOnly
                            )
                        )
                        editingInstallment = null
                    }
                ) {
                    Text("Salvar", color = PrimaryIndigo)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingInstallment = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Modal Excluir Parcelamento
    deletingInstallment?.let { inst ->
        AlertDialog(
            onDismissRequest = { deletingInstallment = null },
            containerColor = SurfaceSlate,
            title = { Text("Excluir parcelamento?", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Deseja excluir \"${inst.billName}\"?", color = TextSecondary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { deleteUnpaidOnly = !deleteUnpaidOnly }
                    ) {
                        Checkbox(checked = deleteUnpaidOnly, onCheckedChange = { deleteUnpaidOnly = it })
                        Text("Excluir apenas parcelas não pagas", color = TextPrimary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteInstallment(inst.id, deleteUnpaidOnly)
                    deletingInstallment = null
                }) {
                    Text("Excluir", color = DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingInstallment = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}
