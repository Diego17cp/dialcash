package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class AccountBackupDto(
    val id: Int,
    val name: String,
    val type: String,
    val balance: Double,
    val createdAt: String?,
)
