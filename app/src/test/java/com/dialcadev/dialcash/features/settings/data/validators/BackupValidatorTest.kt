package com.dialcadev.dialcash.features.settings.data.validators

import com.dialcadev.dialcash.BuildConfig
import com.dialcadev.dialcash.features.settings.data.migrations.BackupMigrationManager
import com.dialcadev.dialcash.features.settings.data.models.backup.BackupBundleDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import com.google.gson.JsonParseException

class BackupValidatorTest {

    private val validator = BackupValidator()
    private val gson = Gson()
    private val manager = BackupMigrationManager()

    @Test
    fun `accept valid v2 backup`() {
        val backup = loadV2Fixture()

        validator.validate(backup)

        assertEquals(
            BuildConfig.BACKUP_VERSION,
            backup.metadata.backupVersion
        )
    }

    @Test
    fun `accept v1 backup after migration`() {
        val json = loadFixture("backup-v1.json")
        val backup = BackupMigrationManager().migrate(json)

        validator.validate(backup)
    }

    @Test
    fun `reject invalid backup format`() {
        val backup = loadV2Fixture().copy(
            format = "invalid-format"
        )

        assertThrows(IllegalArgumentException::class.java) {
            validator.validate(backup)
        }
    }

    @Test
    fun `reject inconsistent entity count`() {
        val original = loadV2Fixture()

        val backup = original.copy(
            metadata = original.metadata.copy(
                counts = original.metadata.counts.copy(
                    accounts = 99
                )
            )
        )

        assertThrows(IllegalArgumentException::class.java) {
            validator.validate(backup)
        }
    }

    @Test
    fun `reject duplicate account ids`() {
        val original = loadV2Fixture()
        val account = original.database.accounts.single()

        val database = original.database.copy(
            accounts = listOf(
                account,
                account.copy(name = "Duplicada")
            )
        )

        val backup = original.copy(
            metadata = original.metadata.copy(
                counts = original.metadata.counts.copy(
                    accounts = 2
                )
            ),
            database = database
        )

        assertThrows(IllegalArgumentException::class.java) {
            validator.validate(backup)
        }
    }

    @Test
    fun `reject transaction with nonexistent account`() {
        val original = loadV2Fixture()

        val transaction = original.database.transactions.single()
            .copy(accountId = 999)

        val backup = original.copy(
            database = original.database.copy(
                transactions = listOf(transaction)
            )
        )

        assertThrows(IllegalArgumentException::class.java) {
            validator.validate(backup)
        }
    }

    @Test
    fun `reject unknown transaction type`() {
        val original = loadV2Fixture()

        val transaction = original.database.transactions.single()
            .copy(type = "unknown")

        val backup = original.copy(
            database = original.database.copy(
                transactions = listOf(transaction)
            )
        )

        assertThrows(IllegalArgumentException::class.java) {
            validator.validate(backup)
        }
    }

    @Test
    fun `reject malformed json`() {
        assertThrows(IllegalArgumentException::class.java) {
            manager.migrate("{ invalid json")
        }
    }

    private fun loadV2Fixture(): BackupBundleDto {
        return gson.fromJson(
            loadFixture("backup-v2.json"),
            BackupBundleDto::class.java
        )
    }

    private fun loadFixture(name: String): String {
        return requireNotNull(
            javaClass.classLoader?.getResource(name)
        ) {
            "Test fixture not found: $name"
        }.readText()
    }
}
