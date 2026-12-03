
package com.dialcadev.dialcash.features.voice.domain.usecases

import com.dialcadev.dialcash.features.transactions.domain.usecases.AddExpenseUseCase
import com.dialcadev.dialcash.features.transactions.domain.usecases.AddIncomeUseCase
import com.dialcadev.dialcash.features.transactions.domain.usecases.MakeTransferUseCase
import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import javax.inject.Inject

class ExecuteConfirmedVoiceCommandUseCase @Inject constructor(
    private val addExpenseUseCase: AddExpenseUseCase,
    private val addIncomeUseCase: AddIncomeUseCase,
    private val makeTransferUseCase: MakeTransferUseCase
) {

    suspend operator fun invoke(
        command: ResolvedTransactionCommand
    ): Result<Unit> {
        val amount = command.amount.toDouble()

        if (!amount.isFinite() || amount <= 0.0) return Result.failure(IllegalArgumentException())

        return when (command) {
            is ResolvedTransactionCommand.CreateExpense -> {
                addExpenseUseCase(
                    accountId = command.accountId,
                    amount = amount,
                    description = command.description,
                    date = command.dateMillis,
                    relatedIncomeId = command.relatedIncomeId
                )
            }

            is ResolvedTransactionCommand.CreateIncome -> {
                addIncomeUseCase(
                    accountId = command.accountId,
                    amount = amount,
                    description = command.description,
                    date = command.dateMillis
                )
            }

            is ResolvedTransactionCommand.CreateTransfer -> {
                makeTransferUseCase(
                    fromAccountId = command.fromAccountId,
                    toAccountId = command.toAccountId,
                    amount = amount,
                    description = command.description,
                    date = command.dateMillis
                )
            }
        }
    }
}
