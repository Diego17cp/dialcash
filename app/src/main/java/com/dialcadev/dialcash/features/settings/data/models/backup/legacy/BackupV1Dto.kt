package com.dialcadev.dialcash.features.settings.data.models.backup.legacy

data class BackupV1Dto(
    val metadata: BackupV1MetadataDto,
    val datastore: BackupV1PreferencesDto,
    val db: BackupV1DatabaseDto
)

data class BackupV1MetadataDto(
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: Long,
    val totalAccounts: Int,
    val totalTransactions: Int,
    val totalIncomeGroups: Int,
)

data class BackupV1PreferencesDto(
    val username: String?,
    val profilePicture: String?,
    val currencySymbol: String?,
    val isBalanceVisible: Boolean,
)

data class BackupV1DatabaseDto(
    val accounts: List<AccountV1Dto>,
    val transactions: List<TransactionV1Dto>,
    val incomeGroups: List<IncomeGroupV1Dto>,
)

data class AccountV1Dto(
    val id: Int,
    val name: String,
    val type: String,
    val balance: Double,
    val createdAt: String?,
)

data class IncomeGroupV1Dto(
    val id: Int,
    val name: String,
    val amount: Double,
    val createdAt: String?,
)

data class TransactionV1Dto(
    val id: Int,
    val accountId: Int,
    val type: String,
    val amount: Double,
    val date: Long,
    val description: String?,
    val relatedIncomeId: Int?,
    val transferAccountId: Int?,
    val createdAt: String?
)