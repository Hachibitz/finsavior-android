package br.com.finsavior.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.BillType
import br.com.finsavior.data.model.FixedBillGenerationStrategy

@Composable
fun TransactionFormDialog(
    state: FinanceUiState,
    onDismiss: () -> Unit,
    onSubmit: (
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
    ) -> Unit
) {
    var selectedTable by remember { mutableStateOf(BillTable.MAIN) }
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(state.categories.firstOrNull()?.id ?: "others") }
    var selectedCardId by remember { mutableStateOf(state.selectedCardId ?: state.cards.firstOrNull()?.id) }
    var isPaid by remember { mutableStateOf(false) }
    var isRecurrent by remember { mutableStateOf(false) }
    var installmentsText by remember { mutableStateOf("1") }

    val parsedAmount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val parsedInstallments = (installmentsText.toIntOrNull() ?: 1).coerceIn(1, 60)
    val canSave = description.isNotBlank() && parsedAmount > 0 &&
        (selectedTable != BillTable.CREDIT_CARD || selectedCardId != null)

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
                        text = "Nova transação",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Fechar", tint = TextSecondary)
                    }
                }

                // Tipo de tabela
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

                FinSaviorTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descrição",
                    placeholder = "Ex: Supermercado, Salário..."
                )

                FinSaviorTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "Valor (R$)",
                    placeholder = "0,00",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                if (selectedTable == BillTable.CREDIT_CARD && state.cards.isNotEmpty()) {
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

                Text("CATEGORIA", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.id,
                            onClick = { selectedCategory = cat.id },
                            label = { Text(FormatUtils.categoryLabel(cat.id)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo.copy(alpha = 0.28f),
                                selectedLabelColor = TextPrimary
                            )
                        )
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

                if (selectedTable != BillTable.ASSETS) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recorrente (conta fixa)?", color = TextPrimary)
                        Switch(checked = isRecurrent, onCheckedChange = { isRecurrent = it })
                    }

                    if (!isRecurrent) {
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
                    text = "Salvar",
                    enabled = canSave,
                    loading = state.isSaving,
                    onClick = {
                        val billType = if (selectedTable == BillTable.ASSETS) {
                            BillType.INCOME
                        } else {
                            BillType.EXPENSE
                        }
                        onSubmit(
                            description,
                            parsedAmount,
                            selectedCategory,
                            selectedTable,
                            billType,
                            isPaid,
                            isRecurrent,
                            if (isRecurrent) 1 else parsedInstallments,
                            selectedCardId,
                            null,
                            if (isRecurrent) FixedBillGenerationStrategy.MONTHLY_FIRST_DAY else null
                        )
                    }
                )
            }
        }
    }
}
