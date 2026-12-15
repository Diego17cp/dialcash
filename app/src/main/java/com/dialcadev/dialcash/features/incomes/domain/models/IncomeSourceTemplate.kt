package com.dialcadev.dialcash.features.incomes.domain.models

import com.dialcadev.dialcash.core.models.IconType

data class IncomeSourceTemplate(
    val key: String,
    val name: String,
    val iconType: IconType,
    val iconValue: String,
    val color: String? = null,
)