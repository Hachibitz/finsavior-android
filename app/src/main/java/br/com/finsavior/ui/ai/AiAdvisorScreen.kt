package br.com.finsavior.ui.ai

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.components.SaviIcon
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.data.model.AiAnalysis
import br.com.finsavior.ui.finance.FinanceUiState

@Composable
fun AiAdvisorScreen(
    state: FinanceUiState,
    onLoadAnalyses: () -> Unit,
    onGenerateReport: (String?) -> Unit,
    onDeleteAnalysis: (String) -> Unit,
    onLoadChat: () -> Unit,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) }
    var selectedAnalysis by remember { mutableStateOf<AiAnalysis?>(null) }
    var showGenerateDialog by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }

    LaunchedEffect(subTab) {
        if (subTab == 0) onLoadAnalyses() else onLoadChat()
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = Color.Transparent,
            contentColor = PrimaryIndigo
        ) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                icon = { Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp)) },
                text = { Text("Análises") }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                icon = { Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp)) },
                text = { Text("Chat Savi") }
            )
        }

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            SaviIcon(size = 92.dp)
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(SuccessEmerald)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Consultor Savi IA",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                        Text(
                            text = "Análises inteligentes dos seus gastos e metas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        GradientPrimaryButton(
                            text = if (state.generatingReport) "Gerando análise..." else "Gerar nova análise",
                            loading = state.generatingReport,
                            trailingIcon = Icons.Rounded.AutoAwesome,
                            onClick = { showGenerateDialog = true }
                        )
                    }
                }

                if (state.loadingAnalyses) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryIndigo)
                        }
                    }
                } else if (state.analyses.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Você ainda não gerou nenhuma análise. Toque no botão acima para começar!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(state.analyses, key = { it.id }) { analysis ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAnalysis = analysis },
                            padding = 16.dp,
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = PrimaryIndigo,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PrimaryIndigo.copy(alpha = 0.14f))
                                        .padding(9.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Análise • ${analysis.startDate.take(10)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = analysis.resultAnalysis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteAnalysis(analysis.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Excluir", tint = DangerRose.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Aba Chat com Savi
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SaviIcon(size = 36.dp)
                        Text("Savi Online", color = SuccessEmerald, style = MaterialTheme.typography.labelMedium)
                    }
                    if (state.chatMessages.isNotEmpty()) {
                        TextButton(onClick = onClearChat) {
                            Text("Limpar chat", color = TextSecondary)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    if (state.chatMessages.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Pergunte qualquer coisa sobre suas finanças do mês! Ex: \"Onde estou gastando mais?\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        items(state.chatMessages) { msg ->
                            val isUser = msg.role == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (isUser) PrimaryIndigo else SurfaceSlate)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = msg.content,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 84.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Pergunte para a Savi...", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryIndigo,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        enabled = chatInput.isNotBlank() && !state.sendingChat,
                        onClick = {
                            onSendChat(chatInput)
                            chatInput = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryIndigo)
                    ) {
                        if (state.sendingChat) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, "Enviar", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showGenerateDialog) {
        var customPrompt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGenerateDialog = false },
            containerColor = SurfaceSlate,
            title = { Text("Gerar análise IA", color = TextPrimary) },
            text = {
                FinSaviorTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    label = "Foco da análise (opcional)",
                    placeholder = "Ex: Como economizar nos cartões?",
                    singleLine = false,
                    maxLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onGenerateReport(customPrompt.takeIf { it.isNotBlank() })
                    showGenerateDialog = false
                }) {
                    Text("Gerar", color = PrimaryIndigo)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGenerateDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    selectedAnalysis?.let { analysis ->
        AlertDialog(
            onDismissRequest = { selectedAnalysis = null },
            containerColor = SurfaceSlate,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Relatório IA", color = TextPrimary, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { selectedAnalysis = null }) {
                        Icon(Icons.Rounded.Close, "Fechar", tint = TextSecondary)
                    }
                }
            },
            text = {
                Text(
                    text = analysis.resultAnalysis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedAnalysis = null }) {
                    Text("Fechar", color = PrimaryIndigo)
                }
            }
        )
    }
}
