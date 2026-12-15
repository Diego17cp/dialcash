package com.dialcadev.dialcash.features.settings.data.models.backup

data class BackupBundleDto(
    val format: String,
    val metadata: BackupMetadataDto,
    val preferences: BackupPreferencesDto,
    val database: DatabaseBackupDto
)