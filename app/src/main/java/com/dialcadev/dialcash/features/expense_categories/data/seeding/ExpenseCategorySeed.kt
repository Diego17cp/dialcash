package com.dialcadev.dialcash.features.expense_categories.data.seeding

import com.dialcadev.dialcash.core.models.IconType

data class ExpenseCategorySeed(
    val key: String,
    val name: String,
    val iconType: IconType,
    val iconValue: String,
    val color: String? = null,
)