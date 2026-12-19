package br.com.finsavior.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.finsavior.core.di.AppContainer
import br.com.finsavior.core.ui.components.FinSaviorLogo
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.GlassCard
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.ui.auth.AuthViewModel
import br.com.finsavior.ui.auth.LoginScreen
import br.com.finsavior.ui.auth.RegisterScreen
import br.com.finsavior.ui.finance.FinanceViewModel
import br.com.finsavior.ui.finance.MainShellScreen
import br.com.finsavior.ui.onboarding.OnboardingScreen
import br.com.finsavior.ui.support.SupportScreen

object AppRoutes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SUPPORT = "support"
    const val HOME = "home"
}

@Composable
fun AppRoot(container: AppContainer) {
    val authRepository = container.authRepository
    val isAuthenticated by authRepository.isAuthenticated.collectAsState()
    var isCheckingSession by remember { mutableStateOf(true) }

    // Valida a sessão salva no Android Keystore assim que o app abre
    LaunchedEffect(Unit) {
        authRepository.validateSession()
        isCheckingSession = false
    }

    if (isCheckingSession) {
        SessionSplash()
        return
    }

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(authRepository)
    )

    val startDestination = remember {
        when {
            isAuthenticated -> AppRoutes.HOME
            !authRepository.isOnboardingCompleted() -> AppRoutes.ONBOARDING
            else -> AppRoutes.LOGIN
        }
    }

    // Reage a expiração de token / logout global
    LaunchedEffect(isAuthenticated) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (!isAuthenticated && currentRoute == AppRoutes.HOME) {
            navController.navigate(AppRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppRoutes.ONBOARDING) {
            OnboardingScreen(
                onComplete = {
                    authRepository.completeOnboarding()
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                termsRepository = container.termsRepository,
                onLoginSuccess = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.REGISTER)
                },
                onOpenSupport = {
                    navController.navigate(AppRoutes.SUPPORT)
                }
            )
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                termsRepository = container.termsRepository,
                onBackToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.SUPPORT) {
            SupportScreen(
                supportRepository = container.supportRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.HOME) {
            val financeViewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.Factory(container)
            )
            MainShellScreen(
                viewModel = financeViewModel,
                onLogout = { authRepository.logout() }
            )
        }
    }
}

@Composable
private fun SessionSplash() {
    FinSaviorBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FinSaviorLogo(size = 84.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "FinSavior",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(color = PrimaryIndigo)
        }
    }
}

@Composable
private fun AuthenticatedPlaceholderScreen(
    onLogout: () -> Unit
) {
    FinSaviorBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                padding = 28.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessEmerald
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sessão autenticada!",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fase 2 concluída com sucesso. Na Fase 3 construiremos o Resumo, Débitos, Cartões, Ativos, Metas, Categorias e Fixas/Parcelamentos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedButton(onClick = onLogout) {
                        Text(text = "Sair da conta", color = TextPrimary)
                    }
                }
            }
        }
    }
}
