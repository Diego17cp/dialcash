package com.dialcadev.dialcash.features.voice.domain.engines

enum class SpeechError {
    PERMISSION_DENIED,
    RECOGNIZER_UNAVAILABLE,
    NO_MATCH,
    SPEECH_TIMEOUT,
    RECOGNIZER_BUSY,
    LANGUAGE_UNAVAILABLE,
    CLIENT_ERROR,
    UNKNOWN
}