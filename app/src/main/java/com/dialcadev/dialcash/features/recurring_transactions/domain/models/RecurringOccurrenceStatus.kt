package com.dialcadev.dialcash.features.recurring_transactions.domain.models

enum class RecurringOccurrenceStatus(val code: String) {
    PENDING("pending"),
    CONFIRMED("confirmed"),
    SKIPPED("skipped");

    companion object {
        fun fromCode(code: String): RecurringOccurrenceStatus {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid RecurringOccurrenceStatus code: $code")
        }
    }
}