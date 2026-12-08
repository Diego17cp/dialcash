
package com.dialcadev.dialcash.features.voice.domain.usecases

import com.dialcadev.dialcash.features.transactions.domain.usecases.AddExpenseUseCase
import com.dialcadev.dialcash.features.transactions.domain.usecases.AddIncomeUseCase
import com.dialcadev.dialcash.features.transactions.domain.usecases.MakeTransferUseCase
import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class ExecuteConfirmedVoiceCommandUseCaseTest {

    private lateinit var addExpenseUseCase: AddExpenseUseCase
    private lateinit var addIncomeUseCase: AddIncomeUseCase
    private lateinit var makeTransferUseCase: MakeTransferUseCase

    private lateinit var useCase: ExecuteConfirmedVoiceCommandUseCase

    @Before
    fun setUp() {
        addExpenseUseCase = mockk()
        addIncomeUseCase = mockk()
        makeTransferUseCase = mockk()

        useCase = ExecuteConfirmedVoiceCommandUseCase(
            addExpenseUseCase = addExpenseUseCase,
            addIncomeUseCase = addIncomeUseCase,
            makeTransferUseCase = makeTransferUseCase
        )
    }

    @Test
    fun `execute expense delegates all command fields`() = runTest {
        val command = ResolvedTransactionCommand.CreateExpense(
            accountId = 1,
            amount = BigDecimal("25.50"),
            description = "Lunch",
            dateMillis = 1_700_000_000_000L,
            relatedIncomeId = 7
        )

        coEvery {
            addExpenseUseCase(
                accountId = 1,
                amount = 25.50,
                description = "Lunch",
                date = 1_700_000_000_000L,
                relatedIncomeId = 7
            )
        } returns Result.success(Unit)

        val result = useCase(command)

        assertTrue(result.isSuccess)

        coVerify(exactly = 1) {
            addExpenseUseCase(
                accountId = 1,
                amount = 25.50,
                description = "Lunch",
                date = 1_700_000_000_000L,
                relatedIncomeId = 7
            )
        }

        coVerify(exactly = 0) { addIncomeUseCase(any(), any(), any(), any()) }
        coVerify(exactly = 0) { makeTransferUseCase(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `execute income delegates all command fields`() = runTest {
        val command = ResolvedTransactionCommand.CreateIncome(
            accountId = 2,
            amount = BigDecimal("1500.75"),
            description = "Salary",
            dateMillis = 1_700_000_000_000L
        )

        coEvery {
            addIncomeUseCase(
                accountId = 2,
                amount = 1500.75,
                description = "Salary",
                date = 1_700_000_000_000L
            )
        } returns Result.success(Unit)

        val result = useCase(command)

        assertTrue(result.isSuccess)

        coVerify(exactly = 1) {
            addIncomeUseCase(
                accountId = 2,
                amount = 1500.75,
                description = "Salary",
                date = 1_700_000_000_000L
            )
        }

        coVerify(exactly = 0) { addExpenseUseCase(any(), any(), any(), any(), any()) }
        coVerify(exactly = 0) { makeTransferUseCase(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `execute transfer delegates all command fields`() = runTest {
        val command = ResolvedTransactionCommand.CreateTransfer(
            fromAccountId = 1,
            toAccountId = 2,
            amount = BigDecimal("300.25"),
            description = "Moving savings",
            dateMillis = 1_700_000_000_000L
        )

        coEvery {
            makeTransferUseCase(
                fromAccountId = 1,
                toAccountId = 2,
                amount = 300.25,
                description = "Moving savings",
                date = 1_700_000_000_000L
            )
        } returns Result.success(Unit)

        val result = useCase(command)

        assertTrue(result.isSuccess)

        coVerify(exactly = 1) {
            makeTransferUseCase(
                fromAccountId = 1,
                toAccountId = 2,
                amount = 300.25,
                description = "Moving savings",
                date = 1_700_000_000_000L
            )
        }

        coVerify(exactly = 0) { addExpenseUseCase(any(), any(), any(), any(), any()) }
        coVerify(exactly = 0) { addIncomeUseCase(any(), any(), any(), any()) }
    }

    @Test
    fun `execute expense preserves null optional fields`() = runTest {
        val command = ResolvedTransactionCommand.CreateExpense(
            accountId = 1,
            amount = BigDecimal("10.00"),
            description = "Coffee"
        )

        coEvery {
            addExpenseUseCase(
                accountId = 1,
                amount = 10.0,
                description = "Coffee",
                date = null,
                relatedIncomeId = null
            )
        } returns Result.success(Unit)

        val result = useCase(command)

        assertTrue(result.isSuccess)

        coVerify(exactly = 1) {
            addExpenseUseCase(
                accountId = 1,
                amount = 10.0,
                description = "Coffee",
                date = null,
                relatedIncomeId = null
            )
        }
    }

    @Test
    fun `execute rejects amount that converts to infinity`() = runTest {
        val command = ResolvedTransactionCommand.CreateExpense(
            accountId = 1,
            amount = BigDecimal("1E+10000"),
            description = "Invalid amount"
        )

        val result = useCase(command)

        assertTrue(result.isFailure)

        coVerify(exactly = 0) {
            addExpenseUseCase(any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `execute rejects positive amount that converts to zero`() = runTest {
        val command = ResolvedTransactionCommand.CreateIncome(
            accountId = 1,
            amount = BigDecimal("1E-10000"),
            description = "Tiny amount"
        )

        val result = useCase(command)

        assertTrue(result.isFailure)

        coVerify(exactly = 0) {
            addIncomeUseCase(any(), any(), any(), any())
        }
    }

    @Test
    fun `execute propagates financial use case failure`() = runTest {
        val expectedException = IllegalStateException("Database error")

        val command = ResolvedTransactionCommand.CreateIncome(
            accountId = 1,
            amount = BigDecimal("100.00"),
            description = "Salary"
        )

        coEvery {
            addIncomeUseCase(
                accountId = 1,
                amount = 100.0,
                description = "Salary",
                date = null
            )
        } returns Result.failure(expectedException)

        val result = useCase(command)

        assertTrue(result.isFailure)
        assertSame(expectedException, result.exceptionOrNull())
    }
}
