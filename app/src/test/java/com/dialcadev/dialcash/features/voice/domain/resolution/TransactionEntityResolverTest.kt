package com.dialcadev.dialcash.features.voice.domain.resolution

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.voice.domain.nlu.CommandIntent
import com.dialcadev.dialcash.features.voice.domain.nlu.ExtractedEntities
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionEntityResolverTest {

    private val resolver = TransactionEntityResolver()

    private val accounts = listOf(
        Account(
            id = 1,
            name = "BCP",
            type = "main",
            balance = 1500.0
        ),
        Account(
            id = 2,
            name = "Interbank",
            type = "savings",
            balance = 800.0
        )
    )

    private val incomeGroups = listOf(
        IncomeGroup(
            id = 10,
            name = "Sueldo",
            amount = 1300.0
        )
    )

    @Test
    fun `resolves account by normalized name`() {
        val result = resolver.resolve(
            result = nluResult(
                entities = ExtractedEntities(
                    account = "  bcp "
                )
            ),
            accounts = accounts,
            incomeGroups = emptyList()
        )

        val resolution = result.entities.account

        assertTrue(resolution is EntityResolution.Matched)
        assertEquals(
            1,
            (resolution as EntityResolution.Matched).value.id
        )
    }

    @Test
    fun `resolves account ignoring accents and case`() {
        val account = Account(
            id = 3,
            name = "Cuenta Débito",
            type = "savings",
            balance = 500.0
        )

        val result = resolver.resolve(
            result = nluResult(
                entities = ExtractedEntities(
                    account = "cuenta debito"
                )
            ),
            accounts = listOf(account),
            incomeGroups = emptyList()
        )

        assertEquals(
            account,
            (result.entities.account as EntityResolution.Matched).value
        )
    }

    @Test
    fun `returns not found for unknown account`() {
        val result = resolver.resolve(
            result = nluResult(
                entities = ExtractedEntities(
                    account = "BBVA"
                )
            ),
            accounts = accounts,
            incomeGroups = emptyList()
        )

        assertEquals(
            EntityResolution.NotFound<Account>("BBVA"),
            result.entities.account
        )
    }

    @Test
    fun `returns ambiguous when multiple accounts match`() {
        val duplicatedAccounts = listOf(
            Account(id = 1, name = "BCP", type = "main"),
            Account(id = 2, name = "BCP", type = "savings")
        )

        val result = resolver.resolve(
            result = nluResult(
                entities = ExtractedEntities(
                    account = "BCP"
                )
            ),
            accounts = duplicatedAccounts,
            incomeGroups = emptyList()
        )

        val resolution = result.entities.account

        assertTrue(resolution is EntityResolution.Ambiguous)
        assertEquals(
            2,
            (resolution as EntityResolution.Ambiguous).candidates.size
        )
    }

    @Test
    fun `resolves transfer source and destination independently`() {
        val result = resolver.resolve(
            result = nluResult(
                intent = CommandIntent.CREATE_TRANSFER,
                entities = ExtractedEntities(
                    sourceAccount = "BCP",
                    destinationAccount = "Interbank"
                )
            ),
            accounts = accounts,
            incomeGroups = emptyList()
        )

        assertEquals(
            1,
            (result.entities.sourceAccount as EntityResolution.Matched).value.id
        )

        assertEquals(
            2,
            (result.entities.destinationAccount as EntityResolution.Matched).value.id
        )

        assertNull(result.entities.account)
    }

    @Test
    fun `resolves income group`() {
        val result = resolver.resolve(
            result = nluResult(
                intent = CommandIntent.CREATE_EXPENSE,
                entities = ExtractedEntities(
                    incomeGroup = "sueldo"
                )
            ),
            accounts = emptyList(),
            incomeGroups = incomeGroups
        )

        assertEquals(
            10,
            (result.entities.incomeGroup as EntityResolution.Matched).value.id
        )
    }

    @Test
    fun `keeps missing references as null`() {
        val result = resolver.resolve(
            result = nluResult(),
            accounts = emptyList(),
            incomeGroups = emptyList()
        )

        assertNull(result.entities.account)
        assertNull(result.entities.sourceAccount)
        assertNull(result.entities.destinationAccount)
        assertNull(result.entities.incomeGroup)
    }

    private fun nluResult(
        intent: CommandIntent = CommandIntent.CREATE_EXPENSE,
        entities: ExtractedEntities = ExtractedEntities()
    ) = NluResult(
        intent = intent,
        entities = entities,
        modelVersion = "fake"
    )
}