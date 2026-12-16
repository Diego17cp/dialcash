package com.dialcadev.dialcash.features.recurring_transactions.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRule
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleWeekday
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringRuleDao {

    @Insert
    suspend fun insert(rule: RecurringRule): Long

    @Update
    suspend fun update(rule: RecurringRule): Int

    @Delete
    suspend fun delete(rule: RecurringRule): Int

    @Query(
        """
        SELECT * FROM recurring_rules
        WHERE id = :ruleId
        LIMIT 1
    """
    )
    suspend fun getById(ruleId: Int): RecurringRule?

    @Query(
        """
        SELECT * FROM recurring_rules
        WHERE template_id = :templateId
        ORDER BY created_at DESC
    """
    )
    fun getByTemplateId(templateId: Int): Flow<List<RecurringRule>>

    @Query(
        """
        SELECT * FROM recurring_rules
        ORDER BY created_at DESC
    """
    )
    fun getAll(): Flow<List<RecurringRule>>

    @Query(
        """
        SELECT * FROM recurring_rules
        WHERE status = :status
        ORDER BY start_date ASC
    """
    )
    fun getByStatus(status: RecurringRuleStatus): Flow<List<RecurringRule>>

    @Query(
        """
        SELECT * FROM recurring_rules
        WHERE status = 'active'
        AND start_date <= :throughDate
        AND (end_date IS NULL OR end_date >= :fromDate)
        ORDER BY start_date ASC
    """
    )
    suspend fun getActiveRulesInRange(
        fromDate: Long,
        throughDate: Long
    ): List<RecurringRule>

    @Insert
    suspend fun insertWeekdays(
        weekdays: List<RecurringRuleWeekday>
    ): List<Long>

    @Query(
        """
        SELECT * FROM recurring_rule_weekdays
        WHERE recurring_rule_id = :ruleId
        ORDER BY weekday ASC
    """
    )
    suspend fun getWeekdays(ruleId: Int): List<RecurringRuleWeekday>

    @Query(
        """
        DELETE FROM recurring_rule_weekdays
        WHERE recurring_rule_id = :ruleId
    """
    )
    suspend fun deleteWeekdays(ruleId: Int): Int

    @Query("SELECT * FROM recurring_rule_weekdays ORDER BY recurring_rule_id ASC, weekday ASC")
    suspend fun getAllWeekdays(): List<RecurringRuleWeekday>
}
