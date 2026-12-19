package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.ui.theme.WarningAmber
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.AssetType

@Composable
fun AssetsScreen(
    state: FinanceUiState,
    onAddAsset: () -> Unit,
    onEditAsset: (Asset) -> Unit,
    onDeleteAsset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = state.assets.sumOf { it.amount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, padding = 18.dp) {
                Text(
                    text = "MINHAS ENTRADAS E ATIVOS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = FormatUtils.formatCurrency(total),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = SuccessEmerald
                )
            }
        }

        item {
            Button(
                onClick = onAddAsset,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessEmerald,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.Add, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adicionar Entrada", fontWeight = FontWeight.Bold)
            }
        }

        if (state.assets.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhuma entrada registrada neste mês.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.assets, key = { it.id }) { asset ->
                val (icon, tint, label) = when (asset.type) {
                    AssetType.SALARY -> Triple(Icons.Rounded.Work, SuccessEmerald, "Salário")
                    AssetType.SAVINGS -> Triple(Icons.Rounded.Savings, PrimaryIndigo, "Poupança")
                    AssetType.INVESTMENT -> Triple(Icons.Rounded.TrendingUp, WarningAmber, "Investimento")
                    AssetType.OTHER -> Triple(Icons.Rounded.AccountBalanceWallet, TextSecondary, "Outro")
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = 0.dp,
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(72.dp)
                                .background(tint)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.14f))
                                    .padding(9.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = asset.description,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = FormatUtils.formatCurrency(asset.amount),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessEmerald
                                )
                                Text(
                                    text = "Tipo: $label",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditAsset(asset) }) {
                                    Icon(Icons.Rounded.Edit, "Editar", tint = PrimaryIndigo)
                                }
                                IconButton(onClick = { onDeleteAsset(asset.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
