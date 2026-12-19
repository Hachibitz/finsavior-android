package br.com.finsavior.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.finsavior.core.ui.components.ErrorBanner
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary

@Composable
fun PasswordRecoveryDialog(
    viewModel: AuthViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.recoveryState.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SurfaceSlate,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = PrimaryIndigo
                        )
                        Text(
                            text = "Recuperar senha",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (state.step) {
                    1 -> {
                        Text(
                            text = "Informe seu e-mail para receber o código de recuperação.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FinSaviorTextField(
                            value = state.email,
                            onValueChange = { v -> viewModel.updateRecovery { it.copy(email = v) } },
                            label = "E-mail",
                            placeholder = "voce@email.com",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        if (!state.error.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ErrorBanner(message = state.error!!)
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        GradientPrimaryButton(
                            text = "Enviar código",
                            loading = state.loading,
                            onClick = viewModel::sendRecoveryEmail
                        )
                    }

                    2 -> {
                        Text(
                            text = "Digite o código enviado para seu e-mail e defina a nova senha.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FinSaviorTextField(
                            value = state.token,
                            onValueChange = { v -> viewModel.updateRecovery { it.copy(token = v) } },
                            label = "Código",
                            placeholder = "Cole o código recebido",
                            leadingIcon = Icons.Rounded.Shield
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FinSaviorTextField(
                            value = state.newPassword,
                            onValueChange = { v ->
                                viewModel.updateRecovery { it.copy(newPassword = v) }
                            },
                            label = "Nova senha",
                            placeholder = "Mínimo 8 caracteres",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FinSaviorTextField(
                            value = state.confirmPassword,
                            onValueChange = { v ->
                                viewModel.updateRecovery { it.copy(confirmPassword = v) }
                            },
                            label = "Confirmar senha",
                            placeholder = "Repita a nova senha",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true
                        )
                        if (!state.error.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ErrorBanner(message = state.error!!)
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        GradientPrimaryButton(
                            text = "Redefinir senha",
                            loading = state.loading,
                            onClick = viewModel::submitResetPassword
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = { viewModel.updateRecovery { it.copy(step = 1) } },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(text = "Voltar", color = TextSecondary)
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessEmerald,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Senha redefinida!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Você já pode fazer login com sua nova senha.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            GradientPrimaryButton(
                                text = "Ir para o login",
                                onClick = onDismiss
                            )
                        }
                    }
                }
            }
        }
    }
}
