package br.com.finsavior.ui.support

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.network.ApiErrorParser
import br.com.finsavior.core.ui.components.ErrorBanner
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.data.model.SupportTicketRequest
import br.com.finsavior.data.model.UserProfile
import br.com.finsavior.data.repository.SupportRepository
import kotlinx.coroutines.launch

@Composable
fun SupportScreen(
    supportRepository: SupportRepository,
    profile: UserProfile? = null,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(profile?.name?.ifBlank { profile.firstName } ?: "") }
    var email by remember { mutableStateOf(profile?.email ?: "") }
    var emailConfirmation by remember { mutableStateOf(profile?.email ?: "") }
    var selectedType by remember { mutableStateOf("Dúvida") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }

    val ticketTypes = listOf("Dúvida", "Problema", "Sugestão", "Assinatura")

    FinSaviorBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        if (sent) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessEmerald,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Mensagem enviada!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Recebemos sua solicitação e responderemos no e-mail informado assim que possível.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))
                GradientPrimaryButton(text = "Voltar", onClick = onBack)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "Suporte",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "Como podemos ajudar você?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    padding = 24.dp
                ) {
                    FinSaviorTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = "Nome",
                        placeholder = "Seu nome completo",
                        leadingIcon = Icons.Rounded.Person
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FinSaviorTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (profile != null) emailConfirmation = it
                            error = null
                        },
                        enabled = profile == null,
                        label = "E-mail",
                        placeholder = "voce@email.com",
                        leadingIcon = Icons.Rounded.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    if (profile == null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FinSaviorTextField(
                            value = emailConfirmation,
                            onValueChange = { emailConfirmation = it; error = null },
                            label = "Confirmar e-mail",
                            placeholder = "Repita seu e-mail",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "ASSUNTO",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ticketTypes.take(2).forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryIndigo.copy(alpha = 0.25f),
                                    selectedLabelColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ticketTypes.drop(2).forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryIndigo.copy(alpha = 0.25f),
                                    selectedLabelColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    FinSaviorTextField(
                        value = message,
                        onValueChange = { message = it; error = null },
                        label = "Mensagem",
                        placeholder = "Descreva como podemos ajudar...",
                        leadingIcon = Icons.Rounded.Message,
                        singleLine = false,
                        maxLines = 5
                    )

                    if (!error.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        ErrorBanner(message = error!!)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    GradientPrimaryButton(
                        text = "Enviar mensagem",
                        loading = loading,
                        onClick = {
                            if (name.isBlank() || email.isBlank() || message.isBlank()) {
                                error = "Preencha todos os campos obrigatórios."
                                return@GradientPrimaryButton
                            }
                            if (profile == null && email != emailConfirmation) {
                                error = "Os e-mails não coincidem."
                                return@GradientPrimaryButton
                            }
                            loading = true
                            error = null
                            scope.launch {
                                val ticket = SupportTicketRequest(
                                    name = name.trim(),
                                    email = email.trim(),
                                    emailConfirmation = emailConfirmation.trim(),
                                    type = selectedType,
                                    message = message.trim(),
                                    isAuthenticated = profile != null
                                )
                                val result = if (profile != null) {
                                    supportRepository.sendAuthenticatedTicket(ticket)
                                } else {
                                    supportRepository.sendPublicTicket(ticket)
                                }
                                loading = false
                                result.onSuccess {
                                    sent = true
                                }.onFailure { err ->
                                    val parsed = ApiErrorParser.parse(err, "Erro ao enviar mensagem.")
                                    error = if (parsed.statusCode == 429) {
                                        "Muitas tentativas seguidas. Aguarde alguns minutos."
                                    } else {
                                        parsed.message
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
