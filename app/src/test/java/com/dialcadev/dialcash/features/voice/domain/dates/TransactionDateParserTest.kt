
package com.dialcadev.dialcash.features.voice.domain.dates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class TransactionDateParserTest {

    private lateinit var parser: TransactionDateParser

    private val zoneId = "America/Lima"
    private val zone = ZoneId.of(zoneId)

    private val referenceDate = LocalDate.of(2026, 12, 2)

    private val referenceTimeMillis = referenceDate
        .atTime(15, 30)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    @Before
    fun setUp() {
        parser = TransactionDateParser()
    }

    private fun parse(
        text: String,
        localeTag: String = "es-PE",
        timeZoneId: String = zoneId,
        referenceMillis: Long = referenceTimeMillis
    ) = parser.parse(
        dateText = text,
        localeTag = localeTag,
        referenceTimeMillis = referenceMillis,
        timeZoneId = timeZoneId
    )

    private fun expectedMillis(date: LocalDate): Long {
        return date.atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun `parses Spanish today`() {
        assertEquals(
            DateResolution.Resolved(expectedMillis(referenceDate)),
            parse("hoy")
        )
    }

    @Test
    fun `parses Spanish yesterday`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.minusDays(1))
            ),
            parse("ayer")
        )
    }

    @Test
    fun `parses Spanish day before yesterday`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.minusDays(2))
            ),
            parse("anteayer")
        )
    }

    @Test
    fun `parses Spanish tomorrow with accent normalization`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.plusDays(1))
            ),
            parse("mañana")
        )
    }

    @Test
    fun `parses English today`() {
        assertEquals(
            DateResolution.Resolved(expectedMillis(referenceDate)),
            parse("today", "en-US")
        )
    }

    @Test
    fun `parses English yesterday`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.minusDays(1))
            ),
            parse("yesterday", "en-US")
        )
    }

    @Test
    fun `parses English day before yesterday`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.minusDays(2))
            ),
            parse("day before yesterday", "en-US")
        )
    }

    @Test
    fun `parses English tomorrow`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.plusDays(1))
            ),
            parse("tomorrow", "en-US")
        )
    }

    @Test
    fun `parses ISO date independently of locale`() {
        val date = LocalDate.of(2026, 11, 25)

        assertEquals(
            DateResolution.Resolved(expectedMillis(date)),
            parse("2026-11-25", "en-US")
        )
    }

    @Test
    fun `parses day first numeric date in Spanish`() {
        val date = LocalDate.of(2026, 4, 3)

        assertEquals(
            DateResolution.Resolved(expectedMillis(date)),
            parse("03/04/2026", "es-PE")
        )
    }

    @Test
    fun `parses month first numeric date in US English`() {
        val date = LocalDate.of(2026, 3, 4)

        assertEquals(
            DateResolution.Resolved(expectedMillis(date)),
            parse("03/04/2026", "en-US")
        )
    }

    @Test
    fun `normalizes casing and whitespace`() {
        assertEquals(
            DateResolution.Resolved(
                expectedMillis(referenceDate.minusDays(1))
            ),
            parse("  AYER  ")
        )
    }

    @Test
    fun `rejects invalid calendar date`() {
        val result = parse("31/02/2026")

        assertEquals(
            DateClarificationReason.INVALID_DATE,
            (result as DateResolution.NeedsClarification).reason
        )
    }

    @Test
    fun `rejects unsupported date expression`() {
        val result = parse("el lunes")

        assertEquals(
            DateClarificationReason.UNSUPPORTED_FORMAT,
            (result as DateResolution.NeedsClarification).reason
        )
    }

    @Test
    fun `rejects unsupported language`() {
        val result = parse("ontem", "pt-BR")

        assertEquals(
            DateClarificationReason.UNSUPPORTED_LANGUAGE,
            (result as DateResolution.NeedsClarification).reason
        )
    }

    @Test
    fun `rejects empty date`() {
        val result = parse("   ")

        assertEquals(
            DateClarificationReason.EMPTY_DATE,
            (result as DateResolution.NeedsClarification).reason
        )
    }

    @Test
    fun `rejects invalid timezone`() {
        val result = parse(
            text = "ayer",
            timeZoneId = "Invalid/Timezone"
        )

        assertEquals(
            DateClarificationReason.INVALID_TIME_ZONE,
            (result as DateResolution.NeedsClarification).reason
        )
    }

    @Test
    fun `uses supplied reference time`() {
        val anotherDate = LocalDate.of(2025, 1, 10)

        val anotherReferenceMillis = anotherDate
            .atTime(23, 30)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

        assertEquals(
            DateResolution.Resolved(
                expectedMillis(anotherDate.plusDays(1))
            ),
            parse(
                text = "mañana",
                referenceMillis = anotherReferenceMillis
            )
        )
    }

    @Test
    fun `rejects invalid US numeric date`() {
        val result = parse("25/11/2026", "en-US")

        assertTrue(result is DateResolution.NeedsClarification)
    }
}
