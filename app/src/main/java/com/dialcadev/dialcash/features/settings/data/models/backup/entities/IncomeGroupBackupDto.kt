package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class IncomeGroupBackupDto(
    val id: Int,
    val name: String,
    val amount: Double,
    val createdAt: String?
)