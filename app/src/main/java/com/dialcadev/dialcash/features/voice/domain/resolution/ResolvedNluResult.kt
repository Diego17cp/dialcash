package com.dialcadev.dialcash.features.voice.domain.resolution

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.voice.domain.nlu.CommandIntent
import com.dialcadev.dialcash.features.voice.domain.nlu.NluAmbiguity

data class ResolvedTransactionEntities(
    val account: EntityResolution<Account>? = null,
    val sourceAccount: EntityResolution<Account>? = null,
    val destinationAccount: EntityResolution<Account>? = null,
    val incomeGroup: EntityResolution<IncomeGroup>? = null
)

data class ResolvedNluResult(
    val intent: CommandIntent,
    val entities: ResolvedTransactionEntities,
    val ambiguities: List<NluAmbiguity>,
    val modelVersion: String
)