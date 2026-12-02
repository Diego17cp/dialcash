package com.dialcadev.dialcash.features.voice.domain.resolution

import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult

interface TransactionEntitiesResolver {
    suspend operator fun invoke(
        result: NluResult
    ): ResolvedNluResult
}