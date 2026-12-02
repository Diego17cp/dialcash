package com.dialcadev.dialcash.features.voice.domain.validation

import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField

sealed interface CommandValidationResult {
    data class Ready(
        val command: ResolvedTransactionCommand
    ) : CommandValidationResult

    data class NeedsClarification(
        val fields: Set<EntityField>,
        val reasons: List<String>
    ) : CommandValidationResult

    data class Invalid(
        val reason: String
    ) : CommandValidationResult
}