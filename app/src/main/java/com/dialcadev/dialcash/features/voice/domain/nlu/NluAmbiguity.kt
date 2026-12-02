package com.dialcadev.dialcash.features.voice.domain.nlu

enum class EntityField {
    AMOUNT,
    DESCRIPTION,
    DATE,
    ACCOUNT,
    SOURCE_ACCOUNT,
    DESTINATION_ACCOUNT,
    INCOME_GROUP
}

data class NluAmbiguity(
    val field: EntityField,
    val reason: String
)