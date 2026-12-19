package br.com.finsavior.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class BillType {
    INCOME,
    EXPENSE,
    SAVINGS,
    PAYMENT
}

@Serializable
enum class BillTable {
    MAIN,
    CREDIT_CARD,
    PAYMENT_CARD,
    ASSETS
}

@Serializable
enum class FixedBillGenerationStrategy {
    YEARLY_UPFRONT,
    MONTHLY_FIRST_DAY
}

@Serializable
enum class EntryMethod {
    MANUAL,
    AUDIO,
    AI_DOCUMENT
}

@Serializable
data class BillDTO(
    val id: Long = 0L,
    val userId: Long = 0L,
    val billType: String = BillType.EXPENSE.name,
    val billDate: String = "",
    val billName: String = "",
    val billValue: Double = 0.0,
    val billDescription: String? = null,
    val billTable: BillTable = BillTable.MAIN,
    val billCategory: String = "others",
    val paid: Boolean = false,
    val isInstallment: Boolean = false,
    val installmentCount: Int = 0,
    val currentInstallment: Int = 1,
    val entryMethod: EntryMethod = EntryMethod.MANUAL,
    val isRecurrent: Boolean = false,
    val paymentType: String? = null,
    val cardId: String? = null,
    val purchaseDate: String? = null,
    val fixedBillId: Long? = null,
    val fixedBillGenerationStrategy: FixedBillGenerationStrategy? = null
)

data class InstallmentInfo(
    val current: Int,
    val total: Int
)

data class Bill(
    val id: String,
    val amount: Double,
    val description: String,
    val date: String,
    val isPaid: Boolean,
    val category: String,
    val paymentType: String? = null,
    val cardId: String? = null,
    val billTable: String? = null,
    val billType: String? = null,
    val purchaseDate: String? = null,
    val billingMonth: String? = null,
    val isRecurrent: Boolean = false,
    val fixedBillId: Long? = null,
    val fixedBillGenerationStrategy: FixedBillGenerationStrategy? = null,
    val installments: InstallmentInfo? = null
)

data class CardTransaction(
    val id: String,
    val amount: Double,
    val description: String,
    val date: String,
    val category: String,
    val cardId: String,
    val paymentType: String? = null,
    val purchaseDate: String? = null,
    val billType: String? = null,
    val isRecurrent: Boolean = false,
    val fixedBillId: Long? = null,
    val installments: InstallmentInfo? = null
)

enum class AssetType {
    SALARY,
    SAVINGS,
    INVESTMENT,
    OTHER
}

data class Asset(
    val id: String,
    val amount: Double,
    val description: String,
    val date: String,
    val purchaseDate: String? = null,
    val type: AssetType
)

@Serializable
data class FixedBill(
    val id: Long,
    val billName: String,
    val billValue: Double,
    val billDescription: String? = null,
    val billCategory: String? = null,
    val billType: BillType,
    val billTable: BillTable,
    val paymentType: String? = null,
    val cardId: String? = null,
    val dayOfMonth: Int? = null,
    val startBillDate: String,
    val generationStrategy: FixedBillGenerationStrategy,
    val active: Boolean,
    val instanceCount: Int = 0,
    val paidCount: Int = 0
)

@Serializable
data class UpdateFixedBillPayload(
    val billName: String,
    val billValue: Double,
    val billDescription: String? = null,
    val billCategory: String? = null,
    val billTable: BillTable? = null,
    val cardId: String? = null,
    val dayOfMonth: Int? = null,
    val generationStrategy: FixedBillGenerationStrategy? = null,
    val active: Boolean? = null,
    val applyToFutureOpenBills: Boolean? = null
)

@Serializable
data class MigrateStrategyRequest(
    val generationStrategy: FixedBillGenerationStrategy
)

@Serializable
data class ToggleActiveRequest(
    val active: Boolean
)

@Serializable
data class GenerateNextYearResponse(
    val year: Int,
    val generatedCount: Int
)

@Serializable
data class InstallmentBillItem(
    val id: Long,
    val billDate: String,
    val billName: String,
    val billValue: Double,
    val paid: Boolean,
    val currentInstallment: Int? = null,
    val installmentCount: Int? = null
)

@Serializable
data class InstallmentGroup(
    val id: Long,
    val billName: String,
    val billValue: Double,
    val totalValue: Double,
    val remainingValue: Double,
    val billCategory: String? = null,
    val billTable: BillTable,
    val cardId: String? = null,
    val totalInstallments: Int,
    val paidCount: Int,
    val remainingCount: Int,
    val startBillDate: String,
    val endBillDate: String,
    val bills: List<InstallmentBillItem> = emptyList()
)

@Serializable
data class UpdateInstallmentPayload(
    val billName: String,
    val billValue: Double,
    val billCategory: String? = null,
    val billTable: BillTable? = null,
    val cardId: String? = null,
    val applyToUnpaidOnly: Boolean? = null
)

data class SummaryData(
    val totalBalance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val forecastBalance: Double,
    val status: SummaryStatus
)

@Serializable
enum class SummaryStatus {
    @SerialName("green") GREEN,
    @SerialName("yellow") YELLOW,
    @SerialName("red") RED
}
