package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class RecurringRuleBackupDto(
    val id: Int,
    val templateId: Int,
    val frequency: String,
    val interval: Int,
    val dayOfMonth: Int?,
    val monthDayPolicy: String,
    val startDate: Long,
    val endDate: Long?,
    val status: String,
    val createdAt: String?,
    val updatedAt: String?
)