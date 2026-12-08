package com.dialcadev.dialcash.features.voice.domain.dates


sealed interface DateResolution {
    data class Resolved(val epochMillis: Long) : DateResolution
    data class NeedsClarification(val originalText: String, val reason: DateClarificationReason) : DateResolution
}

enum class DateClarificationReason {
    EMPTY_DATE,
    INVALID_TIME_ZONE,
    UNSUPPORTED_LANGUAGE,
    UNSUPPORTED_FORMAT,
    INVALID_DATE
}