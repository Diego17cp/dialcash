package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class TransactionBackupDto(
    val id: Int,
    val accountId: Int,
    val type: String,
    val amount: Double,
    val date: Long,
    val description: String?,
    val relatedIncomeId: Int?,
    val transferAccountId: Int?,
    val expenseCategoryId: Int?,
    val incomeSourceId: Int?,
    val templateId: Int?,
    val createdAt: String?
)