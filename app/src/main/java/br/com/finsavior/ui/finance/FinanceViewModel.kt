package br.com.finsavior.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.finsavior.core.di.AppContainer
import br.com.finsavior.core.network.ApiErrorParser
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.BillDTO
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.BillType
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.Category
import br.com.finsavior.data.model.CreditCard
import br.com.finsavior.data.model.EntryMethod
import br.com.finsavior.data.model.FixedBill
import br.com.finsavior.data.model.FixedBillGenerationStrategy
import br.com.finsavior.data.model.Goal
import br.com.finsavior.data.model.InstallmentGroup
import br.com.finsavior.data.model.SummaryData
import br.com.finsavior.data.model.SummaryStatus
import br.com.finsavior.data.model.UserProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FinanceUiState(
    val selectedMonth: String = FormatUtils.currentYearMonth(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val profile: UserProfile? = null,
    val bills: List<Bill> = emptyList(),
    val cardTransactions: List<CardTransaction> = emptyList(),
    val paymentCardBills: List<CardTransaction> = emptyList(),
    val assets: List<Asset> = emptyList(),
    val cards: List<CreditCard> = emptyList(),
    val selectedCardId: String? = null,
    val categories: List<Category> = defaultCategories,
    val goals: List<Goal> = emptyList(),
    val fixedBills: List<FixedBill> = emptyList(),
    val installments: List<InstallmentGroup> = emptyList(),
    val summary: SummaryData = SummaryData(0.0, 0.0, 0.0, 0.0, SummaryStatus.GREEN)
)

val defaultCategories = listOf(
    Category("housing", "Moradia", "home", "#3b82f6"),
    Category("food", "Alimentação", "utensils", "#f59e0b"),
    Category("energy", "Energia", "zap", "#eab308"),
    Category("water", "Água", "coffee", "#06b6d4"),
    Category("internet", "Internet", "smartphone", "#6366f1"),
    Category("transport", "Transporte", "car", "#ef4444"),
    Category("health", "Saúde", "heart-pulse", "#10b981"),
    Category("education", "Educação", "graduation-cap", "#8b5cf6"),
    Category("entertainment", "Lazer", "gamepad-2", "#f97316"),
    Category("subscriptions", "Assinaturas", "smartphone", "#4f46e5"),
    Category("shopping", "Compras", "shopping-bag", "#db2777"),
    Category("salary", "Salário", "briefcase", "#16a34a"),
    Category("investments", "Investimentos", "zap", "#ca8a04"),
    Category("savings", "Poupança", "home", "#2563eb"),
    Category("others", "Outros", "coffee", "#475569")
)

class FinanceViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, message = null) }
    }

    fun selectMonth(yearMonth: String) {
        _uiState.update { it.copy(selectedMonth = yearMonth) }
        loadMonthData(yearMonth)
    }

    fun previousMonth() = selectMonth(FormatUtils.shiftYearMonth(_uiState.value.selectedMonth, -1))
    fun nextMonth() = selectMonth(FormatUtils.shiftYearMonth(_uiState.value.selectedMonth, 1))

    fun selectCard(cardId: String?) {
        _uiState.update { it.copy(selectedCardId = cardId) }
    }

    fun refreshAll() {
        val month = _uiState.value.selectedMonth
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                coroutineScope {
                    val profileJob = async { runCatching { container.userRepository.getProfileData() }.getOrNull() }
                    val cardsJob = async { runCatching { container.cardRepository.getCards() }.getOrDefault(emptyList()) }
                    val catsJob = async { runCatching { container.categoryRepository.getCategories() }.getOrDefault(emptyList()) }
                    val goalsJob = async { runCatching { container.goalRepository.getGoals() }.getOrDefault(emptyList()) }
                    val billsJob = async { runCatching { container.billRepository.getBills(month) }.getOrDefault(emptyList()) }
                    val cardBillsJob = async { runCatching { container.billRepository.getCardBills(month) }.getOrDefault(emptyList()) }
                    val payBillsJob = async { runCatching { container.billRepository.getPaymentCardBills(month) }.getOrDefault(emptyList()) }
                    val assetsJob = async { runCatching { container.billRepository.getAssetsBills(month) }.getOrDefault(emptyList()) }

                    val profile = profileJob.await()
                    val cards = cardsJob.await()
                    val cats = catsJob.await().ifEmpty { defaultCategories }
                    val goals = goalsJob.await()
                    val bills = billsJob.await()
                    val cardBills = cardBillsJob.await()
                    val payBills = payBillsJob.await()
                    val assets = assetsJob.await()

                    _uiState.update { state ->
                        val activeCardId = state.selectedCardId
                            ?.takeIf { id -> cards.any { it.id == id } }
                            ?: cards.firstOrNull()?.id
                        state.copy(
                            isLoading = false,
                            profile = profile ?: state.profile,
                            cards = cards,
                            selectedCardId = activeCardId,
                            categories = cats,
                            goals = goals,
                            bills = bills,
                            cardTransactions = cardBills,
                            paymentCardBills = payBills,
                            assets = assets,
                            summary = SummaryCalculator.calculate(bills, cardBills, payBills, assets)
                        )
                    }
                }
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Falha ao carregar dados financeiros.")
                _uiState.update { it.copy(isLoading = false, error = parsed.message) }
            }
        }
    }

    private fun loadMonthData(month: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                coroutineScope {
                    val billsJob = async { runCatching { container.billRepository.getBills(month) }.getOrDefault(emptyList()) }
                    val cardBillsJob = async { runCatching { container.billRepository.getCardBills(month) }.getOrDefault(emptyList()) }
                    val payBillsJob = async { runCatching { container.billRepository.getPaymentCardBills(month) }.getOrDefault(emptyList()) }
                    val assetsJob = async { runCatching { container.billRepository.getAssetsBills(month) }.getOrDefault(emptyList()) }

                    val bills = billsJob.await()
                    val cardBills = cardBillsJob.await()
                    val payBills = payBillsJob.await()
                    val assets = assetsJob.await()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bills = bills,
                            cardTransactions = cardBills,
                            paymentCardBills = payBills,
                            assets = assets,
                            summary = SummaryCalculator.calculate(bills, cardBills, payBills, assets)
                        )
                    }
                }
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Falha ao carregar o mês selecionado.")
                _uiState.update { it.copy(isLoading = false, error = parsed.message) }
            }
        }
    }

    // ---------- Transactions / Bills ----------
    fun createTransaction(
        description: String,
        amount: Double,
        category: String,
        table: BillTable,
        type: BillType,
        isPaid: Boolean,
        isRecurrent: Boolean,
        installmentCount: Int,
        cardId: String?,
        purchaseDate: String?,
        fixedStrategy: FixedBillGenerationStrategy?,
        onDone: () -> Unit = {}
    ) {
        val month = _uiState.value.selectedMonth
        val formattedDate = container.billRepository.formatMonthForApi(month)
        val dto = BillDTO(
            billName = description.trim(),
            billValue = amount,
            billCategory = category.ifBlank { "others" },
            billDate = formattedDate,
            billTable = table,
            billType = type.name,
            paid = isPaid,
            entryMethod = EntryMethod.MANUAL,
            isRecurrent = isRecurrent,
            isInstallment = installmentCount > 1,
            installmentCount = if (installmentCount > 1) installmentCount else 0,
            currentInstallment = 1,
            cardId = if (table == BillTable.CREDIT_CARD) cardId else null,
            purchaseDate = purchaseDate?.takeIf { it.isNotBlank() },
            fixedBillGenerationStrategy = if (isRecurrent) fixedStrategy else null
        )

        runMutation("Transação adicionada!", onDone) {
            container.billRepository.createBill(dto)
            loadMonthData(month)
        }
    }

    fun toggleBillPaid(bill: Bill) {
        val month = _uiState.value.selectedMonth
        val dto = BillDTO(
            id = bill.id.toLongOrNull() ?: 0L,
            billName = bill.description,
            billValue = bill.amount,
            billDate = bill.date,
            billCategory = bill.category,
            billTable = BillTable.MAIN,
            billType = bill.billType ?: BillType.EXPENSE.name,
            paid = !bill.isPaid,
            isRecurrent = bill.isRecurrent,
            cardId = bill.cardId,
            purchaseDate = bill.purchaseDate,
            fixedBillId = bill.fixedBillId,
            fixedBillGenerationStrategy = bill.fixedBillGenerationStrategy
        )
        runMutation(if (!bill.isPaid) "Marcado como pago." else "Marcado como pendente.") {
            container.billRepository.updateBill(dto)
            loadMonthData(month)
        }
    }

    fun deleteBill(id: String, deleteAll: Boolean = false) {
        val month = _uiState.value.selectedMonth
        runMutation("Registro removido.") {
            container.billRepository.deleteBill(id, deleteAll)
            loadMonthData(month)
        }
    }

    // ---------- Cards ----------
    fun createCard(name: String, styleKey: String, onDone: () -> Unit = {}) {
        runMutation("Cartão criado!", onDone) {
            container.cardRepository.createCard(name, styleKey)
            val cards = container.cardRepository.getCards()
            _uiState.update { it.copy(cards = cards, selectedCardId = cards.lastOrNull()?.id) }
        }
    }

    fun deleteCard(id: String) {
        runMutation("Cartão removido.") {
            container.cardRepository.deleteCard(id)
            val cards = container.cardRepository.getCards()
            _uiState.update {
                it.copy(
                    cards = cards,
                    selectedCardId = if (it.selectedCardId == id) cards.firstOrNull()?.id else it.selectedCardId
                )
            }
        }
    }

    // ---------- Categories ----------
    fun createCategory(name: String, color: String, icon: String = "coffee", onDone: () -> Unit = {}) {
        runMutation("Categoria criada!", onDone) {
            container.categoryRepository.createCategory(name, icon, color)
            val cats = container.categoryRepository.getCategories().ifEmpty { defaultCategories }
            _uiState.update { it.copy(categories = cats) }
        }
    }

    fun deleteCategory(id: String) {
        runMutation("Categoria removida.") {
            container.categoryRepository.deleteCategory(id)
            val cats = container.categoryRepository.getCategories().ifEmpty { defaultCategories }
            _uiState.update { it.copy(categories = cats) }
        }
    }

    // ---------- Goals ----------
    fun createGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        deadline: String,
        onDone: () -> Unit = {}
    ) {
        runMutation("Meta criada!", onDone) {
            container.goalRepository.createGoal(name, targetAmount, currentAmount, deadline)
            val goals = container.goalRepository.getGoals()
            _uiState.update { it.copy(goals = goals) }
        }
    }

    fun addGoalProgress(goal: Goal, delta: Double) {
        runMutation("Progresso atualizado!") {
            container.goalRepository.updateGoal(
                goal.copy(currentAmount = (goal.currentAmount + delta).coerceAtLeast(0.0))
            )
            val goals = container.goalRepository.getGoals()
            _uiState.update { it.copy(goals = goals) }
        }
    }

    fun deleteGoal(id: String) {
        runMutation("Meta removida.") {
            container.goalRepository.deleteGoal(id)
            val goals = container.goalRepository.getGoals()
            _uiState.update { it.copy(goals = goals) }
        }
    }

    // ---------- Fixed Bills & Installments ----------
    fun loadRecurringAndInstallments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val fixed = runCatching { container.billRepository.getFixedBills() }.getOrDefault(emptyList())
            val inst = runCatching { container.billRepository.getInstallments() }.getOrDefault(emptyList())
            _uiState.update { it.copy(isLoading = false, fixedBills = fixed, installments = inst) }
        }
    }

    fun toggleFixedBillActive(bill: FixedBill) {
        runMutation(if (!bill.active) "Despesa fixa ativada." else "Despesa fixa pausada.") {
            container.billRepository.toggleFixedBillActive(bill.id, !bill.active)
            loadRecurringAndInstallments()
        }
    }

    fun deleteFixedBill(id: Long, deleteFutureOnly: Boolean) {
        runMutation("Despesa fixa removida.") {
            container.billRepository.deleteFixedBill(id, deleteFutureOnly)
            loadRecurringAndInstallments()
            loadMonthData(_uiState.value.selectedMonth)
        }
    }

    fun deleteInstallment(id: Long, deleteUnpaidOnly: Boolean) {
        runMutation("Parcelamento removido.") {
            container.billRepository.deleteInstallment(id, deleteUnpaidOnly)
            loadRecurringAndInstallments()
            loadMonthData(_uiState.value.selectedMonth)
        }
    }

    private fun runMutation(
        successMessage: String,
        onDone: () -> Unit = {},
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                block()
                _uiState.update { it.copy(isSaving = false, message = successMessage) }
                onDone()
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Não foi possível concluir a operação.")
                _uiState.update { it.copy(isSaving = false, error = parsed.message) }
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinanceViewModel(container) as T
        }
    }
}
