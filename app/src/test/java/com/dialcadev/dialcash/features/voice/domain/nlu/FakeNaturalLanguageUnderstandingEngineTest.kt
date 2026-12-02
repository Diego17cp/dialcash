
package com.dialcadev.dialcash.features.voice.domain.nlu

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeNaturalLanguageUnderstandingEngineTest {

    @Test
    fun `returns configured result for matching transcript`() = runTest {
        val expected = NluResult(
            intent = CommandIntent.CREATE_EXPENSE,
            entities = ExtractedEntities(
                amount = "25",
                description = "almuerzo"
            ),
            modelVersion = "fake"
        )

        val engine = FakeNaturalLanguageUnderstandingEngine(
            responses = mapOf(
                "gasté 25 soles en almuerzo" to expected
            )
        )

        val result = engine.understand(
            request("Gasté 25 soles en almuerzo")
        )

        assertEquals(expected, result)
    }

    @Test
    fun `normalizes transcript before matching`() = runTest {
        val expected = NluResult(
            intent = CommandIntent.CREATE_INCOME,
            entities = ExtractedEntities(
                amount = "1300",
                description = "sueldo"
            ),
            modelVersion = "fake"
        )

        val engine = FakeNaturalLanguageUnderstandingEngine(
            responses = mapOf(
                "recibí 1300 soles de sueldo" to expected
            )
        )

        val result = engine.understand(
            request("  RECIBÍ   1300 SOLES DE SUELDO  ")
        )

        assertEquals(expected, result)
    }

    @Test
    fun `returns unknown for unconfigured transcript`() = runTest {
        val engine = FakeNaturalLanguageUnderstandingEngine()

        val result = engine.understand(
            request("Hola, ¿cómo estás?")
        )

        assertEquals(CommandIntent.UNKNOWN, result.intent)
        assertEquals(ExtractedEntities(), result.entities)
        assertEquals("fake", result.modelVersion)
    }

    @Test
    fun `records received requests`() = runTest {
        val engine = FakeNaturalLanguageUnderstandingEngine()
        val request = request("Texto de prueba")

        engine.understand(request)

        assertEquals(1, engine.receivedRequests.size)
        assertEquals(request, engine.receivedRequests.first())
    }

    private fun request(transcript: String) = NluRequest(
        transcript = transcript,
        localeTag = "es-PE",
        referenceTimeMillis = 1_764_600_000_000L,
        timeZoneId = "America/Lima"
    )
}
