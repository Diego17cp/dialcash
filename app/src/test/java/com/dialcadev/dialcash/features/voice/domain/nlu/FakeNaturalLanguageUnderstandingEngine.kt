
package com.dialcadev.dialcash.features.voice.domain.nlu

import java.util.Locale

class FakeNaturalLanguageUnderstandingEngine(
    responses: Map<String, NluResult> = emptyMap(),
    private val defaultResult: NluResult = NluResult(
        intent = CommandIntent.UNKNOWN,
        entities = ExtractedEntities(),
        modelVersion = "fake"
    )
) : NaturalLanguageUnderstandingEngine {

    private val normalizedResponses = responses.mapKeys { (transcript, _) ->
        normalize(transcript)
    }

    val receivedRequests = mutableListOf<NluRequest>()

    override suspend fun understand(request: NluRequest): NluResult {
        receivedRequests.add(request)

        val normalizedTranscript = normalize(request.transcript)

        return normalizedResponses[normalizedTranscript]
            ?: defaultResult
    }

    private fun normalize(transcript: String): String {
        return transcript
            .trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), " ")
    }
}
