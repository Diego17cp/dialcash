package com.dialcadev.dialcash.features.voice.domain.engines

sealed interface SpeechRecognitionEvent {
    data class PartialResult(val text: String) : SpeechRecognitionEvent
    
    data class FinalResult(val text: String) : SpeechRecognitionEvent
    
    data class Error(val error: SpeechError) : SpeechRecognitionEvent
}