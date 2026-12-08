
package com.dialcadev.dialcash.features.voice.data.speech

import com.dialcadev.dialcash.features.voice.domain.engines.SpeechAvailability
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechAvailabilityPolicyTest {

    @Test
    fun `returns unsupported when Android version is below 31`() {
        val result = SpeechAvailabilityPolicy.evaluate(
            sdkInt = 30,
            hasAudioPermission = true,
            onDeviceAvailable = true
        )

        assertEquals(
            SpeechAvailability.UnsupportedApi,
            result
        )
    }

    @Test
    fun `returns permission required when microphone permission is missing`() {
        val result = SpeechAvailabilityPolicy.evaluate(
            sdkInt = 31,
            hasAudioPermission = false,
            onDeviceAvailable = true
        )

        assertEquals(
            SpeechAvailability.PermissionRequired,
            result
        )
    }

    @Test
    fun `returns unavailable when on-device service is missing`() {
        val result = SpeechAvailabilityPolicy.evaluate(
            sdkInt = 31,
            hasAudioPermission = true,
            onDeviceAvailable = false
        )

        assertEquals(
            SpeechAvailability.OnDeviceServiceUnavailable,
            result
        )
    }

    @Test
    fun `returns available when all requirements are satisfied`() {
        val result = SpeechAvailabilityPolicy.evaluate(
            sdkInt = 31,
            hasAudioPermission = true,
            onDeviceAvailable = true
        )

        assertEquals(
            SpeechAvailability.Available,
            result
        )
    }

    @Test
    fun `unsupported API takes precedence over missing permission`() {
        val result = SpeechAvailabilityPolicy.evaluate(
            sdkInt = 24,
            hasAudioPermission = false,
            onDeviceAvailable = false
        )

        assertEquals(
            SpeechAvailability.UnsupportedApi,
            result
        )
    }
}
