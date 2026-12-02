package com.dialcadev.dialcash.features.voice.domain.nlu

data class NluResult(
    val intent: CommandIntent,
    val entities: ExtractedEntities,
    val ambiguities: List<NluAmbiguity> = emptyList(),
    val modelVersion: String
)