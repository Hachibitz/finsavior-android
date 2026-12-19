package br.com.finsavior.ui.auth

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.finsavior.core.auth.GoogleSignInHelper
import br.com.finsavior.core.ui.components.ErrorBanner
import br.com.finsavior.core.ui.components.FinSaviorLogo
import br.com.finsavior.core.ui.components.FinSaviorTextField
import br.com.finsavior.core.ui.components.GoogleSignInButton
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.data.repository.TermsRepository
import br.com.finsavior.ui.legal.LegalDocumentType
import br.com.finsavior.ui.legal.TermsDialog
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    termsRepository: TermsRepository,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val state by viewModel.loginState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showRecoveryDialog by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<LegalDocumentType?>(null) }
    var googleAcceptedTerms by remember { mutableStateOf(false) }

    FinSaviorBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FinSaviorLogo(size = 76.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "FinSavior",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                ),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Gerencie suas finanças com inteligência",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                padding = 24.dp
            ) {
                FinSaviorTextField(
                    value = state.username,
                    onValueChange = viewModel::onLoginUsernameChange,
                    label = "Usuário ou e-mail",
                    placeholder = "Digite seu usuário ou e-mail",
                    leadingIcon = Icons.Rounded.Person,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(16.dp))

                FinSaviorTextField(
                    value = state.password,
                    onValueChange = viewModel::onLoginPasswordChange,
                    label = "Senha",
                    placeholder = "••••••••",
                    leadingIcon = Icons.Rounded.Lock,
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.onRememberMeChange(!state.rememberMe) }
                    ) {
                        Checkbox(
                            checked = state.rememberMe,
                            onCheckedChange = viewModel::onRememberMeChange,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryIndigo,
                                uncheckedColor = TextMuted
                            )
                        )
                        Text(
                            text = "Lembrar de mim",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    TextButton(onClick = { showRecoveryDialog = true }) {
                        Text(
                            text = "ESQUECI A SENHA",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = PrimaryIndigo
                        )
                    }
                }

                if (!state.error.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ErrorBanner(message = state.error!!)
                }

                Spacer(modifier = Modifier.height(18.dp))

                GradientPrimaryButton(
                    text = "Entrar",
                    loading = state.loading,
                    enabled = !state.googleLoading,
                    onClick = { viewModel.submitLogin(onLoginSuccess) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
                    Text(
                        text = "OU CONTINUE COM",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        ),
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
                }

                Spacer(modifier = Modifier.height(18.dp))

                GoogleSignInButton(
                    label = "Continuar com Google",
                    loading = state.googleLoading,
                    enabled = !state.loading,
                    onClick = {
                        scope.launch {
                            GoogleSignInHelper.getGoogleIdToken(context)
                                .onSuccess { cred ->
                                    if (cred != null) {
                                        viewModel.onGoogleTokenReceived(
                                            idToken = cred.idToken,
                                            email = cred.email,
                                            onSuccess = onLoginSuccess
                                        )
                                    }
                                }
                                .onFailure { err ->
                                    viewModel.onGoogleSignInError(
                                        err.localizedMessage ?: "Falha ao autenticar com Google."
                                    )
                                }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Não tem uma conta? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Cadastre-se",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryIndigo,
                    modifier = Modifier.clickable(onClick = onNavigateToRegister)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .clickable(onClick = onOpenSupport)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PRECISA DE AJUDA?",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }
        }
    }

    if (showRecoveryDialog) {
        PasswordRecoveryDialog(
            viewModel = viewModel,
            onDismiss = {
                viewModel.resetRecoveryState()
                showRecoveryDialog = false
            }
        )
    }

    if (state.showGoogleRegisterDialog) {
        AlertDialog(
            onDismissRequest = {
                googleAcceptedTerms = false
                viewModel.dismissGoogleRegisterDialog()
            },
            containerColor = SurfaceSlate,
            title = {
                Text(text = "Criar conta com Google", color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Nenhuma conta encontrada para ${state.pendingGoogleEmail ?: "este e-mail"}. Deseja criar uma nova conta?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { googleAcceptedTerms = !googleAcceptedTerms }
                    ) {
                        Checkbox(
                            checked = googleAcceptedTerms,
                            onCheckedChange = { googleAcceptedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryIndigo)
                        )
                        Text(
                            text = "Aceito os Termos e Privacidade",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Ler Termos",
                            color = PrimaryIndigo,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clickable { activeLegalDoc = LegalDocumentType.TERMS }
                        )
                        Text(
                            text = "Ler Privacidade",
                            color = PrimaryIndigo,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clickable { activeLegalDoc = LegalDocumentType.PRIVACY }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = googleAcceptedTerms && !state.googleLoading,
                    onClick = { viewModel.confirmGoogleRegister(onLoginSuccess) }
                ) {
                    Text(text = "Criar conta", color = if (googleAcceptedTerms) PrimaryIndigo else TextMuted)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    googleAcceptedTerms = false
                    viewModel.dismissGoogleRegisterDialog()
                }) {
                    Text(text = "Cancelar", color = TextSecondary)
                }
            }
        )
    }

    activeLegalDoc?.let { docType ->
        TermsDialog(
            type = docType,
            termsRepository = termsRepository,
            onDismiss = { activeLegalDoc = null }
        )
    }
}
