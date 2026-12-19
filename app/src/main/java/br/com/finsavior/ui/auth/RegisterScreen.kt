package br.com.finsavior.ui.auth

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.finsavior.core.ui.components.ErrorBanner
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.data.repository.TermsRepository
import br.com.finsavior.ui.legal.LegalDocumentType
import br.com.finsavior.ui.legal.TermsDialog

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    termsRepository: TermsRepository,
    onBackToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val state by viewModel.registerState.collectAsState()
    var activeLegalDoc by remember { mutableStateOf<LegalDocumentType?>(null) }

    FinSaviorBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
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
                IconButton(onClick = onBackToLogin) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Voltar para o login",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                padding = 24.dp
            ) {
                Text(
                    text = "Criar conta",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Comece a organizar sua vida financeira hoje",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))

                FinSaviorTextField(
                    value = state.firstName,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(firstName = v) } },
                    label = "Nome",
                    placeholder = "Seu nome",
                    leadingIcon = Icons.Rounded.Person,
                    errorMessage = state.fieldErrors["firstName"],
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.lastName,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(lastName = v) } },
                    label = "Sobrenome",
                    placeholder = "Seu sobrenome",
                    leadingIcon = Icons.Rounded.Person,
                    errorMessage = state.fieldErrors["lastName"],
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.username,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(username = v) } },
                    label = "Usuário",
                    placeholder = "Mínimo 4 caracteres",
                    leadingIcon = Icons.Rounded.Person,
                    errorMessage = state.fieldErrors["username"],
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.email,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(email = v) } },
                    label = "E-mail",
                    placeholder = "voce@email.com",
                    leadingIcon = Icons.Rounded.Email,
                    errorMessage = state.fieldErrors["email"],
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.emailConfirmation,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(emailConfirmation = v) } },
                    label = "Confirmar e-mail",
                    placeholder = "Repita seu e-mail",
                    leadingIcon = Icons.Rounded.Email,
                    errorMessage = state.fieldErrors["emailConfirmation"],
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.password,
                    onValueChange = { v -> viewModel.updateRegisterField { it.copy(password = v) } },
                    label = "Senha",
                    placeholder = "Crie uma senha forte",
                    leadingIcon = Icons.Rounded.Lock,
                    isPassword = true,
                    errorMessage = state.fieldErrors["password"],
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(10.dp))
                PasswordCriteriaChecklist(criteria = state.passwordCriteria)

                Spacer(modifier = Modifier.height(12.dp))

                FinSaviorTextField(
                    value = state.passwordConfirmation,
                    onValueChange = { v ->
                        viewModel.updateRegisterField { it.copy(passwordConfirmation = v) }
                    },
                    label = "Confirmar senha",
                    placeholder = "Repita sua senha",
                    leadingIcon = Icons.Rounded.Lock,
                    isPassword = true,
                    errorMessage = state.fieldErrors["passwordConfirmation"],
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = state.acceptedTerms,
                        onCheckedChange = { checked ->
                            viewModel.updateRegisterField { it.copy(acceptedTerms = checked) }
                        },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryIndigo)
                    )
                    Column {
                        Text(
                            text = "Li e aceito os documentos:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Termos de Uso",
                                color = PrimaryIndigo,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clickable {
                                    activeLegalDoc = LegalDocumentType.TERMS
                                }
                            )
                            Text(
                                text = "Política de Privacidade",
                                color = PrimaryIndigo,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clickable {
                                    activeLegalDoc = LegalDocumentType.PRIVACY
                                }
                            )
                        }
                    }
                }

                if (!state.error.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ErrorBanner(message = state.error!!)
                }

                Spacer(modifier = Modifier.height(20.dp))

                GradientPrimaryButton(
                    text = "Criar conta",
                    loading = state.loading,
                    enabled = state.isFormValid,
                    onClick = { viewModel.submitRegister(onRegisterSuccess) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    activeLegalDoc?.let { docType ->
        TermsDialog(
            type = docType,
            termsRepository = termsRepository,
            onDismiss = { activeLegalDoc = null }
        )
    }
}

@Composable
private fun PasswordCriteriaChecklist(criteria: PasswordCriteria) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CriteriaRow("Mínimo de 8 caracteres", criteria.hasMinLength)
        CriteriaRow("Uma letra maiúscula (A-Z)", criteria.hasUpperCase)
        CriteriaRow("Uma letra minúscula (a-z)", criteria.hasLowerCase)
        CriteriaRow("Um número (0-9)", criteria.hasNumber)
        CriteriaRow("Um caractere especial (@\$!%*?&)", criteria.hasSpecialChar)
    }
}

@Composable
private fun CriteriaRow(text: String, met: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) SuccessEmerald else TextMuted,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = if (met) SuccessEmerald else TextMuted
        )
    }
}
