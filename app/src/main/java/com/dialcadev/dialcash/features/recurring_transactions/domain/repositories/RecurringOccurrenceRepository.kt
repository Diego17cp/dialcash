package com.dialcadev.dialcash.features.recurring_transactions.domain.repositories

import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrence
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus
import kotlinx.coroutines.flow.Flow

interface RecurringOccurrenceRepository {

    suspend fun insertOccurrence(occurrence: RecurringOccurrence): Long

    suspend fun insertOccurrences(
        occurrences: List<RecurringOccurrence>
    ): List<Long>

    suspend fun updateOccurrence(occurrence: RecurringOccurrence): Int

    suspend fun deleteOccurrence(occurrence: RecurringOccurrence): Int

    suspend fun getOccurrenceById(occurrenceId: Int): RecurringOccurrence?

    fun getOccurrencesByRuleId(
        ruleId: Int
    ): Flow<List<RecurringOccurrence>>

    fun getOccurrencesByStatus(
        status: RecurringOccurrenceStatus
    ): Flow<List<RecurringOccurrence>>

    fun getPendingBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>>

    fun getBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>>

    suspend fun updateResolution(
        occurrenceId: Int,
        status: RecurringOccurrenceStatus,
        transactionId: Int?,
        resolvedAt: String?
    ): Int
}
