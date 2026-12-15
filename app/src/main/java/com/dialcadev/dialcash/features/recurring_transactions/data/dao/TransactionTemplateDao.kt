package com.dialcadev.dialcash.features.recurring_transactions.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionTemplateDao {

    @Insert
    suspend fun insert(template: TransactionTemplate): Long

    @Update
    suspend fun update(template: TransactionTemplate): Int

    @Delete
    suspend fun delete(template: TransactionTemplate): Int

    @Query("""
        SELECT * FROM transaction_templates
        WHERE id = :templateId
        LIMIT 1
    """)
    suspend fun getById(templateId: Int): TransactionTemplate?

    @Query("""
        SELECT * FROM transaction_templates
        WHERE is_archived = 0
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAllActive(): Flow<List<TransactionTemplate>>

    @Query("""
        SELECT * FROM transaction_templates
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAll(): Flow<List<TransactionTemplate>>

    @Query("""
        UPDATE transaction_templates
        SET is_archived = 1
        WHERE id = :templateId
    """)
    suspend fun archive(templateId: Int): Int

    @Query("""
        UPDATE transaction_templates
        SET is_archived = 0
        WHERE id = :templateId
    """)
    suspend fun unarchive(templateId: Int): Int
}
