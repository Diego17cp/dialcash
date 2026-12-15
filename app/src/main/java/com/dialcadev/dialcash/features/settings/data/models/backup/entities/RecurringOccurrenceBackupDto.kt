package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class RecurringOccurrenceBackupDto(
    val id: Int,
    val recurringRuleId: Int,
    val scheduledDate: Long,
    val name: String,
    val type: String,
    val amount: Double,
    val description: String?,
    val accountId: Int?,
    val transferAccountId: Int?,
    val expenseCategoryId: Int?,
    val incomeSourceId: Int?,
    val transactionId: Int?,
    val status: String,
    val createdAt: String?,
    val resolvedAt: String?
)