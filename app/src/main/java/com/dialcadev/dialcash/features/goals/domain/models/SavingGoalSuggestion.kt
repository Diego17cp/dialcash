package com.dialcadev.dialcash.features.goals.domain.models

import com.dialcadev.dialcash.core.models.IconType

data class SavingGoalSuggestion(
    val key: String,
    val name: String,
    val iconType: IconType,
    val iconValue: String,
    val color: String? = null,
)