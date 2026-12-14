package com.dialcadev.dialcash.features.recurring_transactions.domain.models

enum class RecurringRuleStatus(val code: String) {
    ACTIVE("active"),
    PAUSED("paused"),
    CANCELLED("cancelled");

    companion object {
        fun fromCode(code: String): RecurringRuleStatus {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid RecurringRuleStatus code: $code")
        }
    }
}