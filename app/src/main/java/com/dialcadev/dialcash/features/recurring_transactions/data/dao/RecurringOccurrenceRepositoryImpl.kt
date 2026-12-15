package com.dialcadev.dialcash.features.recurring_transactions.data.repositories

import com.dialcadev.dialcash.features.recurring_transactions.data.dao.RecurringOccurrenceDao
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrence
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.RecurringOccurrenceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecurringOccurrenceRepositoryImpl @Inject constructor(
    private val recurringOccurrenceDao: RecurringOccurrenceDao
) : RecurringOccurrenceRepository {

    override suspend fun insertOccurrence(
        occurrence: RecurringOccurrence
    ): Long =
        recurringOccurrenceDao.insert(occurrence)

    override suspend fun insertOccurrences(
        occurrences: List<RecurringOccurrence>
    ): List<Long> =
        recurringOccurrenceDao.insertAll(occurrences)

    override suspend fun updateOccurrence(
        occurrence: RecurringOccurrence
    ): Int =
        recurringOccurrenceDao.update(occurrence)

    override suspend fun deleteOccurrence(
        occurrence: RecurringOccurrence
    ): Int =
        recurringOccurrenceDao.delete(occurrence)

    override suspend fun getOccurrenceById(
        occurrenceId: Int
    ): RecurringOccurrence? =
        recurringOccurrenceDao.getById(occurrenceId)

    override fun getOccurrencesByRuleId(
        ruleId: Int
    ): Flow<List<RecurringOccurrence>> =
        recurringOccurrenceDao.getByRuleId(ruleId)

    override fun getOccurrencesByStatus(
        status: RecurringOccurrenceStatus
    ): Flow<List<RecurringOccurrence>> =
        recurringOccurrenceDao.getByStatus(status)

    override fun getPendingBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>> =
        recurringOccurrenceDao.getPendingBetween(startDate, endDate)

    override fun getBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<RecurringOccurrence>> =
        recurringOccurrenceDao.getBetween(startDate, endDate)

    override suspend fun updateResolution(
        occurrenceId: Int,
        status: RecurringOccurrenceStatus,
        transactionId: Int?,
        resolvedAt: String?
    ): Int =
        recurringOccurrenceDao.updateResolution(
            occurrenceId = occurrenceId,
            status = status,
            transactionId = transactionId,
            resolvedAt = resolvedAt
        )
}
