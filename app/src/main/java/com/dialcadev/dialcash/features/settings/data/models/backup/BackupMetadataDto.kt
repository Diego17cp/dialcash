package com.dialcadev.dialcash.features.settings.data.models.backup

data class BackupMetadataDto(
    val backupVersion: Int,
    val appVersion: String,
    val exportedAt: Long,
    val counts: BackupCountsDto
)

data class BackupCountsDto(
    val accounts: Int,
    val transactions: Int,
    val incomeGroups: Int,
    val expenseCategories: Int,
    val incomeSources: Int,
    val savingGoals: Int,
    val goalContributions: Int,
    val transactionTemplates: Int,
    val recurringRules: Int,
    val recurringRuleWeekdays: Int,
    val recurringOccurrences: Int
)