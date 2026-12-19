package br.com.finsavior.ui.finance

import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.SummaryData
import br.com.finsavior.data.model.SummaryStatus

object SummaryCalculator {
    fun calculate(
        bills: List<Bill>,
        cardTransactions: List<CardTransaction>,
        paymentCardBills: List<CardTransaction>,
        assets: List<Asset>
    ): SummaryData {
        val totalIncome = assets.sumOf { it.amount }
        val mainExpenses = bills.sumOf { it.amount }
        val cardExpenses = cardTransactions.sumOf { it.amount }
        val paidCards = paymentCardBills.sumOf { it.amount }

        val realizedExpense = bills.filter { it.isPaid }.sumOf { it.amount } + paidCards
        val totalExpense = mainExpenses + cardExpenses
        val totalBalance = totalIncome - realizedExpense
        val forecastBalance = totalIncome - totalExpense

        val status = when {
            forecastBalance < 0 -> SummaryStatus.RED
            totalIncome > 0 && forecastBalance < totalIncome * 0.15 -> SummaryStatus.YELLOW
            else -> SummaryStatus.GREEN
        }

        return SummaryData(
            totalBalance = totalBalance,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            forecastBalance = forecastBalance,
            status = status
        )
    }

    /**
     * Fórmula idêntica a finsavior-ui/utils/remainingMonth.ts:
     * débitos não pagos + saldo restante em aberto de cada cartão.
     */
    fun remainingMonth(
        bills: List<Bill>,
        cardExpenses: List<CardTransaction>,
        cardPayments: List<CardTransaction>
    ): Double {
        val unpaidBills = bills.sumOf { if (it.isPaid) 0.0 else it.amount }
        val balances = mutableMapOf<String, Double>()
        for (expense in cardExpenses) {
            val key = expense.cardId
            balances[key] = (balances[key] ?: 0.0) + expense.amount
        }
        for (payment in cardPayments) {
            if (payment.cardId.isNotBlank() && balances.containsKey(payment.cardId)) {
                balances[payment.cardId] = (balances[payment.cardId] ?: 0.0) - payment.amount
            }
        }
        return unpaidBills + balances.values.sumOf { it.coerceAtLeast(0.0) }
    }

    fun savingsRate(summary: SummaryData): Double {
        if (summary.totalIncome <= 0.0) return 0.0
        return ((summary.totalIncome - summary.totalExpense) / summary.totalIncome * 100.0)
            .coerceAtLeast(0.0)
    }

    fun categoryBreakdown(
        bills: List<Bill>,
        cardTransactions: List<CardTransaction>
    ): List<Pair<String, Double>> {
        val totals = mutableMapOf<String, Double>()
        bills.forEach { b ->
            val key = b.category.ifBlank { "others" }.lowercase()
            totals[key] = (totals[key] ?: 0.0) + b.amount
        }
        cardTransactions.forEach { tx ->
            val key = tx.category.ifBlank { "others" }.lowercase()
            totals[key] = (totals[key] ?: 0.0) + tx.amount
        }
        return totals.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }
}
