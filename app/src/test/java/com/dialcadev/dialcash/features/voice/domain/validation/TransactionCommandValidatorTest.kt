package com.dialcadev.dialcash.features.voice.domain.validation

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import com.dialcadev.dialcash.features.voice.domain.nlu.CommandIntent
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField
import com.dialcadev.dialcash.features.voice.domain.nlu.ExtractedEntities
import com.dialcadev.dialcash.features.voice.domain.nlu.NluAmbiguity
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.EntityResolution
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedNluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedTransactionEntities
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class TransactionCommandValidatorTest {

    private lateinit var validator: TransactionCommandValidator

    private val mainAccount = Account(
        id = 1,
        name = "BCP",
        type = "main",
        balance = 1000.0
    )

    private val savingsAccount = Account(
        id = 2,
        name = "Interbank",
        type = "savings",
        balance = 500.0
    )

    private val incomeGroup = IncomeGroup(
        id = 10,
        name = "Salary",
        amount = 1500.0
    )

    @Before
    fun setUp() {
        validator = TransactionCommandValidator()
    }

    private fun nluResult(
        intent: CommandIntent = CommandIntent.CREATE_EXPENSE,
        entities: ExtractedEntities = ExtractedEntities(
            amount = "25.50",
            description = "Lunch",
            account = "BCP"
        ),
        ambiguities: List<NluAmbiguity> = emptyList(),
        modelVersion: String = "fake"
    ) = NluResult(
        intent = intent,
        entities = entities,
        ambiguities = ambiguities,
        modelVersion = modelVersion
    )

    private fun resolvedResult(
        intent: CommandIntent = CommandIntent.CREATE_EXPENSE,
        entities: ResolvedTransactionEntities = ResolvedTransactionEntities(
            account = EntityResolution.Matched(mainAccount)
        ),
        ambiguities: List<NluAmbiguity> = emptyList(),
        modelVersion: String = "fake"
    ) = ResolvedNluResult(
        intent = intent,
        entities = entities,
        ambiguities = ambiguities,
        modelVersion = modelVersion
    )

    @Test
    fun `valid expense returns ready command`() {
        val result = validator.validate(
            nluResult(),
            resolvedResult()
        )

        assertTrue(result is CommandValidationResult.Ready)

        val command = (result as CommandValidationResult.Ready).command
        assertTrue(command is ResolvedTransactionCommand.CreateExpense)

        command as ResolvedTransactionCommand.CreateExpense
        assertEquals(1, command.accountId)
        assertEquals(BigDecimal("25.50"), command.amount)
        assertEquals("Lunch", command.description)
        assertEquals(null, command.relatedIncomeId)
    }

    @Test
    fun `valid expense resolves income group`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "40",
                description = "Groceries",
                account = "BCP",
                incomeGroup = "Salary"
            )
        )

        val resolved = resolvedResult(
            entities = ResolvedTransactionEntities(
                account = EntityResolution.Matched(mainAccount),
                incomeGroup = EntityResolution.Matched(incomeGroup)
            )
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.Ready)

        val command = (result as CommandValidationResult.Ready).command
                as ResolvedTransactionCommand.CreateExpense

        assertEquals(10, command.relatedIncomeId)
    }

    @Test
    fun `valid income returns ready command`() {
        val nlu = nluResult(
            intent = CommandIntent.CREATE_INCOME,
            entities = ExtractedEntities(
                amount = "2500",
                description = "Monthly salary",
                account = "BCP"
            )
        )

        val resolved = resolvedResult(
            intent = CommandIntent.CREATE_INCOME
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.Ready)

        val command = (result as CommandValidationResult.Ready).command
                as ResolvedTransactionCommand.CreateIncome

        assertEquals(1, command.accountId)
        assertEquals(BigDecimal("2500"), command.amount)
        assertEquals("Monthly salary", command.description)
    }

    @Test
    fun `valid transfer returns ready command`() {
        val nlu = nluResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ExtractedEntities(
                amount = "100",
                description = "Savings transfer",
                sourceAccount = "BCP",
                destinationAccount = "Interbank"
            )
        )

        val resolved = resolvedResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ResolvedTransactionEntities(
                sourceAccount = EntityResolution.Matched(mainAccount),
                destinationAccount = EntityResolution.Matched(savingsAccount)
            )
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.Ready)

        val command = (result as CommandValidationResult.Ready).command
                as ResolvedTransactionCommand.CreateTransfer

        assertEquals(1, command.fromAccountId)
        assertEquals(2, command.toAccountId)
        assertEquals(BigDecimal("100"), command.amount)
    }

    @Test
    fun `missing amount requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                description = "Lunch",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.AMOUNT)
        )
    }

    @Test
    fun `invalid amount format requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "twenty five",
                description = "Lunch",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.AMOUNT)
        )
    }

    @Test
    fun `zero amount is invalid`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "0",
                description = "Lunch",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `negative amount is invalid`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "-10",
                description = "Lunch",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `missing description requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.DESCRIPTION)
        )
    }

    @Test
    fun `blank description requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                description = "   ",
                account = "BCP"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.DESCRIPTION)
        )
    }

    @Test
    fun `missing account requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                description = "Lunch",
                account = "BCP"
            )
        )

        val resolved = resolvedResult(
            entities = ResolvedTransactionEntities()
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.ACCOUNT)
        )
    }

    @Test
    fun `unresolved account requires clarification`() {
        val resolved = resolvedResult(
            entities = ResolvedTransactionEntities(
                account = EntityResolution.NotFound<Account>("Unknown account")
            )
        )

        val result = validator.validate(nluResult(), resolved)

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.ACCOUNT)
        )
    }

    @Test
    fun `ambiguous account requires clarification`() {
        val resolved = resolvedResult(
            entities = ResolvedTransactionEntities(
                account = EntityResolution.Ambiguous(
                    reference = "BCP",
                    candidates = listOf(mainAccount, savingsAccount)
                )
            )
        )

        val result = validator.validate(nluResult(), resolved)

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.ACCOUNT)
        )
    }

    @Test
    fun `same transfer accounts are invalid`() {
        val nlu = nluResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ExtractedEntities(
                amount = "100",
                description = "Transfer",
                sourceAccount = "BCP",
                destinationAccount = "BCP"
            )
        )

        val resolved = resolvedResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ResolvedTransactionEntities(
                sourceAccount = EntityResolution.Matched(mainAccount),
                destinationAccount = EntityResolution.Matched(mainAccount)
            )
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `missing transfer source requires clarification`() {
        val nlu = nluResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ExtractedEntities(
                amount = "100",
                description = "Transfer",
                destinationAccount = "Interbank"
            )
        )

        val resolved = resolvedResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ResolvedTransactionEntities(
                destinationAccount = EntityResolution.Matched(savingsAccount)
            )
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.SOURCE_ACCOUNT)
        )
    }

    @Test
    fun `missing transfer destination requires clarification`() {
        val nlu = nluResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ExtractedEntities(
                amount = "100",
                description = "Transfer",
                sourceAccount = "BCP"
            )
        )

        val resolved = resolvedResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ResolvedTransactionEntities(
                sourceAccount = EntityResolution.Matched(mainAccount)
            )
        )

        val result = validator.validate(nlu, resolved)

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.DESTINATION_ACCOUNT)
        )
    }

    @Test
    fun `unknown intent is invalid`() {
        val result = validator.validate(
            nluResult(intent = CommandIntent.UNKNOWN),
            resolvedResult(intent = CommandIntent.UNKNOWN)
        )

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `mentioned date without resolved date requires clarification`() {
        val nlu = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                description = "Lunch",
                account = "BCP",
                date = "yesterday"
            )
        )

        val result = validator.validate(nlu, resolvedResult())

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.DATE)
        )
    }

    @Test
    fun `resolved date is included in command`() {
        val date = 1_765_000_000_000L

        val result = validator.validate(
            nluResult(),
            resolvedResult(),
            resolvedDateMillis = date
        )

        assertTrue(result is CommandValidationResult.Ready)

        val command = (result as CommandValidationResult.Ready).command
                as ResolvedTransactionCommand.CreateExpense

        assertEquals(date, command.dateMillis)
    }

    @Test
    fun `intent mismatch is invalid`() {
        val result = validator.validate(
            nluResult(intent = CommandIntent.CREATE_EXPENSE),
            resolvedResult(intent = CommandIntent.CREATE_INCOME)
        )

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `model version mismatch is invalid`() {
        val result = validator.validate(
            nluResult(modelVersion = "1.0.0"),
            resolvedResult(modelVersion = "2.0.0")
        )

        assertTrue(result is CommandValidationResult.Invalid)
    }

    @Test
    fun `nlu ambiguities require clarification`() {
        val ambiguity = NluAmbiguity(
            field = EntityField.AMOUNT,
            reason = "Multiple amounts detected."
        )

        val result = validator.validate(
            nluResult(ambiguities = listOf(ambiguity)),
            resolvedResult()
        )

        assertTrue(result is CommandValidationResult.NeedsClarification)
        assertTrue(
            (result as CommandValidationResult.NeedsClarification)
                .fields.contains(EntityField.AMOUNT)
        )
    }

    @Test
    fun `valid command does not contain unresolved fields`() {
        val result = validator.validate(
            nluResult(),
            resolvedResult()
        )

        assertTrue(result is CommandValidationResult.Ready)

        val ready = result as CommandValidationResult.Ready
        assertFalse(ready.command.description.isBlank())
        assertTrue(ready.command.amount > BigDecimal.ZERO)
    }
}
