package com.dialcadev.dialcash.features.voice.domain.pipeline

data class VoiceCommandRequest(
    val transcript: String,
    val localeTag: String,
    val referenceTimeMillis: Long,
    val timeZoneId: String
)