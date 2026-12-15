package com.dialcadev.dialcash.features.recurring_transactions.data.repositories

import com.dialcadev.dialcash.features.recurring_transactions.data.dao.RecurringRuleDao
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRule
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleWeekday
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.RecurringRuleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecurringRuleRepositoryImpl @Inject constructor(
    private val recurringRuleDao: RecurringRuleDao
) : RecurringRuleRepository {

    override suspend fun insertRule(rule: RecurringRule): Long =
        recurringRuleDao.insert(rule)

    override suspend fun updateRule(rule: RecurringRule): Int =
        recurringRuleDao.update(rule)

    override suspend fun deleteRule(rule: RecurringRule): Int =
        recurringRuleDao.delete(rule)

    override suspend fun getRuleById(ruleId: Int): RecurringRule? =
        recurringRuleDao.getById(ruleId)

    override fun getRulesByTemplateId(
        templateId: Int
    ): Flow<List<RecurringRule>> =
        recurringRuleDao.getByTemplateId(templateId)

    override fun getAllRules(): Flow<List<RecurringRule>> =
        recurringRuleDao.getAll()

    override fun getRulesByStatus(
        status: RecurringRuleStatus
    ): Flow<List<RecurringRule>> =
        recurringRuleDao.getByStatus(status)

    override suspend fun getActiveRulesInRange(
        fromDate: Long,
        throughDate: Long
    ): List<RecurringRule> =
        recurringRuleDao.getActiveRulesInRange(fromDate, throughDate)

    override suspend fun insertWeekdays(
        weekdays: List<RecurringRuleWeekday>
    ): List<Long> =
        recurringRuleDao.insertWeekdays(weekdays)

    override suspend fun getWeekdays(
        ruleId: Int
    ): List<RecurringRuleWeekday> =
        recurringRuleDao.getWeekdays(ruleId)

    override suspend fun deleteWeekdays(ruleId: Int): Int =
        recurringRuleDao.deleteWeekdays(ruleId)
}
