package com.dialcadev.dialcash.features.expense_categories.data.repositories

import com.dialcadev.dialcash.features.expense_categories.data.dao.ExpenseCategoryDao
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import com.dialcadev.dialcash.features.expense_categories.domain.repositories.ExpenseCategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ExpenseCategoryRepositoryImpl @Inject constructor(
    private val expenseCategoryDao: ExpenseCategoryDao
) : ExpenseCategoryRepository {

    override suspend fun insertCategory(category: ExpenseCategory): Long =
        expenseCategoryDao.insert(category)

    override suspend fun updateCategory(category: ExpenseCategory): Int =
        expenseCategoryDao.update(category)

    override suspend fun deleteCategory(category: ExpenseCategory): Int =
        expenseCategoryDao.delete(category)

    override fun getAllActiveCategories(): Flow<List<ExpenseCategory>> =
        expenseCategoryDao.getAllActive()

    override fun getAllCategories(): Flow<List<ExpenseCategory>> =
        expenseCategoryDao.getAll()

    override suspend fun getCategoryById(categoryId: Int): ExpenseCategory? =
        expenseCategoryDao.getById(categoryId)

    override suspend fun getCategoryBySystemKey(systemKey: String): ExpenseCategory? =
        expenseCategoryDao.getBySystemKey(systemKey)

    override suspend fun archiveCategory(categoryId: Int): Int =
        expenseCategoryDao.archive(categoryId)

    override suspend fun unarchiveCategory(categoryId: Int): Int =
        expenseCategoryDao.unarchive(categoryId)
}
