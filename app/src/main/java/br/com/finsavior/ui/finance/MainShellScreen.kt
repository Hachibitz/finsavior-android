package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.finsavior.core.ui.components.FinSaviorLogo
import br.com.finsavior.core.ui.components.ProfileAvatar
import br.com.finsavior.core.ui.theme.BackgroundVoid
import br.com.finsavior.core.ui.theme.DangerRose
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SuccessEmerald
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.ui.theme.WarningAmber
import br.com.finsavior.core.util.FormatUtils
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.BillType
import br.com.finsavior.ui.ai.AiAdvisorScreen
import kotlinx.coroutines.launch

private enum class MainTab(val id: String, val label: String, val icon: ImageVector) {
    SUMMARY("summary", "Resumo", Icons.Rounded.Dashboard),
    DEBITS("debits", "Débitos", Icons.Rounded.ReceiptLong),
    CARDS("cards", "Cartões", Icons.Rounded.CreditCard),
    ASSETS("assets", "Ativos", Icons.Rounded.AccountBalanceWallet),
    GOALS("goals", "Metas", Icons.Rounded.Flag),
    AI("ai", "IA", Icons.Rounded.AutoAwesome),
    CATEGORIES("categories", "Categorias", Icons.Rounded.Category),
    RECURRING("recurring", "Fixas & Parceladas", Icons.Rounded.Repeat)
}

@Composable
fun MainShellScreen(
    viewModel: FinanceViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(MainTab.SUMMARY) }
    var formPreset by remember { mutableStateOf<TransactionFormPreset?>(null) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val displayName = state.profile?.name?.takeIf { it.isNotBlank() }
        ?: state.profile?.firstName?.takeIf { it.isNotBlank() }
        ?: "Usuário"

    LaunchedEffect(state.message, state.error) {
        val msg = state.error ?: state.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF0B1121),
                modifier = Modifier.width(292.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header do Drawer com Logo oficial
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FinSaviorLogo(size = 44.dp)
                            Text(
                                text = "FinSavior",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = { scope.launch { drawerState.close() } }) {
                            Icon(Icons.Rounded.Close, "Fechar menu", tint = TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Card saldo de Coins
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(WarningAmber.copy(alpha = 0.12f))
                            .border(1.dp, WarningAmber.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(WarningAmber),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$", color = Color.White, fontWeight = FontWeight.Black)
                            }
                            Column {
                                Text(
                                    text = "SALDO DE COINS",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                    color = WarningAmber
                                )
                                Text(
                                    text = "${state.profile?.coins ?: 0}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = TextPrimary
                                )
                            }
                        }
                        TagChip(
                            text = state.profile?.plan?.planId ?: "FREE",
                            color = PrimaryIndigo
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    DrawerMenuItem(
                        icon = Icons.Rounded.Category,
                        label = "Categorias",
                        tint = PrimaryIndigo,
                        onClick = {
                            activeTab = MainTab.CATEGORIES
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Rounded.Repeat,
                        label = "Fixas & Parceladas",
                        tint = Color(0xFF60A5FA),
                        onClick = {
                            activeTab = MainTab.RECURRING
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Consultor Savi IA",
                        tint = PrimaryIndigo,
                        onClick = {
                            activeTab = MainTab.AI
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Rounded.Flag,
                        label = "Metas financeiras",
                        tint = SuccessEmerald,
                        onClick = {
                            activeTab = MainTab.GOALS
                            scope.launch { drawerState.close() }
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = GlassBorder)
                    Spacer(modifier = Modifier.height(6.dp))

                    DrawerMenuItem(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        label = "Sair da conta",
                        tint = DangerRose,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onLogout()
                        }
                    )
                }
            }
        }
    ) {
        FinSaviorBackdrop(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BackgroundVoid.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Avatar clicável + Bem-vindo, {user}
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { scope.launch { drawerState.open() } }
                            ) {
                                ProfileAvatar(
                                    name = displayName,
                                    base64Picture = state.profile?.profilePicture,
                                    size = 42.dp
                                )
                                Column {
                                    Text(
                                        text = "Bem-vindo,",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                // Badge de Coins
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(WarningAmber.copy(alpha = 0.14f))
                                        .border(1.dp, WarningAmber.copy(alpha = 0.3f), RoundedCornerShape(50))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("$", color = WarningAmber, fontWeight = FontWeight.Black, fontSize = 11.sp)
                                    Text(
                                        "${state.profile?.coins ?: 0}",
                                        color = WarningAmber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(
                                    onClick = { showSearchDialog = true },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Search, "Buscar", tint = TextPrimary, modifier = Modifier.size(20.dp))
                                }

                                // Sino de Notificações com indicador de não lidas
                                Box {
                                    IconButton(
                                        onClick = { showNotificationsDialog = true },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Rounded.Notifications, "Notificações", tint = TextPrimary, modifier = Modifier.size(20.dp))
                                    }
                                    if (state.unreadNotificationsCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 6.dp, end = 6.dp)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(DangerRose)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.refreshAll() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, "Atualizar", tint = TextSecondary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // Seletor de mês
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceSlate.copy(alpha = 0.72f))
                                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { viewModel.previousMonth() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.ChevronLeft, "Mês anterior", tint = TextPrimary)
                            }
                            Text(
                                text = FormatUtils.formatMonthLabel(state.selectedMonth, full = true),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            IconButton(
                                onClick = { viewModel.nextMonth() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.ChevronRight, "Próximo mês", tint = TextPrimary)
                            }
                        }

                        if (state.isLoading) {
                            LinearProgressIndicator(
                                color = PrimaryIndigo,
                                trackColor = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                },
                bottomBar = {
                    // Floating Dock fiel ao Layout.tsx (6 abas principais)
                    val dockTabs = listOf(
                        MainTab.SUMMARY,
                        MainTab.DEBITS,
                        MainTab.CARDS,
                        MainTab.ASSETS,
                        MainTab.GOALS,
                        MainTab.AI
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color(0xE60B1121))
                                .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dockTabs.forEach { tab ->
                                val selected = activeTab == tab
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            if (selected) PrimaryIndigo.copy(alpha = 0.22f) else Color.Transparent
                                        )
                                        .clickable { activeTab = tab }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) PrimaryIndigo else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) PrimaryIndigo else TextMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (activeTab != MainTab.AI) {
                        FloatingActionButton(
                            onClick = {
                                val defaultTable = when (activeTab) {
                                    MainTab.CARDS -> BillTable.CREDIT_CARD
                                    MainTab.ASSETS -> BillTable.ASSETS
                                    else -> BillTable.MAIN
                                }
                                formPreset = TransactionFormPreset(
                                    title = when (defaultTable) {
                                        BillTable.CREDIT_CARD -> "Nova despesa no cartão"
                                        BillTable.ASSETS -> "Nova entrada"
                                        else -> "Novo débito"
                                    },
                                    table = defaultTable,
                                    type = if (defaultTable == BillTable.ASSETS) BillType.INCOME else BillType.EXPENSE,
                                    cardId = state.selectedCardId
                                )
                            },
                            containerColor = PrimaryIndigo,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Adicionar transação")
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        MainTab.SUMMARY -> SummaryScreen(
                            state = state,
                            onRefreshInsight = viewModel::refreshQuickInsight,
                            onNavigateToDebits = { activeTab = MainTab.DEBITS },
                            onNavigateToAi = { activeTab = MainTab.AI },
                            onGenerateReport = {
                                viewModel.generateFullReport(prompt = null)
                            }
                        )

                        MainTab.DEBITS -> DebitsScreen(
                            state = state,
                            onAddBill = {
                                formPreset = TransactionFormPreset(
                                    title = "Novo débito",
                                    table = BillTable.MAIN,
                                    type = BillType.EXPENSE
                                )
                            },
                            onEditBill = { bill ->
                                formPreset = TransactionFormPreset(
                                    editingId = bill.id.toLongOrNull(),
                                    title = "Editar débito",
                                    table = BillTable.MAIN,
                                    type = BillType.EXPENSE,
                                    description = bill.description,
                                    amount = bill.amount,
                                    category = bill.category,
                                    isPaid = bill.isPaid,
                                    isRecurrent = bill.isRecurrent,
                                    installmentCount = bill.installments?.total ?: 1,
                                    currentInstallment = bill.installments?.current ?: 1,
                                    purchaseDate = bill.purchaseDate,
                                    fixedStrategy = bill.fixedBillGenerationStrategy,
                                    existingBillDate = bill.date
                                )
                            },
                            onTogglePaid = viewModel::toggleBillPaid,
                            onDeleteBill = { bill, deleteAll -> viewModel.deleteBill(bill.id, deleteAll) },
                            onOpenRecurring = { activeTab = MainTab.RECURRING }
                        )

                        MainTab.CARDS -> CardsScreen(
                            state = state,
                            onSelectCard = viewModel::selectCard,
                            onCreateCard = { name, style -> viewModel.createCard(name, style) },
                            onEditCard = { card -> viewModel.updateCard(card) },
                            onDeleteCard = viewModel::deleteCard,
                            onAddCardExpense = { card ->
                                formPreset = TransactionFormPreset(
                                    title = "Nova despesa no cartão",
                                    table = BillTable.CREDIT_CARD,
                                    type = BillType.EXPENSE,
                                    cardId = card?.id ?: state.selectedCardId
                                )
                            },
                            onPayInvoice = { card, remaining ->
                                formPreset = TransactionFormPreset(
                                    title = "Pagar fatura • ${card.name}",
                                    table = BillTable.PAYMENT_CARD,
                                    type = BillType.PAYMENT,
                                    description = "Pagamento fatura ${card.name}",
                                    amount = remaining,
                                    cardId = card.id,
                                    isPaid = true
                                )
                            },
                            onEditTransaction = { tx ->
                                val isPayment = tx.billType == "PAYMENT"
                                formPreset = TransactionFormPreset(
                                    editingId = tx.id.toLongOrNull(),
                                    title = if (isPayment) "Editar pagamento" else "Editar despesa",
                                    table = if (isPayment) BillTable.PAYMENT_CARD else BillTable.CREDIT_CARD,
                                    type = if (isPayment) BillType.PAYMENT else BillType.EXPENSE,
                                    description = tx.description,
                                    amount = tx.amount,
                                    category = tx.category,
                                    cardId = tx.cardId,
                                    isRecurrent = tx.isRecurrent,
                                    installmentCount = tx.installments?.total ?: 1,
                                    currentInstallment = tx.installments?.current ?: 1,
                                    purchaseDate = tx.purchaseDate,
                                    existingBillDate = tx.date
                                )
                            },
                            onDeleteTransaction = { tx, deleteAll -> viewModel.deleteBill(tx.id, deleteAll) },
                            onOpenRecurring = { activeTab = MainTab.RECURRING }
                        )

                        MainTab.ASSETS -> AssetsScreen(
                            state = state,
                            onAddAsset = {
                                formPreset = TransactionFormPreset(
                                    title = "Nova entrada",
                                    table = BillTable.ASSETS,
                                    type = BillType.INCOME,
                                    category = "salary"
                                )
                            },
                            onEditAsset = { asset ->
                                formPreset = TransactionFormPreset(
                                    editingId = asset.id.toLongOrNull(),
                                    title = "Editar entrada",
                                    table = BillTable.ASSETS,
                                    type = BillType.INCOME,
                                    description = asset.description,
                                    amount = asset.amount,
                                    category = asset.type.name.lowercase(),
                                    purchaseDate = asset.purchaseDate,
                                    existingBillDate = asset.date
                                )
                            },
                            onDeleteAsset = { viewModel.deleteBill(it) }
                        )

                        MainTab.GOALS -> GoalsScreen(
                            state = state,
                            onCreateGoal = { name, target, current, deadline ->
                                viewModel.createGoal(name, target, current, deadline)
                            },
                            onEditGoal = { goal -> viewModel.updateGoal(goal) },
                            onAddProgress = viewModel::addGoalProgress,
                            onDeleteGoal = viewModel::deleteGoal,
                            onRequestAdvice = { goalId -> viewModel.requestGoalAdvice(goalId) }
                        )

                        MainTab.AI -> AiAdvisorScreen(
                            state = state,
                            onLoadAnalyses = viewModel::loadAnalyses,
                            onGenerateReport = { prompt -> viewModel.generateFullReport(prompt) },
                            onDeleteAnalysis = viewModel::deleteAnalysis,
                            onLoadChat = viewModel::loadChatHistory,
                            onSendChat = { msg -> viewModel.sendChatMessage(msg) },
                            onClearChat = viewModel::clearChatHistory
                        )

                        MainTab.CATEGORIES -> CategoriesScreen(
                            state = state,
                            onCreateCategory = { name, color, icon ->
                                viewModel.createCategory(name, color, icon)
                            },
                            onEditCategory = { cat -> viewModel.updateCategory(cat) },
                            onDeleteCategory = viewModel::deleteCategory
                        )

                        MainTab.RECURRING -> RecurringAndInstallmentsScreen(
                            state = state,
                            onLoadData = viewModel::loadRecurringAndInstallments,
                            onToggleFixedActive = viewModel::toggleFixedBillActive,
                            onMigrateStrategy = viewModel::migrateFixedBillStrategy,
                            onUpdateFixed = { id, payload -> viewModel.updateFixedBill(id, payload) },
                            onDeleteFixed = viewModel::deleteFixedBill,
                            onUpdateInstallment = { id, payload -> viewModel.updateInstallment(id, payload) },
                            onDeleteInstallment = viewModel::deleteInstallment,
                            onGenerateNextYear = viewModel::generateNextYearFixedBills
                        )
                    }
                }
            }
        }
    }

    formPreset?.let { preset ->
        TransactionFormDialog(
            state = state,
            preset = preset,
            onDismiss = { formPreset = null },
            onCreate = { desc, amount, cat, table, type, isPaid, isRec, inst, cardId, date, strat ->
                viewModel.createTransaction(
                    description = desc,
                    amount = amount,
                    category = cat,
                    table = table,
                    type = type,
                    isPaid = isPaid,
                    isRecurrent = isRec,
                    installmentCount = inst,
                    cardId = cardId,
                    purchaseDate = date,
                    fixedStrategy = strat,
                    onDone = { formPreset = null }
                )
            },
            onUpdate = { dto ->
                viewModel.updateTransaction(dto, onDone = { formPreset = null })
            }
        )
    }

    if (showSearchDialog) {
        SearchDialog(
            state = state,
            onDismiss = { showSearchDialog = false }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = SurfaceSlate,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notificações", color = TextPrimary, fontWeight = FontWeight.Bold)
                    if (state.notifications.isNotEmpty()) {
                        TextButton(onClick = viewModel::clearAllNotifications) {
                            Text("Limpar", color = DangerRose)
                        }
                    }
                }
            },
            text = {
                if (state.notifications.isEmpty()) {
                    Text(
                        text = "Nenhuma notificação por enquanto.",
                        color = TextSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.notifications, key = { it.id }) { notif ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (!notif.read) PrimaryIndigo.copy(alpha = 0.14f)
                                        else Color.White.copy(alpha = 0.04f)
                                    )
                                    .clickable {
                                        viewModel.markNotificationRead(notif.id)
                                        notif.targetTab?.let { target ->
                                            MainTab.entries.firstOrNull { it.id == target }?.let {
                                                activeTab = it
                                            }
                                        }
                                        showNotificationsDialog = false
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(notif.title, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(notif.message, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Fechar", color = PrimaryIndigo)
                }
            }
        )
    }
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f))
                .padding(7.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = TextPrimary
        )
    }
}
