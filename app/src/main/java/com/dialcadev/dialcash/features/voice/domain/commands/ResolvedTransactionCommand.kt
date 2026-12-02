package com.dialcadev.dialcash.features.voice.domain.commands

import java.math.BigDecimal

sealed interface ResolvedTransactionCommand {
    val amount: BigDecimal
    val description: String
    val dateMillis: Long?

    data class CreateExpense(
        val accountId: Int,
        override val amount: BigDecimal,
        override val description: String,
        override val dateMillis: Long? = null,
        val relatedIncomeId: Int? = null
    ) : ResolvedTransactionCommand

    data class CreateIncome(
        val accountId: Int,
        override val amount: BigDecimal,
        override val description: String,
        override val dateMillis: Long? = null
    ) : ResolvedTransactionCommand

    data class CreateTransfer(
        val fromAccountId: Int,
        val toAccountId: Int,
        override val amount: BigDecimal,
        override val description: String,
        override val dateMillis: Long? = null
    ) : ResolvedTransactionCommand
}