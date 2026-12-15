package com.dialcadev.dialcash.features.recurring_transactions.domain.repositories

import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRule
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleWeekday
import kotlinx.coroutines.flow.Flow

interface RecurringRuleRepository {

    suspend fun insertRule(rule: RecurringRule): Long

    suspend fun updateRule(rule: RecurringRule): Int

    suspend fun deleteRule(rule: RecurringRule): Int

    suspend fun getRuleById(ruleId: Int): RecurringRule?

    fun getRulesByTemplateId(templateId: Int): Flow<List<RecurringRule>>

    fun getAllRules(): Flow<List<RecurringRule>>

    fun getRulesByStatus(status: RecurringRuleStatus): Flow<List<RecurringRule>>

    suspend fun getActiveRulesInRange(
        fromDate: Long,
        throughDate: Long
    ): List<RecurringRule>

    suspend fun insertWeekdays(
        weekdays: List<RecurringRuleWeekday>
    ): List<Long>

    suspend fun getWeekdays(ruleId: Int): List<RecurringRuleWeekday>

    suspend fun deleteWeekdays(ruleId: Int): Int
}
