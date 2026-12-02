package com.dialcadev.dialcash.features.voice.domain.pipeline

import com.dialcadev.dialcash.features.voice.domain.commands.ResolvedTransactionCommand
import com.dialcadev.dialcash.features.voice.domain.dates.DateClarificationReason
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField

sealed interface VoiceCommandInterpretation {

    data class Ready(
        val command: ResolvedTransactionCommand
    ) : VoiceCommandInterpretation

    data class NeedsClarification(
        val fields: Set<EntityField>,
        val dateReason: DateClarificationReason? = null,
        val reasons: List<String> = emptyList()
    ) : VoiceCommandInterpretation

    data class Invalid(
        val reason: String
    ) : VoiceCommandInterpretation
}