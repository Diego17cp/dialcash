package com.dialcadev.dialcash.features.settings.data.models.backup

import com.dialcadev.dialcash.features.settings.data.models.backup.entities.*

data class DatabaseBackupDto(
    val accounts: List<AccountBackupDto>,
    val transactions: List<TransactionBackupDto>,
    val incomeGroups: List<IncomeGroupBackupDto>,
    val expenseCategories: List<ExpenseCategoryBackupDto>,
    val incomeSources: List<IncomeSourceBackupDto>,
    val savingGoals: List<SavingGoalBackupDto>,
    val goalContributions: List<GoalContributionBackupDto>,
    val transactionTemplates: List<TransactionTemplateBackupDto>,
    val recurringRules: List<RecurringRuleBackupDto>,
    val recurringRuleWeekdays: List<RecurringRuleWeekdayBackupDto>,
    val recurringOccurrences: List<RecurringOccurrenceBackupDto>
)
