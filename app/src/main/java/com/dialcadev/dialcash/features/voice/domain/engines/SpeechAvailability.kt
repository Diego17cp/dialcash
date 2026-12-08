package com.dialcadev.dialcash.features.voice.domain.engines

sealed interface SpeechAvailability {
    data object Available : SpeechAvailability
    data object UnsupportedApi : SpeechAvailability
    data object PermissionRequired : SpeechAvailability
    data object OnDeviceServiceUnavailable : SpeechAvailability
}