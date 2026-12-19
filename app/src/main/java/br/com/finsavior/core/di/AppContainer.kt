package br.com.finsavior.core.di

import android.content.Context
import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.core.network.NetworkModule
import br.com.finsavior.core.storage.TokenStorage
import br.com.finsavior.data.repository.AiRepository
import br.com.finsavior.data.repository.AuthRepository
import br.com.finsavior.data.repository.BillRepository
import br.com.finsavior.data.repository.CardRepository
import br.com.finsavior.data.repository.CategoryRepository
import br.com.finsavior.data.repository.GoalRepository
import br.com.finsavior.data.repository.SupportRepository
import br.com.finsavior.data.repository.TermsRepository
import br.com.finsavior.data.repository.UserRepository

/**
 * Container manual de injeção de dependência (App Container pattern).
 * Simples, sem mágica de anotação — fácil de entender e testar.
 * Se o projeto crescer muito, pode ser migrado para Hilt ou Koin sem alterar os repositórios.
 */
class AppContainer(context: Context) {

    val tokenStorage: TokenStorage = TokenStorage(context.applicationContext)

    // Referência lazy para permitir que o TokenAuthenticator notifique o AuthRepository
    lateinit var authRepository: AuthRepository
        private set

    val api: FinSaviorApi = NetworkModule.createApi(
        tokenStorage = tokenStorage,
        onSessionExpired = {
            if (::authRepository.isInitialized) {
                authRepository.onSessionExpired()
            }
        }
    )

    init {
        authRepository = AuthRepository(api, tokenStorage)
    }

    val billRepository: BillRepository by lazy { BillRepository(api) }
    val cardRepository: CardRepository by lazy { CardRepository(api) }
    val categoryRepository: CategoryRepository by lazy { CategoryRepository(api) }
    val goalRepository: GoalRepository by lazy { GoalRepository(api) }
    val aiRepository: AiRepository by lazy { AiRepository(api) }
    val userRepository: UserRepository by lazy { UserRepository(api) }
    val termsRepository: TermsRepository by lazy { TermsRepository(api) }
    val supportRepository: SupportRepository by lazy { SupportRepository(api) }
}
