package com.dialcadev.dialcash.features.recurring_transactions.domain.models

enum class RecurrencyFrequency(val code: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    companion object {
        fun fromCode(code: String): RecurrencyFrequency {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid RecurrencyFrequency code: $code")
        }
    }
}