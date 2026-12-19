package br.com.finsavior.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.finsavior.core.di.AppContainer
import br.com.finsavior.core.network.ApiErrorParser
import br.com.finsavior.core.ui.components.MonthlyPoint
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.AiAdviceDTO
import br.com.finsavior.data.model.AiAnalysis
import br.com.finsavior.data.model.AppNotification
import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.AssetType
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.BillDTO
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.BillType
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.Category
import br.com.finsavior.data.model.ChatMessage
import br.com.finsavior.data.model.CreditCard
import br.com.finsavior.data.model.EntryMethod
import br.com.finsavior.data.model.FixedBill
import br.com.finsavior.data.model.FixedBillGenerationStrategy
import br.com.finsavior.data.model.Goal
import br.com.finsavior.data.model.InstallmentGroup
import br.com.finsavior.data.model.SummaryData
import br.com.finsavior.data.model.SummaryStatus
import br.com.finsavior.data.model.UpdateFixedBillPayload
import br.com.finsavior.data.model.UpdateInstallmentPayload
import br.com.finsavior.data.model.UserProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class FinanceUiState(
    val selectedMonth: String = FormatUtils.currentYearMonth(),
    val isLoading: Boolean = false,
    val isLoadingHistory: Boolean = false,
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
    val goalAdvices: Map<String, String> = emptyMap(),
    val loadingGoalAdviceId: String? = null,
    val fixedBills: List<FixedBill> = emptyList(),
    val installments: List<InstallmentGroup> = emptyList(),
    val historicalData: List<MonthlyPoint> = emptyList(),
    val summary: SummaryData = SummaryData(0.0, 0.0, 0.0, 0.0, SummaryStatus.GREEN),
    val remainingMonthValue: Double = 0.0,
    val aiTip: String? = null,
    val loadingTip: Boolean = false,
    val analyses: List<AiAnalysis> = emptyList(),
    val loadingAnalyses: Boolean = false,
    val generatingReport: Boolean = false,
    val chatMessages: List<ChatMessage> = emptyList(),
    val sendingChat: Boolean = false,
    val notifications: List<AppNotification> = emptyList()
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.read }
}

val defaultCategories = listOf(
    Category("housing", "Moradia", "home", "#3b82f6"),
    Category("food", "Alimentação", "utensils", "#f59e0b"),
    Category("energy", "Energia", "zap", "#eab308"),
    Category("water", "Água", "coffee", "#06b6d4"),
    Category("internet", "Internet", "smartphone", "#6366f1"),
    Category("transport", "Transporte", "car", "#ef4444"),
    Category("health", "Saúde", "heart-pulse", "#10b981"),
    Category("education", "Educação", "graduation-cap", "#8b5cf6"),
    Category("personal_care", "Cuidados Pessoais", "heart-pulse", "#ec4899"),
    Category("entertainment", "Lazer", "gamepad-2", "#f97316"),
    Category("insurance", "Seguro", "shield-check", "#64748b"),
    Category("subscriptions", "Assinaturas", "smartphone", "#4f46e5"),
    Category("shopping", "Compras", "shopping-bag", "#db2777"),
    Category("services", "Serviços", "smartphone", "#6366f1"),
    Category("utilities", "Utilidades", "zap", "#eab308"),
    Category("salary", "Salário", "briefcase", "#16a34a"),
    Category("freelance", "Freelance", "briefcase", "#0d9488"),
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
        viewModelScope.launch {
            loadMonthData(yearMonth)
            loadHistory(yearMonth)
            loadQuickInsight(yearMonth)
        }
    }

    fun previousMonth() = selectMonth(FormatUtils.shiftYearMonth(_uiState.value.selectedMonth, -1))
    fun nextMonth() = selectMonth(FormatUtils.shiftYearMonth(_uiState.value.selectedMonth, 1))

    fun selectCard(cardId: String?) {
        _uiState.update { it.copy(selectedCardId = cardId) }
    }

    // ---------- Notifications ----------
    fun addNotification(
        title: String,
        message: String,
        type: String = "info",
        targetTab: String? = null
    ) {
        val notification = AppNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            type = type,
            targetTab = targetTab
        )
        _uiState.update { it.copy(notifications = listOf(notification) + it.notifications) }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(read = true) else it
                }
            )
        }
    }

    fun clearAllNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    // ---------- Full Sync ----------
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
                    val fixedJob = async { runCatching { container.billRepository.getFixedBills() }.getOrDefault(emptyList()) }
                    val instJob = async { runCatching { container.billRepository.getInstallments() }.getOrDefault(emptyList()) }
                    val billsJob = async { runCatching { container.billRepository.getBills(month) }.getOrDefault(emptyList()) }
                    val cardBillsJob = async { runCatching { container.billRepository.getCardBills(month) }.getOrDefault(emptyList()) }
                    val payBillsJob = async { runCatching { container.billRepository.getPaymentCardBills(month) }.getOrDefault(emptyList()) }
                    val assetsJob = async { runCatching { container.billRepository.getAssetsBills(month) }.getOrDefault(emptyList()) }

                    val profile = profileJob.await()
                    val cards = cardsJob.await()
                    val cats = catsJob.await().ifEmpty { defaultCategories }
                    val goals = goalsJob.await()
                    val fixed = fixedJob.await()
                    val inst = instJob.await()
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
                            fixedBills = fixed,
                            installments = inst,
                            bills = bills,
                            cardTransactions = cardBills,
                            paymentCardBills = payBills,
                            assets = assets,
                            summary = SummaryCalculator.calculate(bills, cardBills, payBills, assets),
                            remainingMonthValue = SummaryCalculator.remainingMonth(bills, cardBills, payBills)
                        )
                    }
                }
                loadHistory(month)
                loadQuickInsight(month)
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Falha ao carregar dados financeiros.")
                _uiState.update { it.copy(isLoading = false, error = parsed.message) }
            }
        }
    }

    private suspend fun loadMonthData(month: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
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
                    summary = SummaryCalculator.calculate(bills, cardBills, payBills, assets),
                    remainingMonthValue = SummaryCalculator.remainingMonth(bills, cardBills, payBills)
                )
            }
        }
    }

    private suspend fun syncAllTransactions() {
        val month = _uiState.value.selectedMonth
        coroutineScope {
            val monthJob = async { loadMonthData(month) }
            val fixedJob = async { runCatching { container.billRepository.getFixedBills() }.getOrDefault(emptyList()) }
            val instJob = async { runCatching { container.billRepository.getInstallments() }.getOrDefault(emptyList()) }
            monthJob.await()
            val fixed = fixedJob.await()
            val inst = instJob.await()
            _uiState.update { it.copy(fixedBills = fixed, installments = inst) }
        }
        loadHistory(month)
    }

    private fun loadHistory(referenceMonth: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true) }
            val months = (-5..0).map { delta ->
                FormatUtils.shiftYearMonth(referenceMonth, delta)
            }
            val points = coroutineScope {
                months.map { ym ->
                    async {
                        val b = runCatching { container.billRepository.getBills(ym) }.getOrDefault(emptyList())
                        val c = runCatching { container.billRepository.getCardBills(ym) }.getOrDefault(emptyList())
                        val a = runCatching { container.billRepository.getAssetsBills(ym) }.getOrDefault(emptyList())
                        val income = a.filter { it.type != AssetType.SAVINGS }.sumOf { it.amount }
                        val savings = a.filter { it.type == AssetType.SAVINGS }.sumOf { it.amount }
                        val cardTotal = c.sumOf { it.amount }
                        val expense = b.sumOf { it.amount } + cardTotal
                        MonthlyPoint(
                            label = FormatUtils.formatMonthLabel(ym, full = false).substringBefore(" "),
                            income = income,
                            expense = expense,
                            savings = savings,
                            card = cardTotal
                        )
                    }
                }.map { it.await() }
            }
            _uiState.update { it.copy(isLoadingHistory = false, historicalData = points) }
        }
    }

    // ---------- AI Quick Insight, Analyses & Chat ----------
    fun refreshQuickInsight() = loadQuickInsight(_uiState.value.selectedMonth)

    private fun loadQuickInsight(yearMonth: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingTip = true) }
            val tip = container.aiRepository.getQuickInsight(yearMonth)
            _uiState.update { it.copy(loadingTip = false, aiTip = tip) }
        }
    }

    fun loadAnalyses() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingAnalyses = true) }
            val list = container.aiRepository.getAnalyses()
            _uiState.update { it.copy(loadingAnalyses = false, analyses = list) }
        }
    }

    fun generateFullReport(
        prompt: String?,
        analysisTypeId: Int = 1,
        temperature: Double = 0.7,
        isUsingCoins: Boolean = false,
        onDone: (AiAnalysis?) -> Unit = {}
    ) {
        val month = _uiState.value.selectedMonth
        val startDate = "$month-01"
        val finishDate = "$month-28"
        viewModelScope.launch {
            _uiState.update { it.copy(generatingReport = true, error = null) }
            try {
                val res = container.aiRepository.generateFullReport(
                    AiAdviceDTO(
                        userId = _uiState.value.profile?.id,
                        prompt = prompt?.takeIf { it.isNotBlank() },
                        planId = _uiState.value.profile?.plan?.planId,
                        analysisTypeId = analysisTypeId,
                        temperature = temperature,
                        startDate = startDate,
                        finishDate = finishDate,
                        isUsingCoins = isUsingCoins
                    )
                )
                val created = runCatching { container.aiRepository.getAdviceById(res.id) }.getOrNull()
                val updatedList = container.aiRepository.getAnalyses()
                _uiState.update { it.copy(generatingReport = false, analyses = updatedList, message = "Relatório de IA pronto!") }
                addNotification(
                    title = "Análise da Savi pronta!",
                    message = "Seu novo relatório financeiro já está disponível na aba IA.",
                    type = "ai",
                    targetTab = "ai"
                )
                onDone(created)
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Erro ao gerar relatório de IA.")
                _uiState.update { it.copy(generatingReport = false, error = parsed.message) }
                onDone(null)
            }
        }
    }

    fun deleteAnalysis(id: String) {
        runMutation("Análise removida.") {
            container.aiRepository.deleteAnalysis(id)
            _uiState.update { it.copy(analyses = it.analyses.filterNot { a -> a.id == id }) }
        }
    }

    fun loadChatHistory() {
        viewModelScope.launch {
            val msgs = container.aiRepository.getChatHistory()
            _uiState.update { it.copy(chatMessages = msgs) }
        }
    }

    fun sendChatMessage(question: String, isUsingCoins: Boolean = false) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        val currentHistory = _uiState.value.chatMessages.takeLast(8).map { "${it.role}: ${it.content}" }
        _uiState.update {
            it.copy(
                sendingChat = true,
                chatMessages = it.chatMessages + ChatMessage("user", clean)
            )
        }
        viewModelScope.launch {
            try {
                val answer = container.aiRepository.chatWithSavi(
                    question = clean,
                    history = currentHistory,
                    yearMonth = _uiState.value.selectedMonth,
                    isUsingCoins = isUsingCoins
                )
                _uiState.update {
                    it.copy(
                        sendingChat = false,
                        chatMessages = it.chatMessages + ChatMessage("assistant", answer)
                    )
                }
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Erro ao conversar com a Savi.")
                _uiState.update {
                    it.copy(
                        sendingChat = false,
                        chatMessages = it.chatMessages + ChatMessage("assistant", "⚠️ ${parsed.message}")
                    )
                }
            }
        }
    }

    fun clearChatHistory() {
        runMutation("Conversa limpa.") {
            container.aiRepository.clearChatHistory()
            _uiState.update { it.copy(chatMessages = emptyList()) }
        }
    }

    // ---------- Transactions / Bills / Payments / Assets ----------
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
            cardId = if (table == BillTable.CREDIT_CARD || table == BillTable.PAYMENT_CARD) cardId else null,
            purchaseDate = purchaseDate?.takeIf { it.isNotBlank() },
            fixedBillGenerationStrategy = if (isRecurrent) fixedStrategy else null
        )

        runMutation("Registro salvo com sucesso!", onDone) {
            container.billRepository.createBill(dto)
            syncAllTransactions()
        }
    }

    fun updateTransaction(dto: BillDTO, onDone: () -> Unit = {}) {
        runMutation("Registro atualizado!", onDone) {
            container.billRepository.updateBill(dto)
            syncAllTransactions()
        }
    }

    fun toggleBillPaid(bill: Bill) {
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
            syncAllTransactions()
        }
    }

    fun deleteBill(id: String, deleteAll: Boolean = false) {
        runMutation("Registro removido.") {
            container.billRepository.deleteBill(id, deleteAll)
            syncAllTransactions()
        }
    }

    // ---------- Cards ----------
    fun createCard(name: String, styleKey: String, onDone: () -> Unit = {}) {
        runMutation("Cartão criado!", onDone) {
            val created = container.cardRepository.createCard(name, styleKey)
            val cards = container.cardRepository.getCards()
            _uiState.update { it.copy(cards = cards, selectedCardId = created.id) }
        }
    }

    fun updateCard(card: CreditCard, onDone: () -> Unit = {}) {
        runMutation("Cartão atualizado!", onDone) {
            container.cardRepository.updateCard(card)
            val cards = container.cardRepository.getCards()
            _uiState.update { it.copy(cards = cards) }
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
            syncAllTransactions()
        }
    }

    // ---------- Categories ----------
    fun createCategory(name: String, color: String, icon: String, onDone: () -> Unit = {}) {
        runMutation("Categoria criada!", onDone) {
            container.categoryRepository.createCategory(name, icon, color)
            val cats = container.categoryRepository.getCategories().ifEmpty { defaultCategories }
            _uiState.update { it.copy(categories = cats) }
        }
    }

    fun updateCategory(category: Category, onDone: () -> Unit = {}) {
        runMutation("Categoria atualizada!", onDone) {
            container.categoryRepository.updateCategory(category)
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

    fun updateGoal(goal: Goal, onDone: () -> Unit = {}) {
        runMutation("Meta atualizada!", onDone) {
            container.goalRepository.updateGoal(goal)
            val goals = container.goalRepository.getGoals()
            _uiState.update { it.copy(goals = goals) }
        }
    }

    fun addGoalProgress(goal: Goal, delta: Double) {
        updateGoal(goal.copy(currentAmount = (goal.currentAmount + delta).coerceAtLeast(0.0)))
    }

    fun deleteGoal(id: String) {
        runMutation("Meta removida.") {
            container.goalRepository.deleteGoal(id)
            val goals = container.goalRepository.getGoals()
            _uiState.update { it.copy(goals = goals) }
        }
    }

    fun requestGoalAdvice(goalId: String, useCoins: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingGoalAdviceId = goalId) }
            try {
                val advice = container.goalRepository.getGoalAdvice(goalId, useCoins)
                _uiState.update { state ->
                    state.copy(
                        loadingGoalAdviceId = null,
                        goalAdvices = state.goalAdvices + (goalId to advice)
                    )
                }
            } catch (err: Exception) {
                val parsed = ApiErrorParser.parse(err, "Erro ao obter conselho da IA para esta meta.")
                _uiState.update { it.copy(loadingGoalAdviceId = null, error = parsed.message) }
            }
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
            syncAllTransactions()
        }
    }

    fun migrateFixedBillStrategy(id: Long, strategy: FixedBillGenerationStrategy) {
        val msg = if (strategy == FixedBillGenerationStrategy.YEARLY_UPFRONT) {
            "Migrada para geração anual!"
        } else {
            "Alterada para geração mensal!"
        }
        runMutation(msg) {
            container.billRepository.migrateFixedBillStrategy(id, strategy)
            syncAllTransactions()
        }
    }

    fun updateFixedBill(id: Long, payload: UpdateFixedBillPayload, onDone: () -> Unit = {}) {
        runMutation("Conta fixa atualizada!", onDone) {
            container.billRepository.updateFixedBill(id, payload)
            syncAllTransactions()
        }
    }

    fun deleteFixedBill(id: Long, deleteFutureOnly: Boolean) {
        runMutation("Despesa fixa removida.") {
            container.billRepository.deleteFixedBill(id, deleteFutureOnly)
            syncAllTransactions()
        }
    }

    fun updateInstallment(id: Long, payload: UpdateInstallmentPayload, onDone: () -> Unit = {}) {
        runMutation("Parcelamento atualizado!", onDone) {
            container.billRepository.updateInstallment(id, payload)
            syncAllTransactions()
        }
    }

    fun deleteInstallment(id: Long, deleteUnpaidOnly: Boolean) {
        runMutation("Parcelamento removido.") {
            container.billRepository.deleteInstallment(id, deleteUnpaidOnly)
            syncAllTransactions()
        }
    }

    fun generateNextYearFixedBills(year: Int) {
        runMutation("Contas fixas de $year geradas!") {
            val res = container.billRepository.generateNextYearFixedBills(year)
            addNotification(
                title = "Planejamento $year concluído",
                message = "${res.generatedCount} contas fixas foram geradas para $year.",
                type = "success"
            )
            syncAllTransactions()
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
