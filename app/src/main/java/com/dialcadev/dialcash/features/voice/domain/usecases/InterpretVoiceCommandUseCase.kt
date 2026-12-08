package com.dialcadev.dialcash.features.voice.domain.usecases

import com.dialcadev.dialcash.features.voice.domain.dates.DateResolution
import com.dialcadev.dialcash.features.voice.domain.dates.TransactionDateParser
import com.dialcadev.dialcash.features.voice.domain.nlu.NaturalLanguageUnderstandingEngine
import com.dialcadev.dialcash.features.voice.domain.nlu.NluRequest
import com.dialcadev.dialcash.features.voice.domain.resolution.TransactionEntitiesResolver
import com.dialcadev.dialcash.features.voice.domain.validation.CommandValidationResult
import com.dialcadev.dialcash.features.voice.domain.validation.TransactionCommandValidator
import com.dialcadev.dialcash.features.voice.domain.nlu.EntityField
import com.dialcadev.dialcash.features.voice.domain.pipeline.VoiceCommandInterpretation
import com.dialcadev.dialcash.features.voice.domain.pipeline.VoiceCommandRequest
import javax.inject.Inject

class InterpretVoiceCommandUseCase @Inject constructor(
    private val nluEngine: NaturalLanguageUnderstandingEngine,
    private val resolveTransactionEntities: TransactionEntitiesResolver,
    private val dateParser: TransactionDateParser,
    private val commandValidator: TransactionCommandValidator
) {

    suspend operator fun invoke(
        request: VoiceCommandRequest
    ): VoiceCommandInterpretation {
        if (request.transcript.isBlank()) return VoiceCommandInterpretation.Invalid(reason = "EMPTY_TRANSCRIPT")
        
        val nluRequest = NluRequest(
            transcript = request.transcript,
            localeTag = request.localeTag,
            referenceTimeMillis = request.referenceTimeMillis,
            timeZoneId = request.timeZoneId
        )
        val nluResult = nluEngine.understand(nluRequest)
        val resolvedResult = resolveTransactionEntities(nluResult)
        val dateMillis = nluResult.entities.date?.let { dateText ->
            when (
                val dateResult = dateParser.parse(
                    dateText = dateText,
                    localeTag = request.localeTag,
                    referenceTimeMillis = request.referenceTimeMillis,
                    timeZoneId = request.timeZoneId
                )
            ) {
                is DateResolution.Resolved -> dateResult.epochMillis
                is DateResolution.NeedsClarification ->
                    return VoiceCommandInterpretation.NeedsClarification(
                        fields = setOf(EntityField.DATE),
                        dateReason = dateResult.reason
                    )
            }
        }

        return when (
            val validation = commandValidator.validate(
                nluResult = nluResult,
                resolvedResult = resolvedResult,
                resolvedDateMillis = dateMillis
            )
        ) {
            is CommandValidationResult.Ready ->
                VoiceCommandInterpretation.Ready(
                    command = validation.command
                )
            is CommandValidationResult.NeedsClarification ->
                VoiceCommandInterpretation.NeedsClarification(
                    fields = validation.fields,
                    reasons = validation.reasons
                )
            is CommandValidationResult.Invalid ->
                VoiceCommandInterpretation.Invalid(
                    reason = validation.reason
                )
        }
    }
}