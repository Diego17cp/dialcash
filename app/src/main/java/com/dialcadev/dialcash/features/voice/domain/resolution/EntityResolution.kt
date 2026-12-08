package com.dialcadev.dialcash.features.voice.domain.resolution

sealed interface EntityResolution<out T> {
    data class Matched<T>(val value: T) : EntityResolution<T>
    data class NotFound<T>(val reference: String) : EntityResolution<Nothing>
    data class Ambiguous<T>(val reference: String, val candidates: List<T>) : EntityResolution<T>
}