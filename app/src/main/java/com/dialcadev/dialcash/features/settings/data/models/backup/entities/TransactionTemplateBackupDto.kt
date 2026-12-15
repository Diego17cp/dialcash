package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class TransactionTemplateBackupDto(
    val id: Int,
    val name: String,
    val type: String,
    val defaultAmount: Double,
    val description: String?,
    val accountId: Int?,
    val transferAccountId: Int?,
    val expenseCategoryId: Int?,
    val incomeSourceId: Int?,
    val isArchived: Boolean,
    val createdAt: String?,
    val updatedAt: String?
)