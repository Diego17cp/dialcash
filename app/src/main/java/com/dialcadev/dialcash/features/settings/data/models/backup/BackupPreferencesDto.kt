package com.dialcadev.dialcash.features.settings.data.models.backup

data class BackupPreferencesDto(
    val username: String,
    val profilePicture: String?,
    val currencySymbol: String,
    val isBalanceVisible: Boolean,
    val themeMode: Int
)