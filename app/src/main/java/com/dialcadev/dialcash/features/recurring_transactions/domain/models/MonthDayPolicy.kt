package com.dialcadev.dialcash.features.recurring_transactions.domain.models

enum class MonthDayPolicy(val code: String) {
    LAST_DAY("last_day"),
    SKIP("skip");

    companion object {
        fun fromCode(code: String): MonthDayPolicy {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid MonthDayPolicy code: $code")
        }
    }
}