package br.com.finsavior.ui.finance

import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.AssetType
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.SummaryStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class SummaryCalculatorTest {

    @Test
    fun calculate_computesBalanceForecastAndStatus() {
        val assets = listOf(Asset("1", 5000.0, "Salário", "2026-12", type = AssetType.SALARY))
        val bills = listOf(
            Bill("1", 1000.0, "Aluguel", "2026-12", isPaid = true, category = "housing"),
            Bill("2", 500.0, "Energia", "2026-12", isPaid = false, category = "energy")
        )
        val cards = listOf(
            CardTransaction("3", 1200.0, "Mercado", "2026-12", category = "food", cardId = "c1")
        )
        val paidCards = emptyList<CardTransaction>()

        val summary = SummaryCalculator.calculate(bills, cards, paidCards, assets)

        assertEquals(5000.0, summary.totalIncome, 0.001)
        assertEquals(2700.0, summary.totalExpense, 0.001)
        assertEquals(4000.0, summary.totalBalance, 0.001)
        assertEquals(2300.0, summary.forecastBalance, 0.001)
        assertEquals(SummaryStatus.GREEN, summary.status)
    }

    @Test
    fun calculate_returnsRedWhenForecastNegative() {
        val assets = listOf(Asset("1", 1000.0, "Salário", "2026-12", type = AssetType.SALARY))
        val bills = listOf(Bill("1", 1500.0, "Aluguel", "2026-12", isPaid = false, category = "housing"))

        val summary = SummaryCalculator.calculate(bills, emptyList(), emptyList(), assets)
        assertEquals(SummaryStatus.RED, summary.status)
    }

    @Test
    fun categoryBreakdown_sortsDescendingAndMergesBillsAndCards() {
        val bills = listOf(
            Bill("1", 300.0, "Mercado", "2026-12", isPaid = true, category = "food"),
            Bill("2", 1200.0, "Aluguel", "2026-12", isPaid = true, category = "housing")
        )
        val cards = listOf(
            CardTransaction("3", 500.0, "Restaurante", "2026-12", category = "food", cardId = "c1")
        )

        val breakdown = SummaryCalculator.categoryBreakdown(bills, cards)
        assertEquals("housing", breakdown[0].first)
        assertEquals(1200.0, breakdown[0].second, 0.001)
        assertEquals("food", breakdown[1].first)
        assertEquals(800.0, breakdown[1].second, 0.001)
    }

    @Test
    fun remainingMonth_subtractsCardPaymentsAndIgnoresPaidBills() {
        val bills = listOf(
            Bill("1", 1000.0, "Aluguel", "2026-12", isPaid = true, category = "housing"),
            Bill("2", 400.0, "Internet", "2026-12", isPaid = false, category = "internet")
        )
        val expenses = listOf(
            CardTransaction("3", 1200.0, "Compra", "2026-12", category = "shopping", cardId = "c1")
        )
        val payments = listOf(
            CardTransaction("4", 500.0, "Pagamento", "2026-12", category = "others", cardId = "c1", billType = "PAYMENT")
        )

        val remaining = SummaryCalculator.remainingMonth(bills, expenses, payments)
        assertEquals(1100.0, remaining, 0.001)
    }
}
