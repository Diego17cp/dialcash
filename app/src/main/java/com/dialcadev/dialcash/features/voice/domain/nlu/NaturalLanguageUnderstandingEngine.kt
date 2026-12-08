package com.dialcadev.dialcash.features.voice.domain.nlu

interface NaturalLanguageUnderstandingEngine {
    suspend fun understand(request: NluRequest): NluResult
}