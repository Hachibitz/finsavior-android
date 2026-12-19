package br.com.finsavior.core.util

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

object FormatUtils {
    private val ptBr = Locale("pt", "BR")
    private val currencyFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(ptBr)

    private val ptMonths = listOf(
        "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
        "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    )

    private val ptMonthsFull = listOf(
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    )

    fun formatCurrency(value: Double): String = currencyFormat.format(value)

    fun currentYearMonth(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }

    fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
        val parts = yearMonth.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: return currentYearMonth()
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatMonthLabel(yearMonth: String, full: Boolean = false): String {
        val parts = yearMonth.split("-")
        val year = parts.getOrNull(0) ?: return yearMonth
        val idx = (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        val monthName = if (full) ptMonthsFull[idx] else ptMonths[idx]
        return "$monthName $year"
    }

    fun parseHexColor(hex: String?, fallback: Color = Color(0xFF6366F1)): Color {
        if (hex.isNullOrBlank()) return fallback
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }

    fun cardGradientColors(styleKey: String): List<Color> = when (styleKey) {
        "INDIGO_BLUE" -> listOf(Color(0xFF4F46E5), Color(0xFF1D4ED8))
        "ROSE_PINK" -> listOf(Color(0xFFE11D48), Color(0xFFBE185D))
        "EMERALD_TEAL" -> listOf(Color(0xFF059669), Color(0xFF0F766E))
        "AMBER_ORANGE" -> listOf(Color(0xFFF59E0B), Color(0xFFEA580C))
        "VIOLET_PURPLE" -> listOf(Color(0xFF7C3AED), Color(0xFF6D28D9))
        "CYAN_BLUE" -> listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
        else -> listOf(Color(0xFF1E293B), Color(0xFF0F172A))
    }

    fun categoryLabel(categoryId: String): String = when (categoryId.lowercase()) {
        "housing" -> "Moradia"
        "food" -> "Alimentação"
        "energy" -> "Energia"
        "water" -> "Água"
        "internet" -> "Internet"
        "transport" -> "Transporte"
        "health" -> "Saúde"
        "education" -> "Educação"
        "personal_care" -> "Cuidados Pessoais"
        "entertainment" -> "Lazer"
        "insurance" -> "Seguro"
        "pets" -> "Pets"
        "subscriptions" -> "Assinaturas"
        "shopping" -> "Compras"
        "services" -> "Serviços"
        "utilities" -> "Utilidades"
        "salary" -> "Salário"
        "freelance" -> "Freelance"
        "projects" -> "Projetos"
        "investments" -> "Investimentos"
        "savings" -> "Poupança"
        "others" -> "Outros"
        else -> categoryId.replaceFirstChar { it.uppercase() }
    }
}
