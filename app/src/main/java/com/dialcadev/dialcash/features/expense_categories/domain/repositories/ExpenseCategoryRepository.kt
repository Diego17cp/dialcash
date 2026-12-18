package com.dialcadev.dialcash.features.expense_categories.domain.repositories

import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import kotlinx.coroutines.flow.Flow

interface ExpenseCategoryRepository {

    suspend fun insertCategory(category: ExpenseCategory): Long

    suspend fun updateCategory(category: ExpenseCategory): Int

    suspend fun deleteCategory(category: ExpenseCategory): Int

    fun getAllActiveCategories(): Flow<List<ExpenseCategory>>

    fun getAllCategories(): Flow<List<ExpenseCategory>>

    suspend fun getCategoryById(categoryId: Int): ExpenseCategory?

    suspend fun getCategoryBySystemKey(systemKey: String): ExpenseCategory?

    suspend fun archiveCategory(categoryId: Int): Int

    suspend fun unarchiveCategory(categoryId: Int): Int
}
