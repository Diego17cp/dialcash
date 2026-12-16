package com.dialcadev.dialcash.features.settings.data.migrations

import androidx.appcompat.app.AppCompatDelegate
import com.dialcadev.dialcash.features.settings.data.models.backup.BackupBundleDto
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import javax.inject.Inject
import javax.inject.Singleton
import com.dialcadev.dialcash.BuildConfig
import com.google.gson.JsonParseException

@Singleton
class BackupMigrationManager @Inject constructor() {
    private val gson = Gson()

    companion object {
        private val CURRENT_BACKUP_VERSION = BuildConfig.BACKUP_VERSION
        private const val FORMAT = "dialcash-backup"
    }

    fun migrate(json: String): BackupBundleDto {
        val root = try {
            JsonParser.parseString(json).also {
                require(it.isJsonObject) { "Backup JSON root must be an object" }
            }.asJsonObject
        } catch (e: JsonParseException) {
            throw IllegalArgumentException("Invalid backup JSON", e)
        }
        val version = detectVersion(root)

        val currentJson = when (version) {
            1 -> migrateV1ToCurrent(root)
            CURRENT_BACKUP_VERSION -> root
            else -> throw IllegalArgumentException("Unsupported backup version: $version")
        }

        return try {
            gson.fromJson(currentJson, BackupBundleDto::class.java)
                ?: throw IllegalArgumentException("Failed to parse backup JSON")
        } catch (e: Exception) {
            throw IllegalArgumentException(
                "Could not deserialize backup version $CURRENT_BACKUP_VERSION",
                e
            )
        }
    }

    private fun detectVersion(root: JsonObject): Int {
        val metadata = root.getAsJsonObject("metadata")
            ?: throw IllegalArgumentException("Missing metadata in backup JSON")

        // V1 used "schemaVersion", V2 uses "backupVersion"
        if (metadata.has("schemaVersion")) return metadata.get("schemaVersion").asInt
        if (metadata.has("backupVersion")) return metadata.get("backupVersion").asInt

        throw IllegalArgumentException("Missing version information in backup JSON")
    }

    private fun migrateV1ToCurrent(v1: JsonObject): JsonObject {
        val metadataV1 = requiredObject(v1, "metadata")
        val datastoreV1 = requiredObject(v1, "datastore")
        val databaseV1 = requiredObject(v1, "db")

        val accounts = requiredArray(databaseV1, "accounts")
        val transactions = requiredArray(databaseV1, "transactions")
        val incomeGroups = requiredArray(databaseV1, "incomeGroups")

        val preferences = JsonObject().apply {
            addProperty("username", datastoreV1.stringOrDefault("username", "user"))
            add("profilePicture", datastoreV1.get("profilePicture") ?: com.google.gson.JsonNull.INSTANCE)
            addProperty("currencySymbol", datastoreV1.stringOrDefault("currencySymbol", "$"))
            addProperty("isBalanceVisible", datastoreV1.booleanOrDefault("isBalanceVisible", true))
            addProperty("themeMode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }

        val database = JsonObject().apply {
            add("accounts", accounts)
            add("transactions", migrateV1Transactions(transactions))
            add("incomeGroups", incomeGroups)

            // These entities did not exist in the v1 backup format.
            add("expenseCategories", JsonArray())
            add("incomeSources", JsonArray())
            add("savingGoals", JsonArray())
            add("goalContributions", JsonArray())
            add("transactionTemplates", JsonArray())
            add("recurringRules", JsonArray())
            add("recurringRuleWeekdays", JsonArray())
            add("recurringOccurrences", JsonArray())
        }

        val counts = JsonObject().apply {
            addProperty("accounts", accounts.size())
            addProperty("transactions", transactions.size())
            addProperty("incomeGroups", incomeGroups.size())
            addProperty("expenseCategories", 0)
            addProperty("incomeSources", 0)
            addProperty("savingGoals", 0)
            addProperty("goalContributions", 0)
            addProperty("transactionTemplates", 0)
            addProperty("recurringRules", 0)
            addProperty("recurringRuleWeekdays", 0)
            addProperty("recurringOccurrences", 0)
        }

        val metadata = JsonObject().apply {
            addProperty("backupVersion", CURRENT_BACKUP_VERSION)
            addProperty("appVersion", metadataV1.stringOrDefault("appVersion", "unknown"))
            addProperty("exportedAt", metadataV1.longOrDefault("exportedAt", 0L))
            add("counts", counts)
        }

        return JsonObject().apply {
            addProperty("format", FORMAT)
            add("metadata", metadata)
            add("preferences", preferences)
            add("database", database)
        }
    }

    private fun migrateV1Transactions(transactions: JsonArray): JsonArray {
        return JsonArray().apply {
            transactions.forEach { element ->
                val transaction = element.asJsonObject.deepCopy()
                transaction.add("expenseCategoryId", null)
                transaction.add("incomeSourceId", null)
                transaction.add("templateId", null)

                add(transaction)
            }
        }
    }

    private fun requiredObject(parent: JsonObject, key: String): JsonObject {
        val element = parent.get(key)
        if (element == null || !element.isJsonObject) throw IllegalArgumentException("Missing or invalid '$key' object in backup JSON")
        return element.asJsonObject
    }

    private fun requiredArray(parent: JsonObject, key: String): JsonArray {
        val element = parent.get(key)
        if (element == null || !element.isJsonArray) throw IllegalArgumentException("Missing or invalid '$key' array in backup JSON")
        return element.asJsonArray
    }

    private fun JsonObject.stringOrDefault(key: String, default: String): String {
        val value = get(key)
        return if (value == null || value.isJsonNull) default else value.asString
    }

    private fun JsonObject.booleanOrDefault(key: String, default: Boolean): Boolean {
        val value = get(key)
        return if (value == null || value.isJsonNull) default else value.asBoolean
    }

    private fun JsonObject.longOrDefault(key: String, default: Long): Long {
        val value = get(key)
        return if (value == null || value.isJsonNull) default else value.asLong
    }
}