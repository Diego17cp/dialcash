package com.dialcadev.dialcash.features.voice.domain.nlu

data class NluRequest(
    val transcript: String,
    val localeTag: String?,
    val referenceTimeMillis: Long,
    val timeZoneId: String
)