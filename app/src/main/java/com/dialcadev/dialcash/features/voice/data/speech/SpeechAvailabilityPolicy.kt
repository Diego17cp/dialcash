package com.dialcadev.dialcash.features.voice.data.speech

import com.dialcadev.dialcash.features.voice.domain.engines.SpeechAvailability

internal object SpeechAvailabilityPolicy {
    fun evaluate(
        sdkInt: Int,
        hasAudioPermission: Boolean,
        onDeviceAvailable: Boolean
    ): SpeechAvailability {
        return when {
            sdkInt < 31 -> SpeechAvailability.UnsupportedApi
            !hasAudioPermission -> SpeechAvailability.PermissionRequired
            !onDeviceAvailable -> SpeechAvailability.OnDeviceServiceUnavailable
            else -> SpeechAvailability.Available
        }
    }
}