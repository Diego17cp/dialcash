package com.dialcadev.dialcash.features.settings.data.migrations

import androidx.appcompat.app.AppCompatDelegate
import com.dialcadev.dialcash.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupMigrationManagerTest {

    private val manager = BackupMigrationManager()

    @Test
    fun `migrate v1 backup to current version`() {
        val result = manager.migrate(loadFixture("backup-v1.json"))

        assertEquals("dialcash-backup", result.format)
        assertEquals(
            BuildConfig.BACKUP_VERSION,
            result.metadata.backupVersion
        )

        assertEquals("Test User", result.preferences.username)
        assertEquals("S/", result.preferences.currencySymbol)
        assertEquals(false, result.preferences.isBalanceVisible)
        assertEquals(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            result.preferences.themeMode
        )

        assertEquals(2, result.database.accounts.size)
        assertEquals(1, result.database.transactions.size)
        assertEquals(1, result.database.incomeGroups.size)

        // Las entidades que no existían en v1 deben quedar vacías.
        assertEquals(0, result.database.expenseCategories.size)
        assertEquals(0, result.database.incomeSources.size)
        assertEquals(0, result.database.savingGoals.size)
        assertEquals(0, result.database.goalContributions.size)
        assertEquals(0, result.database.transactionTemplates.size)
        assertEquals(0, result.database.recurringRules.size)
        assertEquals(0, result.database.recurringRuleWeekdays.size)
        assertEquals(0, result.database.recurringOccurrences.size)
    }

    @Test
    fun `preserve transfer account id from v1`() {
        val result = manager.migrate(loadFixture("backup-v1.json"))

        val transaction = result.database.transactions.single()

        assertEquals("transfer", transaction.type)
        assertEquals(1, transaction.accountId)
        assertEquals(2, transaction.transferAccountId)

        // Estos campos no existían en el formato v1.
        assertNull(transaction.expenseCategoryId)
        assertNull(transaction.incomeSourceId)
        assertNull(transaction.templateId)
    }

    @Test
    fun `accept current v2 backup without changing its data`() {
        val result = manager.migrate(loadFixture("backup-v2.json"))

        assertEquals(
            BuildConfig.BACKUP_VERSION,
            result.metadata.backupVersion
        )
        assertEquals(1, result.database.accounts.size)
        assertEquals(1, result.database.transactions.size)

        val transaction = result.database.transactions.single()

        assertEquals(10, transaction.id)
        assertEquals(1, transaction.accountId)
        assertEquals("expense", transaction.type)
        assertEquals(25.5, transaction.amount, 0.0)
    }

    @Test
    fun `reject unsupported backup version`() {
        val json = loadFixture("backup-v1.json")
            .replace(
                "\"schemaVersion\": 1",
                "\"schemaVersion\": 99"
            )

        assertThrows(IllegalArgumentException::class.java) {
            manager.migrate(json)
        }
    }

    @Test
    fun `reject malformed json`() {
        assertThrows(IllegalArgumentException::class.java) {
            manager.migrate("{ invalid json")
        }
    }

    private fun loadFixture(name: String): String {
        return requireNotNull(
            javaClass.classLoader?.getResource(name)
        ) {
            "Test fixture not found: $name"
        }.readText()
    }
}
