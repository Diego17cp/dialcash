package com.dialcadev.dialcash.features.settings.data.validators

import com.dialcadev.dialcash.features.settings.data.models.backup.BackupBundleDto
import com.dialcadev.dialcash.features.settings.data.models.backup.entities.*

import com.dialcadev.dialcash.core.models.IconType
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus
import com.dialcadev.dialcash.features.goals.domain.models.GoalContributionType
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurrencyFrequency
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.MonthDayPolicy
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleStatus
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrenceStatus

import javax.inject.Inject
import javax.inject.Singleton

import com.dialcadev.dialcash.BuildConfig

@Singleton
class BackupValidator @Inject constructor() {
    companion object {
        private const val EXPECTED_FORMAT = "dialcash-backup"
        private val CURRENT_BACKUP_VERSION = BuildConfig.BACKUP_VERSION
    }

    fun validate(backup: BackupBundleDto) {
        validateStructure(backup)
        validateMetadata(backup)
        validateIds(backup)
        validateReferences(backup)
        validateUniqueConstraints(backup)
        validateValues(backup)
        validateEnums(backup)
        validateRequiredStrings(backup)
    }

    private fun validateStructure(backup: BackupBundleDto) {
        requirePresent(backup.metadata, "metadata")
        requirePresent(backup.preferences, "preferences")
        requirePresent(backup.database, "database")
        requirePresent(backup.metadata.counts, "metadata.counts")

        val db = backup.database

        requirePresent(db.accounts, "database.accounts")
        requirePresent(db.transactions, "database.transactions")
        requirePresent(db.incomeGroups, "database.incomeGroups")
        requirePresent(db.expenseCategories, "database.expenseCategories")
        requirePresent(db.incomeSources, "database.incomeSources")
        requirePresent(db.savingGoals, "database.savingGoals")
        requirePresent(db.goalContributions, "database.goalContributions")
        requirePresent(db.transactionTemplates, "database.transactionTemplates")
        requirePresent(db.recurringRules, "database.recurringRules")
        requirePresent(db.recurringRuleWeekdays, "database.recurringRuleWeekdays")
        requirePresent(db.recurringOccurrences, "database.recurringOccurrences")
    }

    private fun requirePresent(value: Any?, field: String) {
        require(value != null) {
            "Missing required field: '$field'"
        }
    }

    private fun validateMetadata(backup: BackupBundleDto) {
        require(backup.format == EXPECTED_FORMAT) {
            "Invalid backup format: expected '$EXPECTED_FORMAT', found '${backup.format}'"
        }
        require(backup.metadata.backupVersion == CURRENT_BACKUP_VERSION) {
            "Invalid backup version: expected $CURRENT_BACKUP_VERSION, found ${backup.metadata.backupVersion}"
        }

        val db = backup.database
        val counts = backup.metadata.counts

        checkCount("accounts", counts.accounts, db.accounts.size)
        checkCount("transactions", counts.transactions, db.transactions.size)
        checkCount("incomeGroups", counts.incomeGroups, db.incomeGroups.size)
        checkCount("expenseCategories", counts.expenseCategories, db.expenseCategories.size)
        checkCount("incomeSources", counts.incomeSources, db.incomeSources.size)
        checkCount("savingGoals", counts.savingGoals, db.savingGoals.size)
        checkCount("goalContributions", counts.goalContributions, db.goalContributions.size)
        checkCount("transactionTemplates", counts.transactionTemplates, db.transactionTemplates.size)
        checkCount("recurringRules", counts.recurringRules, db.recurringRules.size)
        checkCount("recurringRuleWeekdays", counts.recurringRuleWeekdays, db.recurringRuleWeekdays.size)
        checkCount("recurringOccurrences", counts.recurringOccurrences, db.recurringOccurrences.size)
    }

    private fun checkCount(entity: String, declared: Int, actual: Int) {
        require(declared == actual) {
            "Inconsistent count for '$entity': declared $declared, actual $actual"
        }
    }

    private fun validateIds(backup: BackupBundleDto) {
        val db = backup.database

        validateUniqueIds("Account", db.accounts) { it.id }
        validateUniqueIds("Transaction", db.transactions) { it.id }
        validateUniqueIds("IncomeGroup", db.incomeGroups) { it.id }
        validateUniqueIds("ExpenseCategory", db.expenseCategories) { it.id }
        validateUniqueIds("IncomeSource", db.incomeSources) { it.id }
        validateUniqueIds("SavingGoal", db.savingGoals) { it.id }
        validateUniqueIds("GoalContribution", db.goalContributions) { it.id }
        validateUniqueIds("TransactionTemplate", db.transactionTemplates) { it.id }
        validateUniqueIds("RecurringRule", db.recurringRules) { it.id }
        validateUniqueIds("RecurringOccurrence", db.recurringOccurrences) { it.id }

        db.recurringRuleWeekdays.forEach {
            require(it.recurringRuleId > 0) {
                "RecurringRuleWeekday contains an invalid recurringRuleId: ${it.recurringRuleId}"
            }
        }
    }

    private fun <T> validateUniqueIds(
        entity: String,
        items: List<T>,
        idSelector: (T) -> Int
    ) {
        val ids = items.map(idSelector)

        require(ids.all { it > 0 }) {
            "$entity contains invalid IDs: ${ids.filter { it <= 0 }}"
        }
        require(ids.size == ids.toSet().size) {
            "$entity contains duplicate IDs: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}"
        }
    }

    private fun validateReferences(backup: BackupBundleDto) {
        val db = backup.database

        val accountIds = db.accounts.map { it.id }.toSet()
        val transactionIds = db.transactions.map { it.id }.toSet()
        val incomeGroupIds = db.incomeGroups.map { it.id }.toSet()
        val expenseCategoryIds = db.expenseCategories.map { it.id }.toSet()
        val incomeSourceIds = db.incomeSources.map { it.id }.toSet()
        val savingGoalIds = db.savingGoals.map { it.id }.toSet()
        val templateIds = db.transactionTemplates.map { it.id }.toSet()
        val recurringRuleIds = db.recurringRules.map { it.id }.toSet()

        db.transactions.forEach { transaction ->
            requireReference(
                "Transaction ${transaction.id}",
                "accountId",
                transaction.accountId,
                accountIds
            )

            requireOptionalReference(
                "Transaction ${transaction.id}",
                "relatedIncomeId",
                transaction.relatedIncomeId,
                incomeGroupIds
            )

            requireOptionalReference(
                "Transaction ${transaction.id}",
                "transferAccountId",
                transaction.transferAccountId,
                accountIds
            )

            requireOptionalReference(
                "Transaction ${transaction.id}",
                "expenseCategoryId",
                transaction.expenseCategoryId,
                expenseCategoryIds
            )

            requireOptionalReference(
                "Transaction ${transaction.id}",
                "incomeSourceId",
                transaction.incomeSourceId,
                incomeSourceIds
            )

            requireOptionalReference(
                "Transaction ${transaction.id}",
                "templateId",
                transaction.templateId,
                templateIds
            )
        }

        db.goalContributions.forEach { contribution ->
            requireReference(
                "GoalContribution ${contribution.id}",
                "goalId",
                contribution.goalId,
                savingGoalIds
            )

            requireOptionalReference(
                "GoalContribution ${contribution.id}",
                "transactionId",
                contribution.transactionId,
                transactionIds
            )
        }

        db.transactionTemplates.forEach { template ->
            requireOptionalReference(
                "TransactionTemplate ${template.id}",
                "accountId",
                template.accountId,
                accountIds
            )

            requireOptionalReference(
                "TransactionTemplate ${template.id}",
                "transferAccountId",
                template.transferAccountId,
                accountIds
            )

            requireOptionalReference(
                "TransactionTemplate ${template.id}",
                "expenseCategoryId",
                template.expenseCategoryId,
                expenseCategoryIds
            )

            requireOptionalReference(
                "TransactionTemplate ${template.id}",
                "incomeSourceId",
                template.incomeSourceId,
                incomeSourceIds
            )
        }

        db.recurringRules.forEach { rule ->
            requireReference(
                "RecurringRule ${rule.id}",
                "templateId",
                rule.templateId,
                templateIds
            )
        }

        db.recurringRuleWeekdays.forEach { weekday ->
            requireReference(
                "RecurringRuleWeekday",
                "recurringRuleId",
                weekday.recurringRuleId,
                recurringRuleIds
            )
        }

        db.recurringOccurrences.forEach { occurrence ->
            requireReference(
                "RecurringOccurrence ${occurrence.id}",
                "recurringRuleId",
                occurrence.recurringRuleId,
                recurringRuleIds
            )

            requireOptionalReference(
                "RecurringOccurrence ${occurrence.id}",
                "accountId",
                occurrence.accountId,
                accountIds
            )

            requireOptionalReference(
                "RecurringOccurrence ${occurrence.id}",
                "transferAccountId",
                occurrence.transferAccountId,
                accountIds
            )

            requireOptionalReference(
                "RecurringOccurrence ${occurrence.id}",
                "expenseCategoryId",
                occurrence.expenseCategoryId,
                expenseCategoryIds
            )

            requireOptionalReference(
                "RecurringOccurrence ${occurrence.id}",
                "incomeSourceId",
                occurrence.incomeSourceId,
                incomeSourceIds
            )

            requireOptionalReference(
                "RecurringOccurrence ${occurrence.id}",
                "transactionId",
                occurrence.transactionId,
                transactionIds
            )
        }
    }

    private fun validateEnums(backup: BackupBundleDto) {
        val db = backup.database

        val transactionTypes = TransactionType.entries.map { it.code }.toSet()
        val iconTypes = IconType.entries.map { it.code }.toSet()
        val goalStatuses = SavingGoalStatus.entries.map { it.code }.toSet()
        val contributionTypes = GoalContributionType.entries.map { it.code }.toSet()
        val frequencies = RecurrencyFrequency.entries.map { it.code }.toSet()
        val monthDayPolicies = MonthDayPolicy.entries.map { it.code }.toSet()
        val ruleStatuses = RecurringRuleStatus.entries.map { it.code }.toSet()
        val occurrenceStatuses = RecurringOccurrenceStatus.entries.map { it.code }.toSet()

        db.transactions.forEach {
            requireEnumCode(
                "Transaction ${it.id}",
                "type",
                it.type,
                transactionTypes
            )
        }

        db.expenseCategories.forEach {
            requireEnumCode(
                "ExpenseCategory ${it.id}",
                "iconType",
                it.iconType,
                iconTypes
            )
        }

        db.incomeSources.forEach {
            requireEnumCode(
                "IncomeSource ${it.id}",
                "iconType",
                it.iconType,
                iconTypes
            )
        }

        db.savingGoals.forEach {
            requireEnumCode(
                "SavingGoal ${it.id}",
                "iconType",
                it.iconType,
                iconTypes
            )

            requireEnumCode(
                "SavingGoal ${it.id}",
                "status",
                it.status,
                goalStatuses
            )
        }

        db.goalContributions.forEach {
            requireEnumCode(
                "GoalContribution ${it.id}",
                "type",
                it.type,
                contributionTypes
            )
        }

        db.transactionTemplates.forEach {
            requireEnumCode(
                "TransactionTemplate ${it.id}",
                "type",
                it.type,
                transactionTypes
            )
        }

        db.recurringRules.forEach {
            requireEnumCode(
                "RecurringRule ${it.id}",
                "frequency",
                it.frequency,
                frequencies
            )

            requireEnumCode(
                "RecurringRule ${it.id}",
                "monthDayPolicy",
                it.monthDayPolicy,
                monthDayPolicies
            )

            requireEnumCode(
                "RecurringRule ${it.id}",
                "status",
                it.status,
                ruleStatuses
            )
        }

        db.recurringOccurrences.forEach {
            requireEnumCode(
                "RecurringOccurrence ${it.id}",
                "type",
                it.type,
                transactionTypes
            )

            requireEnumCode(
                "RecurringOccurrence ${it.id}",
                "status",
                it.status,
                occurrenceStatuses
            )
        }
    }

    private fun requireEnumCode(
        entity: String,
        field: String,
        value: String,
        validCodes: Set<String>
    ) {
        require(value in validCodes) {
            "$entity contains an invalid code in '$field': '$value'"
        }
    }

    private fun validateRequiredStrings(backup: BackupBundleDto) {
        val db = backup.database

        db.accounts.forEach {
            requireNotBlank("Account ${it.id}", "name", it.name)
            requireNotBlank("Account ${it.id}", "type", it.type)
        }

        db.incomeGroups.forEach {
            requireNotBlank("IncomeGroup ${it.id}", "name", it.name)
        }

        db.expenseCategories.forEach {
            requireNotBlank("ExpenseCategory ${it.id}", "name", it.name)
            requireNotBlank("ExpenseCategory ${it.id}", "iconValue", it.iconValue)
        }

        db.incomeSources.forEach {
            requireNotBlank("IncomeSource ${it.id}", "name", it.name)
            requireNotBlank("IncomeSource ${it.id}", "iconValue", it.iconValue)
        }

        db.savingGoals.forEach {
            requireNotBlank("SavingGoal ${it.id}", "name", it.name)
            requireNotBlank("SavingGoal ${it.id}", "iconValue", it.iconValue)
        }

        db.transactionTemplates.forEach {
            requireNotBlank("TransactionTemplate ${it.id}", "name", it.name)
        }

        db.recurringOccurrences.forEach {
            requireNotBlank("RecurringOccurrence ${it.id}", "name", it.name)
        }
    }

    private fun requireNotBlank(
        entity: String,
        field: String,
        value: String
    ) {
        require(value.isNotBlank()) {
            "$entity contains an empty required field: '$field'"
        }
    }

    private fun requireReference(
        entity: String,
        field: String,
        value: Int,
        validIds: Set<Int>
    ) {
        require(value in validIds) {
            "$entity contains an invalid reference in '$field': $value"
        }
    }

    private fun requireOptionalReference(
        entity: String,
        field: String,
        value: Int?,
        validIds: Set<Int>
    ) {
        if (value != null) {
            requireReference(entity, field, value, validIds)
        }
    }

    private fun validateUniqueConstraints(backup: BackupBundleDto) {
        val db = backup.database

        val weekdays = db.recurringRuleWeekdays.map {
            it.recurringRuleId to it.weekday
        }

        require(weekdays.size == weekdays.toSet().size) {
            "Duplicate RecurringRuleWeekday entries found for the same recurringRuleId and weekday combination."
        }

        val occurrenceTransactionIds = db.recurringOccurrences
            .mapNotNull { it.transactionId }

        require(
            occurrenceTransactionIds.size ==
                    occurrenceTransactionIds.toSet().size
        ) {
            "A recurring transaction occurrence references the same transaction more than once."
        }

        val systemKeys = db.expenseCategories
            .mapNotNull { it.systemKey }

        require(systemKeys.size == systemKeys.toSet().size) {
            "Duplicate systemKey values found in ExpenseCategories."
        }

        db.expenseCategories.forEach { category ->
            require(category.isSystem == (category.systemKey != null)) {
                "ExpenseCategory ${category.id} has an inconsistent system configuration: " +
                        "isSystem=${category.isSystem}, systemKey=${category.systemKey}"
            }
        }
    }

    private fun validateValues(backup: BackupBundleDto) {
        val db = backup.database

        db.accounts.forEach {
            require(it.balance.isFinite()) {
                "Account ${it.id} has an invalid balance: ${it.balance}"
            }
        }

        db.transactions.forEach {
            require(it.amount.isFinite()) {
                "Transaction ${it.id} has an invalid amount: ${it.amount}"
            }
        }

        db.incomeGroups.forEach {
            require(it.amount.isFinite()) {
                "IncomeGroup ${it.id} has an invalid amount: ${it.amount}"
            }
        }

        db.savingGoals.forEach {
            require(it.targetAmount.isFinite()) {
                "SavingGoal ${it.id} has an invalid targetAmount: ${it.targetAmount}"
            }
        }

        db.goalContributions.forEach {
            require(it.amount.isFinite()) {
                "GoalContribution ${it.id} has an invalid amount: ${it.amount}"
            }
        }

        db.transactionTemplates.forEach {
            require(it.defaultAmount.isFinite()) {
                "TransactionTemplate ${it.id} has an invalid defaultAmount: ${it.defaultAmount}"
            }
        }

        db.recurringOccurrences.forEach {
            require(it.amount.isFinite()) {
                "RecurringOccurrence ${it.id} has an invalid amount: ${it.amount}"
            }
        }

        db.recurringRuleWeekdays.forEach {
            require(it.weekday in 1..7) {
                "RecurringRuleWeekday contains an invalid weekday: ${it.weekday}"
            }
        }
    }
}