package com.dialcadev.dialcash.features.voice.domain.validation

import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import com.dialcadev.dialcash.features.voice.domain.nlu.CommandIntent
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.EntityResolution
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedNluResult
import java.math.BigDecimal
import javax.inject.Inject

class TransactionCommandValidator @Inject constructor() {

    fun validate(
        nluResult: NluResult,
        resolvedResult: ResolvedNluResult,
        resolvedDateMillis: Long? = null
    ): CommandValidationResult {
        if (resolvedResult.intent != nluResult.intent) {
            return CommandValidationResult.Invalid(
                "The resolved result does not match the original intent."
            )
        }

        if (resolvedResult.modelVersion != nluResult.modelVersion) {
            return CommandValidationResult.Invalid(
                "The resolved result belongs to a different NLU model version."
            )
        }

        if (nluResult.intent == CommandIntent.UNKNOWN) {
            return CommandValidationResult.Invalid(
                "The detected transaction type is not supported."
            )
        }

        val clarificationFields = mutableSetOf<EntityField>()
        val clarificationReasons = mutableListOf<String>()

        nluResult.ambiguities.forEach { ambiguity ->
            clarificationFields += ambiguity.field
            clarificationReasons += ambiguity.reason
        }

        val entities = nluResult.entities

        if (entities.date != null && resolvedDateMillis == null) {
            clarificationFields += EntityField.DATE
            clarificationReasons += "The specified date has not been resolved."
        }

        val amount = entities.amount
            ?.trim()
            ?.let { value ->
                runCatching { BigDecimal(value) }.getOrNull()
            }

        if (amount == null) {
            clarificationFields += EntityField.AMOUNT
            clarificationReasons += "A valid amount is required."
        } else if (amount <= BigDecimal.ZERO) {
            return CommandValidationResult.Invalid(
                "Amount must be greater than zero."
            )
        }

        val description = entities.description
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (description == null) {
            clarificationFields += EntityField.DESCRIPTION
            clarificationReasons += "A description is required."
        }

        fun <T> resolveRequired(
            resolution: EntityResolution<T>?,
            field: EntityField,
            label: String
        ): T? {
            return when (resolution) {
                is EntityResolution.Matched -> resolution.value

                is EntityResolution.NotFound<*> -> {
                    clarificationFields += field
                    clarificationReasons += "$label '${resolution.reference}' was not found."
                    null
                }

                is EntityResolution.Ambiguous -> {
                    clarificationFields += field
                    clarificationReasons += "$label '${resolution.reference}' matches multiple entries."
                    null
                }

                null -> {
                    clarificationFields += field
                    clarificationReasons += "$label is required."
                    null
                }
            }
        }

        val parsedAmount = amount
        val validDescription = description

        when (nluResult.intent) {
            CommandIntent.CREATE_EXPENSE -> {
                val account = resolveRequired(
                    resolvedResult.entities.account,
                    EntityField.ACCOUNT,
                    "Account"
                )

                val incomeGroupResolution = resolvedResult.entities.incomeGroup

                val incomeGroupId = when (incomeGroupResolution) {
                    null -> null

                    is EntityResolution.Matched -> incomeGroupResolution.value.id

                    is EntityResolution.NotFound<*> -> {
                        clarificationFields += EntityField.INCOME_GROUP
                        clarificationReasons +=
                            "Income group '${incomeGroupResolution.reference}' was not found."
                        null
                    }

                    is EntityResolution.Ambiguous -> {
                        clarificationFields += EntityField.INCOME_GROUP
                        clarificationReasons +=
                            "Income group '${incomeGroupResolution.reference}' matches multiple entries."
                        null
                    }
                }

                if (clarificationFields.isNotEmpty()) {
                    return CommandValidationResult.NeedsClarification(
                        fields = clarificationFields,
                        reasons = clarificationReasons
                    )
                }

                return CommandValidationResult.Ready(
                    ResolvedTransactionCommand.CreateExpense(
                        accountId = requireNotNull(account).id,
                        amount = requireNotNull(parsedAmount),
                        description = requireNotNull(validDescription),
                        dateMillis = resolvedDateMillis,
                        relatedIncomeId = incomeGroupId
                    )
                )
            }

            CommandIntent.CREATE_INCOME -> {
                val account = resolveRequired(
                    resolvedResult.entities.account,
                    EntityField.ACCOUNT,
                    "Account"
                )

                if (clarificationFields.isNotEmpty()) {
                    return CommandValidationResult.NeedsClarification(
                        fields = clarificationFields,
                        reasons = clarificationReasons
                    )
                }

                return CommandValidationResult.Ready(
                    ResolvedTransactionCommand.CreateIncome(
                        accountId = requireNotNull(account).id,
                        amount = requireNotNull(parsedAmount),
                        description = requireNotNull(validDescription),
                        dateMillis = resolvedDateMillis
                    )
                )
            }

            CommandIntent.CREATE_TRANSFER -> {
                val sourceAccount = resolveRequired(
                    resolvedResult.entities.sourceAccount,
                    EntityField.SOURCE_ACCOUNT,
                    "Source account"
                )

                val destinationAccount = resolveRequired(
                    resolvedResult.entities.destinationAccount,
                    EntityField.DESTINATION_ACCOUNT,
                    "Destination account"
                )

                if (
                    sourceAccount != null &&
                    destinationAccount != null &&
                    sourceAccount.id == destinationAccount.id
                ) {
                    return CommandValidationResult.Invalid(
                        "Source and destination accounts must be different."
                    )
                }

                if (clarificationFields.isNotEmpty()) {
                    return CommandValidationResult.NeedsClarification(
                        fields = clarificationFields,
                        reasons = clarificationReasons
                    )
                }

                return CommandValidationResult.Ready(
                    ResolvedTransactionCommand.CreateTransfer(
                        fromAccountId = requireNotNull(sourceAccount).id,
                        toAccountId = requireNotNull(destinationAccount).id,
                        amount = requireNotNull(parsedAmount),
                        description = requireNotNull(validDescription),
                        dateMillis = resolvedDateMillis
                    )
                )
            }

            CommandIntent.UNKNOWN -> {
                return CommandValidationResult.Invalid(
                    "The detected transaction type is not supported."
                )
            }
        }

    }
}