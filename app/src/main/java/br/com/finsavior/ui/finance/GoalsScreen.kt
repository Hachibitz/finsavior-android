package br.com.finsavior.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.Goal

@Composable
fun GoalsScreen(
    state: FinanceUiState,
    onCreateGoal: (name: String, target: Double, current: Double, deadline: String) -> Unit,
    onEditGoal: (Goal) -> Unit,
    onAddProgress: (Goal, Double) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onRequestAdvice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<Goal?>(null) }
    var goalToAddProgress by remember { mutableStateOf<Goal?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Minhas metas",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary
                )
                TextButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Rounded.Add, null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                    Text("Nova meta", color = PrimaryIndigo)
                }
            }
        }

        if (state.goals.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhuma meta cadastrada ainda. Crie sua primeira meta financeira!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.goals, key = { it.id }) { goal ->
                val progress = if (goal.targetAmount > 0) {
                    (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                } else 0f
                val pct = (progress * 100).toInt()
                val advice = state.goalAdvices[goal.id]
                val isAdviceLoading = state.loadingGoalAdviceId == goal.id

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, padding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Flag, null, tint = PrimaryIndigo)
                            Column {
                                Text(
                                    text = goal.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Prazo: ${goal.deadline}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { goalToEdit = goal }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Edit, "Editar", tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 1f) SuccessEmerald else PrimaryIndigo,
                        trackColor = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${FormatUtils.formatCurrency(goal.currentAmount)} / ${FormatUtils.formatCurrency(goal.targetAmount)} ($pct%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { goalToAddProgress = goal }) {
                            Text("+ Aportar", color = SuccessEmerald)
                        }
                        TextButton(
                            enabled = !isAdviceLoading,
                            onClick = { onRequestAdvice(goal.id) }
                        ) {
                            if (isAdviceLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = PrimaryIndigo)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                            }
                            Text(" Dica IA", color = PrimaryIndigo)
                        }
                    }

                    if (!advice.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 12.dp,
                            cornerRadius = 14.dp,
                            backgroundColor = PrimaryIndigo.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = advice,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        GoalFormDialog(
            title = "Nova meta",
            initialName = "",
            initialTarget = "",
            initialCurrent = "0",
            initialDeadline = "2027-12-31",
            onDismiss = { showAddDialog = false },
            onSave = { n, t, c, d ->
                onCreateGoal(n, t, c, d)
                showAddDialog = false
            }
        )
    }

    goalToEdit?.let { goal ->
        GoalFormDialog(
            title = "Editar meta",
            initialName = goal.name,
            initialTarget = goal.targetAmount.toString(),
            initialCurrent = goal.currentAmount.toString(),
            initialDeadline = goal.deadline,
            onDismiss = { goalToEdit = null },
            onSave = { n, t, c, d ->
                onEditGoal(goal.copy(name = n, targetAmount = t, currentAmount = c, deadline = d))
                goalToEdit = null
            }
        )
    }

    goalToAddProgress?.let { goal ->
        var amount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { goalToAddProgress = null },
            containerColor = SurfaceSlate,
            title = { Text("Adicionar aporte", color = TextPrimary) },
            text = {
                FinSaviorTextField(
                    amount,
                    { amount = it },
                    "Valor (R$)",
                    "500",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = (amount.replace(",", ".").toDoubleOrNull() ?: 0.0) > 0,
                    onClick = {
                        val delta = amount.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onAddProgress(goal, delta)
                        goalToAddProgress = null
                    }
                ) {
                    Text("Adicionar", color = SuccessEmerald)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToAddProgress = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun GoalFormDialog(
    title: String,
    initialName: String,
    initialTarget: String,
    initialCurrent: String,
    initialDeadline: String,
    onDismiss: () -> Unit,
    onSave: (name: String, target: Double, current: Double, deadline: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var target by remember { mutableStateOf(initialTarget) }
    var current by remember { mutableStateOf(initialCurrent) }
    var deadline by remember { mutableStateOf(initialDeadline) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceSlate,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FinSaviorTextField(name, { name = it }, "Nome", "Ex: Reserva de emergência")
                FinSaviorTextField(
                    target, { target = it }, "Valor alvo (R$)", "10000",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                FinSaviorTextField(
                    current, { current = it }, "Já guardado (R$)", "0",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                FinSaviorTextField(deadline, { deadline = it }, "Prazo (YYYY-MM-DD)", "2027-12-31")
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && (target.replace(",", ".").toDoubleOrNull() ?: 0.0) > 0,
                onClick = {
                    onSave(
                        name.trim(),
                        target.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        current.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        deadline.trim()
                    )
                }
            ) {
                Text("Salvar", color = PrimaryIndigo)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
