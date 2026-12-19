package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.Goal

class GoalRepository(
    private val api: FinSaviorApi
) {
    suspend fun getGoals(): List<Goal> = api.getGoals()

    suspend fun createGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        deadline: String,
        category: String? = null
    ): Goal = api.createGoal(
        Goal(
            id = "",
            name = name.trim(),
            targetAmount = targetAmount,
            currentAmount = currentAmount,
            deadline = deadline,
            category = category
        )
    )

    suspend fun updateGoal(goal: Goal): Goal = api.updateGoal(goal.id, goal)

    suspend fun deleteGoal(id: String) {
        api.deleteGoal(id)
    }

    suspend fun getGoalAdvice(goalId: String, useCoins: Boolean = false): String =
        api.getGoalAdvice(goalId, useCoins).advice

    suspend fun getGoalAdviceHistory(goalId: String): List<String> = try {
        api.getGoalAdviceHistory(goalId).map { it.advice }
    } catch (_: Exception) {
        emptyList()
    }
}
