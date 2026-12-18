
package com.dialcadev.dialcash.features.settings.data.mappers

import com.dialcadev.dialcash.features.settings.data.models.backup.entities.*

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.transactions.domain.models.Transaction
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoal
import com.dialcadev.dialcash.features.goals.domain.models.GoalContribution
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRule
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleWeekday
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrence

import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus
import com.dialcadev.dialcash.features.goals.domain.models.GoalContributionType
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurrencyFrequency
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.MonthDayPolicy
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus
import com.dialcadev.dialcash.core.models.IconType

object BackupMapper {

    // ---------------------------------------------------------
    // ACCOUNT
    // ---------------------------------------------------------

    fun Account.toBackupDto() = AccountBackupDto(
        id = id,
        name = name,
        type = type,
        balance = balance,
        createdAt = createdAt
    )

    fun AccountBackupDto.toEntity() = Account(
        id = id,
        name = name,
        type = type,
        balance = balance,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // TRANSACTION
    // ---------------------------------------------------------

    fun Transaction.toBackupDto() = TransactionBackupDto(
        id = id,
        accountId = accountId,
        type = type.code,
        amount = amount,
        date = date,
        description = description,
        relatedIncomeId = relatedIncomeId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        templateId = templateId,
        createdAt = createdAt
    )

    fun TransactionBackupDto.toEntity() = Transaction(
        id = id,
        accountId = accountId,
        type = TransactionType.fromCode(type),
        amount = amount,
        date = date,
        description = description,
        relatedIncomeId = relatedIncomeId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        templateId = templateId,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // INCOME GROUP
    // ---------------------------------------------------------

    fun IncomeGroup.toBackupDto() = IncomeGroupBackupDto(
        id = id,
        name = name,
        amount = amount,
        createdAt = createdAt
    )

    fun IncomeGroupBackupDto.toEntity() = IncomeGroup(
        id = id,
        name = name,
        amount = amount,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // EXPENSE CATEGORY
    // ---------------------------------------------------------

    fun ExpenseCategory.toBackupDto() = ExpenseCategoryBackupDto(
        id = id,
        name = name,
        iconType = iconType.code,
        iconValue = iconValue,
        color = color,
        isSystem = isSystem,
        systemKey = systemKey,
        isArchived = isArchived,
        createdAt = createdAt
    )

    fun ExpenseCategoryBackupDto.toEntity() = ExpenseCategory(
        id = id,
        name = name,
        iconType = IconType.fromCode(iconType),
        iconValue = iconValue,
        color = color,
        isSystem = isSystem,
        systemKey = systemKey,
        isArchived = isArchived,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // INCOME SOURCE
    // ---------------------------------------------------------

    fun IncomeSource.toBackupDto() = IncomeSourceBackupDto(
        id = id,
        name = name,
        iconType = iconType.code,
        iconValue = iconValue,
        color = color,
        isArchived = isArchived,
        createdAt = createdAt
    )

    fun IncomeSourceBackupDto.toEntity() = IncomeSource(
        id = id,
        name = name,
        iconType = IconType.fromCode(iconType),
        iconValue = iconValue,
        color = color,
        isArchived = isArchived,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // SAVING GOAL
    // ---------------------------------------------------------

    fun SavingGoal.toBackupDto() = SavingGoalBackupDto(
        id = id,
        name = name,
        description = description,
        targetAmount = targetAmount,
        targetDate = targetDate,
        iconType = iconType.code,
        iconValue = iconValue,
        color = color,
        status = status.code,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun SavingGoalBackupDto.toEntity() = SavingGoal(
        id = id,
        name = name,
        description = description,
        targetAmount = targetAmount,
        targetDate = targetDate,
        iconType = IconType.fromCode(iconType),
        iconValue = iconValue,
        color = color,
        status = SavingGoalStatus.fromCode(status),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    // ---------------------------------------------------------
    // GOAL CONTRIBUTION
    // ---------------------------------------------------------

    fun GoalContribution.toBackupDto() = GoalContributionBackupDto(
        id = id,
        goalId = goalId,
        transactionId = transactionId,
        amount = amount,
        type = type.code,
        date = date,
        description = description,
        createdAt = createdAt
    )

    fun GoalContributionBackupDto.toEntity() = GoalContribution(
        id = id,
        goalId = goalId,
        transactionId = transactionId,
        amount = amount,
        type = GoalContributionType.fromCode(type),
        date = date,
        description = description,
        createdAt = createdAt
    )

    // ---------------------------------------------------------
    // TRANSACTION TEMPLATE
    // ---------------------------------------------------------

    fun TransactionTemplate.toBackupDto() = TransactionTemplateBackupDto(
        id = id,
        name = name,
        type = type.code,
        defaultAmount = defaultAmount,
        description = description,
        accountId = accountId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun TransactionTemplateBackupDto.toEntity() = TransactionTemplate(
        id = id,
        name = name,
        type = TransactionType.fromCode(type),
        defaultAmount = defaultAmount,
        description = description,
        accountId = accountId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    // ---------------------------------------------------------
    // RECURRING RULE
    // ---------------------------------------------------------

    fun RecurringRule.toBackupDto() = RecurringRuleBackupDto(
        id = id,
        templateId = templateId,
        frequency = frequency.code,
        interval = interval,
        dayOfMonth = dayOfMonth,
        monthDayPolicy = monthDayPolicy.code,
        startDate = startDate,
        endDate = endDate,
        status = status.code,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun RecurringRuleBackupDto.toEntity() = RecurringRule(
        id = id,
        templateId = templateId,
        frequency = RecurrencyFrequency.fromCode(frequency),
        interval = interval,
        dayOfMonth = dayOfMonth,
        monthDayPolicy = MonthDayPolicy.fromCode(monthDayPolicy),
        startDate = startDate,
        endDate = endDate,
        status = RecurringRuleStatus.fromCode(status),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    // ---------------------------------------------------------
    // RECURRING RULE WEEKDAY
    // ---------------------------------------------------------

    fun RecurringRuleWeekday.toBackupDto() = RecurringRuleWeekdayBackupDto(
        recurringRuleId = recurringRuleId,
        weekday = weekday
    )

    fun RecurringRuleWeekdayBackupDto.toEntity() = RecurringRuleWeekday(
        recurringRuleId = recurringRuleId,
        weekday = weekday
    )

    // ---------------------------------------------------------
    // RECURRING OCCURRENCE
    // ---------------------------------------------------------

    fun RecurringOccurrence.toBackupDto() = RecurringOccurrenceBackupDto(
        id = id,
        recurringRuleId = recurringRuleId,
        scheduledDate = scheduledDate,
        name = name,
        type = type.code,
        amount = amount,
        description = description,
        accountId = accountId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        transactionId = transactionId,
        status = status.code,
        createdAt = createdAt,
        resolvedAt = resolvedAt
    )

    fun RecurringOccurrenceBackupDto.toEntity() = RecurringOccurrence(
        id = id,
        recurringRuleId = recurringRuleId,
        scheduledDate = scheduledDate,
        name = name,
        type = TransactionType.fromCode(type),
        amount = amount,
        description = description,
        accountId = accountId,
        transferAccountId = transferAccountId,
        expenseCategoryId = expenseCategoryId,
        incomeSourceId = incomeSourceId,
        transactionId = transactionId,
        status = RecurringOccurrenceStatus.fromCode(status),
        createdAt = createdAt,
        resolvedAt = resolvedAt
    )
}
