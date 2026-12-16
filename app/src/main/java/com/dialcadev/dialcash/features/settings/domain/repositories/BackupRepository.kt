package com.dialcadev.dialcash.features.settings.domain.repositories

interface BackupRepository {
    suspend fun exportBackup(uriString: String)
    suspend fun importBackup(uriString: String)
}