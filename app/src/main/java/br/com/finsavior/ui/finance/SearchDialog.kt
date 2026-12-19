package br.com.finsavior.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils

private data class SearchResultItem(
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isIncome: Boolean
)

@Composable
fun SearchDialog(
    state: FinanceUiState,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val allItems = remember(state.bills, state.cardTransactions, state.assets) {
        buildList {
            state.bills.forEach {
                add(SearchResultItem(it.description, "Débito • ${FormatUtils.categoryLabel(it.category)}", it.amount, false))
            }
            state.cardTransactions.forEach {
                add(SearchResultItem(it.description, "Cartão • ${FormatUtils.categoryLabel(it.category)}", it.amount, false))
            }
            state.assets.forEach {
                add(SearchResultItem(it.description, "Entrada / Ativo", it.amount, true))
            }
        }
    }

    val filtered = remember(query, allItems) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allItems else allItems.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = SurfaceSlate,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Buscar no mês",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Fechar", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FinSaviorTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "Pesquisar",
                    placeholder = "Descrição ou categoria...",
                    leadingIcon = Icons.Rounded.Search
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhum resultado encontrado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        items(filtered) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        Text(item.subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    }
                                    Text(
                                        text = FormatUtils.formatCurrency(item.amount),
                                        color = if (item.isIncome) SuccessEmerald else DangerRose,
                                        fontWeight = FontWeight.Bold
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
