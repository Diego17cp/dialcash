package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class GoalContributionBackupDto(
    val id: Int,
    val goalId: Int,
    val transactionId: Int?,
    val amount: Double,
    val type: String,
    val date: Long,
    val description: String?,
    val createdAt: String?
)