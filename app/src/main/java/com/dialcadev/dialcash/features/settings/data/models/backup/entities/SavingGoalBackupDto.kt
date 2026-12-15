package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class SavingGoalBackupDto(
    val id: Int,
    val name: String,
    val description: String?,
    val targetAmount: Double,
    val targetDate: Long?,
    val iconType: String,
    val iconValue: String,
    val color: String?,
    val status: String,
    val createdAt: String?,
    val updatedAt: String?
)