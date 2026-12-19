package br.com.finsavior.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.finsavior.core.ui.components.CategoryIcons
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.BillDTO
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.BillType
import br.com.finsavior.data.model.FixedBillGenerationStrategy

data class TransactionFormPreset(
    val editingId: Long? = null,
    val title: String = "Nova transação",
    val table: BillTable = BillTable.MAIN,
    val type: BillType = BillType.EXPENSE,
    val description: String = "",
    val amount: Double? = null,
    val category: String = "others",
    val isPaid: Boolean = false,
    val isRecurrent: Boolean = false,
    val installmentCount: Int = 1,
    val currentInstallment: Int = 1,
    val cardId: String? = null,
    val purchaseDate: String? = null,
    val fixedStrategy: FixedBillGenerationStrategy? = null,
    val existingBillDate: String? = null
)

@Composable
fun TransactionFormDialog(
    state: FinanceUiState,
    preset: TransactionFormPreset = TransactionFormPreset(),
    onDismiss: () -> Unit,
    onCreate: (
        description: String,
        amount: Double,
        category: String,
        table: BillTable,
        type: BillType,
        isPaid: Boolean,
        isRecurrent: Boolean,
        installmentCount: Int,
        cardId: String?,
        purchaseDate: String?,
        fixedStrategy: FixedBillGenerationStrategy?
    ) -> Unit,
    onUpdate: (BillDTO) -> Unit
) {
    val isEditing = preset.editingId != null
    val isPaymentMode = preset.table == BillTable.PAYMENT_CARD

    var selectedTable by remember { mutableStateOf(preset.table) }
    var description by remember { mutableStateOf(preset.description) }
    var amountText by remember {
        mutableStateOf(
            preset.amount?.takeIf { it > 0 }?.let { String.format("%.2f", it).replace(".", ",") } ?: ""
        )
    }
    var selectedCategory by remember {
        mutableStateOf(preset.category.ifBlank { state.categories.firstOrNull()?.id ?: "others" })
    }
    var selectedCardId by remember {
        mutableStateOf(preset.cardId ?: state.selectedCardId ?: state.cards.firstOrNull()?.id)
    }
    var purchaseDate by remember { mutableStateOf(preset.purchaseDate ?: "") }
    var isPaid by remember { mutableStateOf(preset.isPaid) }
    var isRecurrent by remember { mutableStateOf(preset.isRecurrent) }
    var fixedStrategy by remember {
        mutableStateOf(preset.fixedStrategy ?: FixedBillGenerationStrategy.YEARLY_UPFRONT)
    }
    var installmentsText by remember { mutableStateOf(preset.installmentCount.coerceAtLeast(1).toString()) }

    val parsedAmount = amountText.replace(".", "").replace(",", ".").toDoubleOrNull()
        ?: amountText.replace(",", ".").toDoubleOrNull()
        ?: 0.0
    val parsedInstallments = (installmentsText.toIntOrNull() ?: 1).coerceIn(1, 60)
    val needsCard = selectedTable == BillTable.CREDIT_CARD || selectedTable == BillTable.PAYMENT_CARD
    val canSave = description.isNotBlank() && parsedAmount > 0 && (!needsCard || selectedCardId != null)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = SurfaceSlate,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Fechar", tint = TextSecondary)
                    }
                }

                if (!isEditing && !isPaymentMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            BillTable.MAIN to "Débito",
                            BillTable.CREDIT_CARD to "Cartão",
                            BillTable.ASSETS to "Entrada"
                        ).forEach { (table, label) ->
                            FilterChip(
                                selected = selectedTable == table,
                                onClick = { selectedTable = table },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryIndigo.copy(alpha = 0.28f),
                                    selectedLabelColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                FinSaviorTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = if (isPaymentMode) "Descrição do pagamento" else "Descrição",
                    placeholder = if (isPaymentMode) "Ex: Pagamento fatura Nubank" else "Ex: Supermercado, Salário..."
                )

                FinSaviorTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "Valor (R$)",
                    placeholder = "0,00",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                FinSaviorTextField(
                    value = purchaseDate,
                    onValueChange = { purchaseDate = it },
                    label = "Data da compra/lançamento (opcional)",
                    placeholder = "YYYY-MM-DD"
                )

                if (needsCard && state.cards.isNotEmpty()) {
                    Text("CARTÃO", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.cards, key = { it.id }) { card ->
                            FilterChip(
                                selected = selectedCardId == card.id,
                                onClick = { selectedCardId = card.id },
                                label = { Text(card.name) }
                            )
                        }
                    }
                }

                if (!isPaymentMode && selectedTable != BillTable.ASSETS) {
                    Text("CATEGORIA", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.id,
                                onClick = { selectedCategory = cat.id },
                                leadingIcon = {
                                    Icon(
                                        imageVector = CategoryIcons.resolve(cat.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(FormatUtils.categoryLabel(cat.id)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryIndigo.copy(alpha = 0.28f),
                                    selectedLabelColor = TextPrimary
                                )
                            )
                        }
                    }
                }

                if (selectedTable == BillTable.MAIN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Já foi pago?", color = TextPrimary)
                        Switch(checked = isPaid, onCheckedChange = { isPaid = it })
                    }
                }

                if (!isPaymentMode && selectedTable != BillTable.ASSETS && !isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recorrente (conta fixa)?", color = TextPrimary)
                        Switch(checked = isRecurrent, onCheckedChange = { isRecurrent = it })
                    }

                    if (isRecurrent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = fixedStrategy == FixedBillGenerationStrategy.YEARLY_UPFRONT,
                                onClick = { fixedStrategy = FixedBillGenerationStrategy.YEARLY_UPFRONT },
                                label = { Text("Gerar ano todo") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = fixedStrategy == FixedBillGenerationStrategy.MONTHLY_FIRST_DAY,
                                onClick = { fixedStrategy = FixedBillGenerationStrategy.MONTHLY_FIRST_DAY },
                                label = { Text("Gerar mensal") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        FinSaviorTextField(
                            value = installmentsText,
                            onValueChange = { installmentsText = it.filter(Char::isDigit) },
                            label = "Parcelas",
                            placeholder = "1",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                GradientPrimaryButton(
                    text = if (isEditing) "Salvar alterações" else if (isPaymentMode) "Registrar pagamento" else "Salvar",
                    enabled = canSave,
                    loading = state.isSaving,
                    onClick = {
                        val billType = when (selectedTable) {
                            BillTable.ASSETS -> BillType.INCOME
                            BillTable.PAYMENT_CARD -> BillType.PAYMENT
                            else -> BillType.EXPENSE
                        }

                        if (isEditing && preset.editingId != null) {
                            onUpdate(
                                BillDTO(
                                    id = preset.editingId,
                                    billName = description.trim(),
                                    billValue = parsedAmount,
                                    billCategory = selectedCategory,
                                    billDate = preset.existingBillDate ?: "",
                                    billTable = selectedTable,
                                    billType = billType.name,
                                    paid = isPaid,
                                    isRecurrent = isRecurrent,
                                    isInstallment = preset.installmentCount > 1,
                                    installmentCount = if (preset.installmentCount > 1) preset.installmentCount else 0,
                                    currentInstallment = preset.currentInstallment,
                                    cardId = if (needsCard) selectedCardId else null,
                                    purchaseDate = purchaseDate.takeIf { it.isNotBlank() },
                                    fixedBillGenerationStrategy = preset.fixedStrategy
                                )
                            )
                        } else {
                            onCreate(
                                description,
                                parsedAmount,
                                if (isPaymentMode) "others" else selectedCategory,
                                selectedTable,
                                billType,
                                if (isPaymentMode) true else isPaid,
                                isRecurrent,
                                if (isRecurrent || isPaymentMode) 1 else parsedInstallments,
                                selectedCardId,
                                purchaseDate.takeIf { it.isNotBlank() },
                                if (isRecurrent) fixedStrategy else null
                            )
                        }
                    }
                )
            }
        }
    }
}
