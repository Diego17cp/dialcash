package com.dialcadev.dialcash.features.settings.data.models.backup.entities

data class ExpenseCategoryBackupDto(
    val id: Int,
    val name: String,
    val iconType: String,
    val iconValue: String,
    val color: String?,
    val isSystem: Boolean,
    val systemKey: String?,
    val isArchived: Boolean,
    val createdAt: String?
)