package com.dialcadev.dialcash.features.expense_categories.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseCategoryDao {
    @Insert
    suspend fun insert(category: ExpenseCategory): Long

    @Update
    suspend fun update(category: ExpenseCategory): Int

    @Delete
    suspend fun delete(category: ExpenseCategory): Int

    @Query("""
        SELECT * FROM expense_categories
        WHERE is_archived = 0
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAllActive(): Flow<List<ExpenseCategory>>

    @Query("""
        SELECT * FROM expense_categories
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAll(): Flow<List<ExpenseCategory>>

    @Query("""
        SELECT * FROM expense_categories
        WHERE id = :categoryId
        LIMIT 1
    """)
    suspend fun getById(categoryId: Int): ExpenseCategory?

    @Query("""
        SELECT * FROM expense_categories
        WHERE system_key = :systemKey
        LIMIT 1
    """)
    suspend fun getBySystemKey(systemKey: String): ExpenseCategory?

    @Query("""
        UPDATE expense_categories
        SET is_archived = 1
        WHERE id = :categoryId
    """)
    suspend fun archive(categoryId: Int): Int

    @Query("""
        UPDATE expense_categories
        SET is_archived = 0
        WHERE id = :categoryId
    """)
    suspend fun unarchive(categoryId: Int): Int
}
