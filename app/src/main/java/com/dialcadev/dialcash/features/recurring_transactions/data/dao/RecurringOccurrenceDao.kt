package com.dialcadev.dialcash.features.recurring_transactions.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrence
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringOccurrenceDao {

    @Insert
    suspend fun insert(occurrence: RecurringOccurrence): Long

    @Insert
    suspend fun insertAll(
        occurrences: List<RecurringOccurrence>
    ): List<Long>

    @Update
    suspend fun update(occurrence: RecurringOccurrence): Int

    @Delete
    suspend fun delete(occurrence: RecurringOccurrence): Int

    @Query("""
        SELECT * FROM recurring_occurrences
        WHERE id = :occurrenceId
        LIMIT 1
    """)
    suspend fun getById(occurrenceId: Int): RecurringOccurrence?

    @Query("""
        SELECT * FROM recurring_occurrences
        WHERE recurring_rule_id = :ruleId
        ORDER BY scheduled_date DESC
    """)
    fun getByRuleId(ruleId: Int): Flow<List<RecurringOccurrence>>

    @Query("""
        SELECT * FROM recurring_occurrences
        WHERE status = :status
        ORDER BY scheduled_date ASC
    """)
    fun getByStatus(
        status: RecurringOccurrenceStatus
    ): Flow<List<RecurringOccurrence>>

    @Query("""
        SELECT * FROM recurring_occurrences
        WHERE status = 'pending'
        AND scheduled_date BETWEEN :startDate AND :endDate
        ORDER BY scheduled_date ASC
    """)
    fun getPendingBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>>

    @Query("""
        SELECT * FROM recurring_occurrences
        WHERE scheduled_date BETWEEN :startDate AND :endDate
        ORDER BY scheduled_date ASC
    """)
    fun getBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>>

    @Query("""
        UPDATE recurring_occurrences
        SET status = :status,
            transaction_id = :transactionId,
            resolved_at = :resolvedAt
        WHERE id = :occurrenceId
    """)
    suspend fun updateResolution(
        occurrenceId: Int,
        status: RecurringOccurrenceStatus,
        transactionId: Int?,
        resolvedAt: String?
    ): Int
}
