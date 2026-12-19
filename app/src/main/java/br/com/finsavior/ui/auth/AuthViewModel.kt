package br.com.finsavior.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.finsavior.core.network.ApiErrorParser
import br.com.finsavior.data.model.SignUpRequest
import br.com.finsavior.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val loading: Boolean = false,
    val googleLoading: Boolean = false,
    val error: String? = null,
    val pendingGoogleIdToken: String? = null,
    val pendingGoogleEmail: String? = null,
    val showGoogleRegisterDialog: Boolean = false
)

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val email: String = "",
    val emailConfirmation: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val acceptedTerms: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val success: Boolean = false,
    val passwordCriteria: PasswordCriteria = PasswordCriteria()
) {
    val isFormValid: Boolean
        get() = email.isNotBlank() &&
            emailConfirmation == email &&
            username.length >= 4 &&
            firstName.length >= 2 &&
            lastName.length >= 2 &&
            passwordCriteria.isValid &&
            passwordConfirmation == password &&
            acceptedTerms
}

data class RecoveryUiState(
    val step: Int = 1, // 1 = email, 2 = token + nova senha, 3 = sucesso
    val email: String = "",
    val token: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _recoveryState = MutableStateFlow(RecoveryUiState())
    val recoveryState: StateFlow<RecoveryUiState> = _recoveryState.asStateFlow()

    // ---------- Login ----------
    fun onLoginUsernameChange(value: String) {
        _loginState.update { it.copy(username = value, error = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, error = null) }
    }

    fun onRememberMeChange(value: Boolean) {
        _loginState.update { it.copy(rememberMe = value) }
    }

    fun submitLogin(onSuccess: () -> Unit) {
        val state = _loginState.value
        if (state.username.isBlank() || state.password.isBlank()) {
            _loginState.update { it.copy(error = "Preencha usuário e senha.") }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(loading = true, error = null) }
            val result = authRepository.login(
                username = state.username.trim(),
                password = state.password,
                rememberMe = state.rememberMe
            )
            result.onSuccess {
                _loginState.update { it.copy(loading = false, error = null) }
                onSuccess()
            }.onFailure { err ->
                val parsed = ApiErrorParser.parse(err, "Falha ao fazer login. Verifique suas credenciais.")
                _loginState.update { it.copy(loading = false, error = parsed.message) }
            }
        }
    }

    fun onGoogleTokenReceived(idToken: String, email: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginState.update { it.copy(googleLoading = true, error = null) }
            val result = authRepository.loginWithGoogle(idToken)
            result.onSuccess {
                if (!email.isNullOrBlank()) authRepository.saveUserEmail(email)
                _loginState.update { it.copy(googleLoading = false) }
                onSuccess()
            }.onFailure { err ->
                val parsed = ApiErrorParser.parse(err, "Não foi possível entrar com Google.")
                // Se o backend retornar 404 (usuário não cadastrado), abre modal de cadastro Google
                if (parsed.statusCode == 404 || parsed.errorCode == "USER_NOT_FOUND") {
                    _loginState.update {
                        it.copy(
                            googleLoading = false,
                            pendingGoogleIdToken = idToken,
                            pendingGoogleEmail = email,
                            showGoogleRegisterDialog = true
                        )
                    }
                } else {
                    _loginState.update {
                        it.copy(googleLoading = false, error = parsed.message)
                    }
                }
            }
        }
    }

    fun onGoogleSignInError(message: String) {
        _loginState.update { it.copy(googleLoading = false, error = message) }
    }

    fun confirmGoogleRegister(onSuccess: () -> Unit) {
        val idToken = _loginState.value.pendingGoogleIdToken ?: return
        val email = _loginState.value.pendingGoogleEmail
        viewModelScope.launch {
            _loginState.update { it.copy(googleLoading = true, error = null) }
            authRepository.registerWithGoogle(idToken, email)
                .onSuccess {
                    _loginState.update {
                        it.copy(
                            googleLoading = false,
                            showGoogleRegisterDialog = false,
                            pendingGoogleIdToken = null,
                            pendingGoogleEmail = null
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    val parsed = ApiErrorParser.parse(err, "Falha ao cadastrar conta com Google.")
                    _loginState.update {
                        it.copy(
                            googleLoading = false,
                            showGoogleRegisterDialog = false,
                            error = parsed.message
                        )
                    }
                }
        }
    }

    fun dismissGoogleRegisterDialog() {
        _loginState.update {
            it.copy(
                showGoogleRegisterDialog = false,
                pendingGoogleIdToken = null,
                pendingGoogleEmail = null
            )
        }
    }

    // ---------- Register ----------
    fun updateRegisterField(transform: (RegisterUiState) -> RegisterUiState) {
        _registerState.update { current ->
            val updated = transform(current).copy(error = null)
            updated.copy(passwordCriteria = PasswordValidator.evaluate(updated.password))
        }
    }

    fun submitRegister(onSuccess: () -> Unit) {
        val state = _registerState.value
        val errors = mutableMapOf<String, String>()
        if (state.firstName.trim().length < 2) errors["firstName"] = "Mínimo de 2 caracteres"
        if (state.lastName.trim().length < 2) errors["lastName"] = "Mínimo de 2 caracteres"
        if (state.username.trim().length < 4) errors["username"] = "Mínimo de 4 caracteres"
        if (state.email != state.emailConfirmation) errors["emailConfirmation"] = "Os e-mails não coincidem"
        if (!state.passwordCriteria.isValid) errors["password"] = "A senha não atende a todos os critérios"
        if (state.password != state.passwordConfirmation) {
            errors["passwordConfirmation"] = "As senhas não coincidem"
        }
        if (!state.acceptedTerms) {
            _registerState.update { it.copy(error = "Aceite os Termos de Uso e Política de Privacidade.") }
            return
        }
        if (errors.isNotEmpty()) {
            _registerState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(loading = true, error = null, fieldErrors = emptyMap()) }
            val req = SignUpRequest(
                username = state.username.trim(),
                email = state.email.trim(),
                emailConfirmation = state.emailConfirmation.trim(),
                firstName = state.firstName.trim(),
                lastName = state.lastName.trim(),
                password = state.password,
                passwordConfirmation = state.passwordConfirmation,
                agreement = true
            )
            authRepository.signUp(req)
                .onSuccess {
                    authRepository.saveUserEmail(state.email.trim())
                    _registerState.update { it.copy(loading = false, success = true) }
                    onSuccess()
                }
                .onFailure { err ->
                    val parsed = ApiErrorParser.parse(err, "Erro ao criar conta. Tente novamente.")
                    _registerState.update { it.copy(loading = false, error = parsed.message) }
                }
        }
    }

    // ---------- Password Recovery ----------
    fun updateRecovery(transform: (RecoveryUiState) -> RecoveryUiState) {
        _recoveryState.update { transform(it).copy(error = null) }
    }

    fun sendRecoveryEmail() {
        val email = _recoveryState.value.email.trim()
        if (email.isBlank() || !email.contains("@")) {
            _recoveryState.update { it.copy(error = "Informe um e-mail válido.") }
            return
        }
        viewModelScope.launch {
            _recoveryState.update { it.copy(loading = true, error = null) }
            authRepository.passwordRecovery(email)
                .onSuccess {
                    _recoveryState.update { it.copy(loading = false, step = 2) }
                }
                .onFailure { err ->
                    val parsed = ApiErrorParser.parse(err, "Não foi possível enviar o código.")
                    _recoveryState.update { it.copy(loading = false, error = parsed.message) }
                }
        }
    }

    fun submitResetPassword() {
        val state = _recoveryState.value
        if (state.token.isBlank()) {
            _recoveryState.update { it.copy(error = "Informe o código recebido por e-mail.") }
            return
        }
        if (state.newPassword.length < 8) {
            _recoveryState.update { it.copy(error = "A nova senha deve ter pelo menos 8 caracteres.") }
            return
        }
        if (state.newPassword != state.confirmPassword) {
            _recoveryState.update { it.copy(error = "As senhas não coincidem.") }
            return
        }

        viewModelScope.launch {
            _recoveryState.update { it.copy(loading = true, error = null) }
            authRepository.resetPassword(state.token.trim(), state.newPassword)
                .onSuccess {
                    _recoveryState.update { it.copy(loading = false, step = 3) }
                }
                .onFailure { err ->
                    val parsed = ApiErrorParser.parse(err, "Não foi possível redefinir a senha.")
                    _recoveryState.update { it.copy(loading = false, error = parsed.message) }
                }
        }
    }

    fun resetRecoveryState() {
        _recoveryState.value = RecoveryUiState()
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
