package com.dialcadev.dialcash.features.settings.data.repositories

import android.content.Context
import android.net.Uri
import android.util.Log
import com.dialcadev.dialcash.core.database.AppDB
import com.dialcadev.dialcash.core.datastore.UserDataStore
import com.dialcadev.dialcash.features.settings.domain.repositories.BackupRepository
import com.google.gson.GsonBuilder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.net.toUri
import androidx.room.withTransaction
import com.dialcadev.dialcash.BuildConfig
import com.dialcadev.dialcash.features.settings.data.models.backup.BackupBundleDto
import com.dialcadev.dialcash.features.settings.data.models.backup.BackupMetadata
import com.dialcadev.dialcash.features.settings.data.models.backup.DataStoreBackup
import com.dialcadev.dialcash.features.settings.data.models.backup.DatabaseBackup
import com.dialcadev.dialcash.features.settings.data.migrations.BackupMigrationManager
import com.dialcadev.dialcash.features.settings.data.validators.BackupValidator
import com.dialcadev.dialcash.features.settings.data.mappers.BackupMapper
import com.dialcadev.dialcash.features.settings.data.models.backup.DatabaseBackupDto
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import com.google.gson.stream.JsonWriter
import java.io.BufferedInputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import android.net.Uri
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDB,
    private val userDataStore: UserDataStore,
    private val backupMigrationManager: BackupMigrationManager = BackupMigrationManager(),
    private val backupValidator: BackupValidator = BackupValidator()
) : BackupRepository {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    override suspend fun exportBackup(uriString: String) {
        try {
            val uri = uriString.toUri()

            val databaseBackup = db.withTransaction {
                val accounts = db.accountDao().getAllAccounts().first()
                val transactions = db.transactionDao().getAllTransactions().first()
                val incomeGroups = db.incomeGroupDao().getAllIncomeGroups().first()
                val expenseCategories = db.expenseCategoryDao().getAllExpenseCategories().first()
                val incomeSources = db.incomeSourceDao().getAllIncomeSources().first()
                val savingGoals = db.savingGoalDao().getAllSavingGoals().first()
                val goalContributions = db.goalContributionDao().getAllContributions().first()
                val transactionTemplates = db.transactionTemplateDao().getAllTemplates().first()
                val recurringRules = db.recurringRuleDao().getAllRecurringRules().first()
                val recurringRuleWeekdays = db.recurringRuleWeekdayDao().getAllWeekdays().first()
                val recurringOccurrences =
                    db.recurringOccurrenceDao().getBetween(Long.MIN_VALUE, Long.MAX_VALUE).first()

                with(BackupMapper) {
                    DatabaseBackupDto(
                        accounts = accounts.map { it.toDto() },
                        transactions = transactions.map { it.toDto() },
                        incomeGroups = incomeGroups.map { it.toDto() },
                        expenseCategories = expenseCategories.map { it.toDto() },
                        incomeSources = incomeSources.map { it.toDto() },
                        savingGoals = savingGoals.map { it.toDto() },
                        goalContributions = goalContributions.map { it.toDto() },
                        transactionTemplates = transactionTemplates.map { it.toDto() },
                        recurringRules = recurringRules.map { it.toDto() },
                        recurringRuleWeekdays = recurringRuleWeekdays.map { it.toDto() },
                        recurringOccurrences = recurringOccurrences.map { it.toDto() }
                    )
                }
            }

            val userData = userDataStore.getUserData().first()

            val preferences = BackupPreferencesDto(
                username = userData.name,
                profilePicture = userData.photoUri.takeIf { it.isNotEmpty() },
                currencySymbol = userData.currencySymbol,
                isBalanceVisible = userData.isBalanceVisible,
                themeMode = userData.themeMode
            )

            val counts = BackupCountsDto(
                accounts = databaseBackup.accounts.size,
                transactions = databaseBackup.transactions.size,
                incomeGroups = databaseBackup.incomeGroups.size,
                expenseCategories = databaseBackup.expenseCategories.size,
                incomeSources = databaseBackup.incomeSources.size,
                savingGoals = databaseBackup.savingGoals.size,
                goalContributions = databaseBackup.goalContributions.size,
                transactionTemplates = databaseBackup.transactionTemplates.size,
                recurringRules = databaseBackup.recurringRules.size,
                recurringRuleWeekdays = databaseBackup.recurringRuleWeekdays.size,
                recurringOccurrences = databaseBackup.recurringOccurrences.size
            )

            val backup = BackupBundleDto(
                format = "dialcash-backup",
                metadata = BackupMetadata(
                    backupVersion = BuildConfig.BACKUP_VERSION,
                    appVersion = BuildConfig.VERSION_NAME,
                    exportedAt = System.currentTimeMillis(),
                    counts = counts
                ),
                preferences = preferences,
                database = databaseBackup
            )

            writeBackup(uri, backup)

            Log.d("BackupRepository", "Export completed successfully")
        } catch (e: Exception) {
            Log.e("BackupRepository", "Error during export: ${e.message}", e)
            throw e
        }
    }

    private suspend fun writeBackup(uri: Uri, backup: BackupBundleDto) = withContext(Dispatchers.IO) {
        val json = gson.toJson(backup)
        val bytes = json.toByteArray(Charsets.UTF_8)

        val outputStream = context.contentResolver
            .openOutputStream(uri, "wt")
            ?: throw Exception("Could not open output stream")

        outputStream.use { stream ->
            stream.write(bytes)
            stream.flush()
        }
    }

    override suspend fun importBackup(uriString: String) {
        val uri = uriString.toUri()

        val json = context.contentResolver
            .openInputStream(uri)
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
            ?: throw Exception("Could not open content stream")

        val backup = backupMigrationManager.migrate(json)
        backupValidator.validate(backup)
        val prevPreferences = userDataStore.getUserData().first()

        try {
            userDataStore.updateBackupPreferences(
                name = backup.preferences.username,
                photoUri = backup.preferences.profilePicture ?: "",
                currencySymbol = backup.preferences.currencySymbol,
                isBalanceVisible = backup.preferences.isBalanceVisible,
                themeMode = backup.preferences.themeMode,
                isRegistered = backup.preferences.username.isNotBlank()
            )
            db.withTransaction {
                restoreDatabase(backup.database)
            }
        } catch (error: Exception) {
            withContext(NonCancellable) {
                try {
                    userDataStore.updateBackupPreferences(
                        name = prevPreferences.name,
                        photoUri = prevPreferences.photoUri,
                        currencySymbol = prevPreferences.currencySymbol,
                        isBalanceVisible = prevPreferences.isBalanceVisible,
                        themeMode = prevPreferences.themeMode,
                        isRegistered = prevPreferences.isRegistered
                    )
                } catch (rollbackError: Exception) {
                    error.addSuppressed(rollbackError)
                }
            }
            throw error
        }
    }

    private suspend fun restoreDatabase(backup: DatabaseBackupDto) {
        db.clearAllTables()

        // Independent tables first: accounts, income groups, expense categories, income sources, saving goals
        val accounts = with(BackupMapper) { backup.accounts.map { it.toEntity() } }
        db.accountDao().insertAll(accounts)
        val incomeGroups = with(BackupMapper) { backup.incomeGroups.map { it.toEntity() } }
        db.incomeGroupDao().insertAll(incomeGroups)
        val expenseCategories = with(BackupMapper) { backup.expenseCategories.map { it.toEntity() } }
        expenseCategories.forEach { db.expenseCategoryDao().insert(it) }
        val incomeSources = with(BackupMapper) { backup.incomeSources.map { it.toEntity() } }
        incomeSources.forEach { db.incomeSourceDao().insert(it) }
        val savingGoals = with(BackupMapper) { backup.savingGoals.map { it.toEntity() } }
        savingGoals.forEach { db.savingGoalDao().insert(it) }

        // Dependent tables next: 
        val templates = with(BackupMapper) { backup.transactionTemplates.map { it.toEntity() } }
        templates.forEach { db.transactionTemplateDao().insert(it) }
        val recurringRules = with(BackupMapper) { backup.recurringRules.map { it.toEntity() } }
        recurringRules.forEach { db.recurringRuleDao().insert(it) }
        val weekdays = with(BackupMapper) { backup.recurringRuleWeekdays.map { it.toEntity() } }
        if (weekdays.isNotEmpty()) db.recurringRuleWeekdayDao().insertWeekdays(weekdays)
        val transactions = with(BackupMapper) { backup.transactions.map { it.toEntity() } }
        db.transactionDao().insertAll(transactions)

        val contributions = with(BackupMapper) { backup.goalContributions.map { it.toEntity() } }
        contributions.forEach { db.goalContributionDao().insert(it) }
        val occurrences = with(BackupMapper) { backup.recurringOccurrences.map { it.toEntity() } }
        db.recurringOccurrenceDao().insertAll(occurrences)
    }
}