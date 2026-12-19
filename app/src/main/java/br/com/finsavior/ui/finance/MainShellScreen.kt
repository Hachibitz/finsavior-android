package br.com.finsavior.ui.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.finsavior.core.ui.theme.BackgroundVoid
import br.com.finsavior.core.ui.theme.FinSaviorBackdrop
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextMuted
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.core.util.FormatUtils

private enum class MainTab(val label: String, val icon: ImageVector) {
    SUMMARY("Resumo", Icons.Rounded.Dashboard),
    DEBITS("Débitos", Icons.Rounded.ReceiptLong),
    CARDS("Cartões", Icons.Rounded.CreditCard),
    ASSETS("Ativos", Icons.Rounded.AccountBalanceWallet),
    GOALS("Metas", Icons.Rounded.Flag),
    CATEGORIES("Categorias", Icons.Rounded.Category),
    RECURRING("Fixas", Icons.Rounded.Repeat)
}

@Composable
fun MainShellScreen(
    viewModel: FinanceViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(MainTab.SUMMARY) }
    var showFormDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message, state.error) {
        val msg = state.error ?: state.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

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
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = "FinSavior",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = TextPrimary
                            )
                            state.profile?.firstName?.takeIf { it.isNotBlank() }?.let { firstName ->
                                Text(
                                    text = "Olá, $firstName",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showSearchDialog = true }) {
                                Icon(Icons.Rounded.Search, "Buscar", tint = TextPrimary)
                            }
                            IconButton(onClick = { viewModel.refreshAll() }) {
                                Icon(Icons.Rounded.Refresh, "Atualizar", tint = TextPrimary)
                            }
                            IconButton(onClick = onLogout) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, "Sair", tint = TextSecondary)
                            }
                        }
                    }

                    // Seletor de mês
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceSlate.copy(alpha = 0.65f))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { viewModel.previousMonth() }) {
                            Icon(Icons.Rounded.ChevronLeft, "Mês anterior", tint = TextPrimary)
                        }
                        Text(
                            text = FormatUtils.formatMonthLabel(state.selectedMonth, full = true),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(Icons.Rounded.ChevronRight, "Próximo mês", tint = TextPrimary)
                        }
                    }

                    if (state.isLoading) {
                        Spacer(modifier = Modifier.height(6.dp))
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
                NavigationBar(containerColor = BackgroundVoid.copy(alpha = 0.96f)) {
                    listOf(MainTab.SUMMARY, MainTab.DEBITS, MainTab.CARDS, MainTab.ASSETS).forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryIndigo,
                                selectedTextColor = PrimaryIndigo,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = PrimaryIndigo.copy(alpha = 0.14f)
                            )
                        )
                    }

                    val moreSelected = activeTab in setOf(
                        MainTab.GOALS,
                        MainTab.CATEGORIES,
                        MainTab.RECURRING
                    )
                    NavigationBarItem(
                        selected = moreSelected,
                        onClick = { showMoreMenu = true },
                        icon = { Icon(Icons.Rounded.MoreHoriz, contentDescription = "Mais") },
                        label = { Text("Mais") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.14f)
                        )
                    )
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false },
                        modifier = Modifier.background(SurfaceSlate)
                    ) {
                        listOf(MainTab.GOALS, MainTab.CATEGORIES, MainTab.RECURRING).forEach { tab ->
                            DropdownMenuItem(
                                text = { Text(tab.label, color = TextPrimary) },
                                leadingIcon = {
                                    Icon(tab.icon, contentDescription = null, tint = PrimaryIndigo)
                                },
                                onClick = {
                                    activeTab = tab
                                    showMoreMenu = false
                                }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showFormDialog = true },
                    containerColor = PrimaryIndigo,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Adicionar transação")
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    MainTab.SUMMARY -> SummaryScreen(state = state)
                    MainTab.DEBITS -> DebitsScreen(
                        state = state,
                        onTogglePaid = viewModel::toggleBillPaid,
                        onDeleteBill = { viewModel.deleteBill(it.id) }
                    )
                    MainTab.CARDS -> CardsScreen(
                        state = state,
                        onSelectCard = viewModel::selectCard,
                        onCreateCard = { name, style -> viewModel.createCard(name, style) },
                        onDeleteCard = viewModel::deleteCard,
                        onDeleteTransaction = { viewModel.deleteBill(it) }
                    )
                    MainTab.ASSETS -> AssetsScreen(
                        state = state,
                        onDeleteAsset = { viewModel.deleteBill(it) }
                    )
                    MainTab.GOALS -> GoalsScreen(
                        state = state,
                        onCreateGoal = { name, target, current, deadline ->
                            viewModel.createGoal(name, target, current, deadline)
                        },
                        onAddProgress = viewModel::addGoalProgress,
                        onDeleteGoal = viewModel::deleteGoal
                    )
                    MainTab.CATEGORIES -> CategoriesScreen(
                        state = state,
                        onCreateCategory = { name, color -> viewModel.createCategory(name, color) },
                        onDeleteCategory = viewModel::deleteCategory
                    )
                    MainTab.RECURRING -> RecurringAndInstallmentsScreen(
                        state = state,
                        onLoadData = viewModel::loadRecurringAndInstallments,
                        onToggleFixedActive = viewModel::toggleFixedBillActive,
                        onDeleteFixed = { viewModel.deleteFixedBill(it, deleteFutureOnly = false) },
                        onDeleteInstallment = { viewModel.deleteInstallment(it, deleteUnpaidOnly = false) }
                    )
                }
            }
        }
    }

    if (showFormDialog) {
        TransactionFormDialog(
            state = state,
            onDismiss = { showFormDialog = false },
            onSubmit = { desc, amount, cat, table, type, isPaid, isRec, inst, cardId, date, strat ->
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
                    onDone = { showFormDialog = false }
                )
            }
        )
    }

    if (showSearchDialog) {
        SearchDialog(
            state = state,
            onDismiss = { showSearchDialog = false }
        )
    }
}
