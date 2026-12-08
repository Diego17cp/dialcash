
package com.dialcadev.dialcash.features.voice.domain.usecases

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import com.dialcadev.dialcash.features.voice.domain.dates.DateResolution
import com.dialcadev.dialcash.features.voice.domain.dates.TransactionDateParser
import com.dialcadev.dialcash.features.voice.domain.nlu.CommandIntent
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField
import com.dialcadev.dialcash.features.voice.domain.nlu.ExtractedEntities
import com.dialcadev.dialcash.features.voice.domain.nlu.NaturalLanguageUnderstandingEngine
import com.dialcadev.dialcash.features.voice.domain.nlu.NluAmbiguity
import com.dialcadev.dialcash.features.voice.domain.nlu.NluRequest
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import com.dialcadev.dialcash.features.voice.domain.pipeline.VoiceCommandInterpretation
import com.dialcadev.dialcash.features.voice.domain.pipeline.VoiceCommandRequest
import com.dialcadev.dialcash.features.voice.domain.resolution.EntityResolution
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedNluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedTransactionEntities
import com.dialcadev.dialcash.features.voice.domain.resolution.TransactionEntitiesResolver
import com.dialcadev.dialcash.features.voice.domain.validation.TransactionCommandValidator
import com.dialcadev.dialcash.features.voice.domain.dates.DateClarificationReason
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class InterpretVoiceCommandUseCaseTest {

    private lateinit var nlu: FakeNluEngine
    private lateinit var resolver: FakeEntityResolver
    private lateinit var useCase: InterpretVoiceCommandUseCase

    private val zoneId = "America/Lima"
    private val zone = ZoneId.of(zoneId)

    private val referenceDate = LocalDate.of(2026, 12, 2)

    private val referenceTimeMillis = referenceDate
        .atTime(15, 30)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    private val mainAccount = Account(
        id = 1,
        name = "BCP",
        type = "main",
        balance = 1000.0
    )

    private val secondaryAccount = Account(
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
        nlu = FakeNluEngine()
        resolver = FakeEntityResolver()

        useCase = InterpretVoiceCommandUseCase(
            nluEngine = nlu,
            resolveTransactionEntities = resolver,
            dateParser = TransactionDateParser(),
            commandValidator = TransactionCommandValidator()
        )
    }

    private fun request(
        transcript: String = "Spend 25 soles",
        localeTag: String = "en-US"
    ) = VoiceCommandRequest(
        transcript = transcript,
        localeTag = localeTag,
        referenceTimeMillis = referenceTimeMillis,
        timeZoneId = zoneId
    )

    private fun nluResult(
        intent: CommandIntent = CommandIntent.CREATE_EXPENSE,
        entities: ExtractedEntities = ExtractedEntities(
            amount = "25.50",
            description = "Lunch",
            account = "BCP"
        ),
        ambiguities: List<NluAmbiguity> = emptyList(),
        modelVersion: String = "test"
    ) = NluResult(
        intent = intent,
        entities = entities,
        ambiguities = ambiguities,
        modelVersion = modelVersion
    )

    private fun resolvedResult(
        result: NluResult,
        entities: ResolvedTransactionEntities = ResolvedTransactionEntities(
            account = EntityResolution.Matched(mainAccount)
        )
    ) = ResolvedNluResult(
        intent = result.intent,
        entities = entities,
        ambiguities = result.ambiguities,
        modelVersion = result.modelVersion
    )

    @Test
    fun `returns ready expense command`() = runBlocking {
        val nluResult = nluResult()

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(request())

        assertTrue(result is VoiceCommandInterpretation.Ready)

        val command = (result as VoiceCommandInterpretation.Ready).command

        assertTrue(command is ResolvedTransactionCommand.CreateExpense)

        command as ResolvedTransactionCommand.CreateExpense

        assertEquals(1, command.accountId)
        assertEquals("25.50", command.amount.toPlainString())
        assertEquals("Lunch", command.description)
        assertEquals(null, command.dateMillis)
        assertEquals(null, command.relatedIncomeId)
    }

    @Test
    fun `returns ready income command`() = runBlocking {
        val nluResult = nluResult(
            intent = CommandIntent.CREATE_INCOME,
            entities = ExtractedEntities(
                amount = "500",
                description = "Salary",
                account = "BCP"
            )
        )

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(request())

        assertTrue(result is VoiceCommandInterpretation.Ready)

        val command = (result as VoiceCommandInterpretation.Ready).command

        assertTrue(command is ResolvedTransactionCommand.CreateIncome)

        command as ResolvedTransactionCommand.CreateIncome

        assertEquals(1, command.accountId)
        assertEquals("500", command.amount.toPlainString())
        assertEquals("Salary", command.description)
    }

    @Test
    fun `returns ready transfer command`() = runBlocking {
        val nluResult = nluResult(
            intent = CommandIntent.CREATE_TRANSFER,
            entities = ExtractedEntities(
                amount = "100",
                description = "Savings",
                sourceAccount = "BCP",
                destinationAccount = "Interbank"
            )
        )

        nlu.result = nluResult
        resolver.result = resolvedResult(
            nluResult,
            ResolvedTransactionEntities(
                sourceAccount = EntityResolution.Matched(mainAccount),
                destinationAccount = EntityResolution.Matched(secondaryAccount)
            )
        )

        val result = useCase(request())

        assertTrue(result is VoiceCommandInterpretation.Ready)

        val command = (result as VoiceCommandInterpretation.Ready).command

        assertTrue(command is ResolvedTransactionCommand.CreateTransfer)

        command as ResolvedTransactionCommand.CreateTransfer

        assertEquals(1, command.fromAccountId)
        assertEquals(2, command.toAccountId)
        assertEquals("100", command.amount.toPlainString())
    }

    @Test
    fun `resolves date using request language`() = runBlocking {
        val nluResult = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                description = "Lunch",
                account = "BCP",
                date = "yesterday"
            )
        )

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(
            request(
                transcript = "Spend 25 soles yesterday",
                localeTag = "en-US"
            )
        )

        assertTrue(result is VoiceCommandInterpretation.Ready)

        val command = (result as VoiceCommandInterpretation.Ready).command

        assertEquals(
            referenceDate.minusDays(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli(),
            command.dateMillis
        )

        assertEquals("en-US", nlu.receivedRequest?.localeTag)
    }

    @Test
    fun `returns clarification for unsupported date expression`() = runBlocking {
        val nluResult = nluResult(
            entities = ExtractedEntities(
                amount = "25",
                description = "Lunch",
                account = "BCP",
                date = "next Monday"
            )
        )

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(
            request(
                transcript = "Spend 25 soles next Monday",
                localeTag = "en-US"
            )
        )

        assertTrue(result is VoiceCommandInterpretation.NeedsClarification)

        result as VoiceCommandInterpretation.NeedsClarification

        assertTrue(EntityField.DATE in result.fields)
        assertEquals(
            DateClarificationReason.UNSUPPORTED_FORMAT,
            result.dateReason
        )
    }

    @Test
    fun `does not require date when user did not mention one`() = runBlocking {
        val nluResult = nluResult()

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(request())

        assertTrue(result is VoiceCommandInterpretation.Ready)

        val command = (result as VoiceCommandInterpretation.Ready).command

        assertEquals(null, command.dateMillis)
    }

    @Test
    fun `returns invalid for empty transcript`() = runBlocking {
        val result = useCase(request(transcript = "   "))

        assertTrue(result is VoiceCommandInterpretation.Invalid)
        assertEquals(0, nlu.calls)
        assertEquals(0, resolver.calls)
    }

    @Test
    fun `returns invalid for unknown intent`() = runBlocking {
        val nluResult = nluResult(
            intent = CommandIntent.UNKNOWN,
            entities = ExtractedEntities()
        )

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        val result = useCase(request())

        assertTrue(result is VoiceCommandInterpretation.Invalid)
    }

    @Test
    fun `forwards voice locale to NLU`() = runBlocking {
        val nluResult = nluResult()

        nlu.result = nluResult
        resolver.result = resolvedResult(nluResult)

        useCase(
            request(
                transcript = "Gasté 25 soles",
                localeTag = "es-PE"
            )
        )

        assertEquals("es-PE", nlu.receivedRequest?.localeTag)
    }

    private class FakeNluEngine : NaturalLanguageUnderstandingEngine {

        var result = NluResult(
            intent = CommandIntent.UNKNOWN,
            entities = ExtractedEntities(),
            modelVersion = "fake"
        )

        var receivedRequest: NluRequest? = null
        var calls = 0

        override suspend fun understand(
            request: NluRequest
        ): NluResult {
            calls++
            receivedRequest = request
            return result
        }
    }

    private class FakeEntityResolver : TransactionEntitiesResolver {

        lateinit var result: ResolvedNluResult
        var calls = 0

        override suspend fun invoke(
            result: NluResult
        ): ResolvedNluResult {
            calls++
            return this.result
        }
    }
}
