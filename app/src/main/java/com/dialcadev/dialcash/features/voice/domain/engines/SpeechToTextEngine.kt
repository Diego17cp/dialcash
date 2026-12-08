package com.dialcadev.dialcash.features.voice.domain.engines

import kotlinx.coroutines.flow.Flow
import java.util.Locale

interface SpeechToTextEngine {
    fun availability(): SpeechAvailability
    
    fun listen(locale: Locale = Locale.getDefault()): Flow<SpeechRecognitionEvent>
}