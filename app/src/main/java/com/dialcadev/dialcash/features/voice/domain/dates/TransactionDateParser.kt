package com.dialcadev.dialcash.features.voice.domain.dates

import java.text.Normalizer
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

class TransactionDateParser {

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE.withResolverStyle(ResolverStyle.STRICT)

    private val dayFirstFormatter = DateTimeFormatter
        .ofPattern("d/M/uuuu", Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)

    private val monthFirstFormatter = DateTimeFormatter
        .ofPattern("M/d/uuuu", Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)

    fun parse(
        dateText: String,
        localeTag: String,
        referenceTimeMillis: Long,
        timeZoneId: String
    ): DateResolution {

        if (dateText.isBlank()) return clarification(dateText, DateClarificationReason.EMPTY_DATE)

        val locale = Locale.forLanguageTag(localeTag)

        if (locale.language !in SUPPORTED_LANGUAGES) return clarification(dateText, DateClarificationReason.UNSUPPORTED_LANGUAGE)
        
        val zone = try {
            ZoneId.of(timeZoneId)
        } catch (_: DateTimeException) {
            return clarification(
                dateText,
                DateClarificationReason.INVALID_TIME_ZONE
            )
        }

        val referenceDate = Instant
            .ofEpochMilli(referenceTimeMillis)
            .atZone(zone)
            .toLocalDate()

        val normalizedText = normalize(dateText)

        val relativeDate = resolveRelativeDate(
            normalizedText,
            locale.language,
            referenceDate
        )

        if (relativeDate != null) return resolved(relativeDate, zone)

        val absoluteDate = resolveAbsoluteDate(
            normalizedText,
            locale
        )

        return when (absoluteDate) {
            is AbsoluteDateResult.Resolved -> resolved(absoluteDate.date, zone)
            AbsoluteDateResult.Invalid -> clarification(dateText, DateClarificationReason.INVALID_DATE)
            AbsoluteDateResult.Unsupported -> clarification(dateText, DateClarificationReason.UNSUPPORTED_FORMAT)
        }
    }

    private fun resolveRelativeDate(
        text: String,
        language: String,
        referenceDate: LocalDate
    ): LocalDate? {

        return when (language) {
            "es" -> when (text) {
                "hoy" -> referenceDate
                "ayer" -> referenceDate.minusDays(1)
                "anteayer", "antes de ayer" -> referenceDate.minusDays(2)
                "manana" -> referenceDate.plusDays(1)
                else -> null
            }
            "en" -> when (text) {
                "today" -> referenceDate
                "yesterday" -> referenceDate.minusDays(1)
                "day before yesterday" -> referenceDate.minusDays(2)
                "tomorrow" -> referenceDate.plusDays(1)
                else -> null
            }
            else -> null
        }
    }

    private fun resolveAbsoluteDate(
        text: String,
        locale: Locale
    ): AbsoluteDateResult {
        if (ISO_DATE_REGEX.matches(text)) {
            return try {
                AbsoluteDateResult.Resolved(
                    LocalDate.parse(text, isoFormatter)
                )
            } catch (_: DateTimeParseException) {
                AbsoluteDateResult.Invalid
            }
        }
        if (NUMERIC_DATE_REGEX.matches(text)) {
            val formatter = when {
                locale.language == "es" -> dayFirstFormatter
                locale.language == "en" &&
                        locale.country.equals("US", ignoreCase = true) ->
                    monthFirstFormatter
                else -> dayFirstFormatter
            }
            return try {
                AbsoluteDateResult.Resolved(
                    LocalDate.parse(text, formatter)
                )
            } catch (_: DateTimeParseException) {
                AbsoluteDateResult.Invalid
            }
        }
        return AbsoluteDateResult.Unsupported
    }

    private fun normalize(text: String): String {
        return Normalizer
            .normalize(text, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase(Locale.ROOT)
            .trim()
            .replace("\\s+".toRegex(), " ")
    }

    private fun resolved(
        date: LocalDate,
        zone: ZoneId
    ) = DateResolution.Resolved(
        epochMillis = date
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
    )

    private fun clarification(
        originalText: String,
        reason: DateClarificationReason
    ) = DateResolution.NeedsClarification(
        originalText = originalText,
        reason = reason
    )

    private sealed interface AbsoluteDateResult {
        data class Resolved(val date: LocalDate) : AbsoluteDateResult
        data object Invalid : AbsoluteDateResult
        data object Unsupported : AbsoluteDateResult
    }

    private companion object {
        val SUPPORTED_LANGUAGES = setOf("es", "en")

        val ISO_DATE_REGEX = Regex("\\d{4}-\\d{2}-\\d{2}")
        val NUMERIC_DATE_REGEX = Regex("\\d{1,2}/\\d{1,2}/\\d{4}")
    }
}
