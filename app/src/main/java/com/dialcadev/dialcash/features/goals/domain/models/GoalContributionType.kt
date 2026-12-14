package com.dialcadev.dialcash.features.goals.domain.models

enum class GoalContributionType(val code: String) {
    CONTRIBUTION("contribution"),
    WITHDRAWAL("withdrawal");

    companion object {
        fun fromCode(code: String): GoalContributionType {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Invalid GoalContributionType code: $code")
        }
    }
}