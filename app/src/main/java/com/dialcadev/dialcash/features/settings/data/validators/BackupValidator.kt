package com.dialcadev.dialcash.features.settings.data.validators

import com.dialcadev.dialcash.features.settings.data.models.backup.BackupBundleDto

class BackupValidator {
    companion object {
        private const val EXPECTED_FORMAT = "dialcash-backup"
        private const val CURRENT_BACKUP_VERSION = 2
    }

    fun validate(backup: BackupBundleDto) {
        validateMetadata(backup)
        validateIds(backup)
        validateReferences(backup)
        validateUniqueConstraints(backup)
        validateValues(backup)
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