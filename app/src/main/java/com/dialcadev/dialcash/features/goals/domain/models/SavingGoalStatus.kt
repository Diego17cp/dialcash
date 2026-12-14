package com.dialcadev.dialcash.features.goals.domain.models

enum class SavingGoalStatus(val code: String) {
    ACTIVE("active"),
    PAUSED("paused"),
    CANCELLED("cancelled");

    companion object {
        fun fromCode(code: String): SavingGoalStatus {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid SavingGoalStatus code: $code")
        }
    }
}