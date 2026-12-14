package com.dialcadev.dialcash.core.database.converters

import androidx.room.TypeConverter
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.MonthDayPolicy
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurrencyFrequency
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus

class RecurringTransactionTypeConverters {
    @TypeConverter
    fun recurrencyFrequencyToCode(value: RecurrencyFrequency): String = value.code

    @TypeConverter
    fun codeToRecurrencyFrequency(value: String): RecurrencyFrequency = RecurrencyFrequency.fromCode(value)

    @TypeConverter
    fun monthDayPolicyToCode(value: MonthDayPolicy): String = value.code

    @TypeConverter
    fun codeToMonthDayPolicy(value: String): MonthDayPolicy = MonthDayPolicy.fromCode(value)

    @TypeConverter
    fun recurringRuleStatusToCode(value: RecurringRuleStatus): String = value.code

    @TypeConverter
    fun codeToRecurringRuleStatus(value: String): RecurringRuleStatus = RecurringRuleStatus.fromCode(value)

    @TypeConverter
    fun recurringOccurrenceStatusToCode(value: RecurringOccurrenceStatus): String = value.code

    @TypeConverter
    fun codeToRecurringOccurrenceStatus(value: String): RecurringOccurrenceStatus = RecurringOccurrenceStatus.fromCode(value)
}
