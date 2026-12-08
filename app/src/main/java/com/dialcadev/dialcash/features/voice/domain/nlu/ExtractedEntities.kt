package com.dialcadev.dialcash.features.voice.domain.nlu

data class ExtractedEntities(
    val amount: String? = null,
    val description: String? = null,
    val date: String? = null,
    val account: String? = null,
    val sourceAccount: String? = null,
    val destinationAccount: String? = null,
    val incomeGroup: String? = null,
)