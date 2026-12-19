package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.Category

class CategoryRepository(
    private val api: FinSaviorApi
) {
    suspend fun getCategories(): List<Category> = try {
        api.getCategories()
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun createCategory(name: String, icon: String, color: String): Category {
        val id = name.trim().lowercase().replace(Regex("\\s+"), "_")
        return api.createCategory(Category(id = id, name = name.trim(), icon = icon, color = color))
    }

    suspend fun updateCategory(category: Category): Category =
        api.updateCategory(category.id, category)

    suspend fun deleteCategory(id: String) {
        api.deleteCategory(id)
    }
}
