package com.dialcadev.dialcash.features.voice.domain.resolution

import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

class TransactionEntityResolver @Inject constructor() {

    fun resolve(
        result: NluResult,
        accounts: List<Account>,
        incomeGroups: List<IncomeGroup>
    ): ResolvedNluResult {
        val entities = result.entities
        return ResolvedNluResult(
            intent = result.intent,
            ambiguities = result.ambiguities,
            modelVersion = result.modelVersion,
            entities = ResolvedTransactionEntities(
                account = resolveReference(
                    entities.account,
                    accounts,
                    Account::name
                ),
                sourceAccount = resolveReference(
                    entities.sourceAccount,
                    accounts,
                    Account::name
                ),
                destinationAccount = resolveReference(
                    entities.destinationAccount,
                    accounts,
                    Account::name
                ),
                incomeGroup = resolveReference(
                    entities.incomeGroup,
                    incomeGroups,
                    IncomeGroup::name
                )
            )
        )
    }
    private fun <T> resolveReference(
        reference: String?,
        candidates: List<T>,
        nameSelector: (T) -> String
    ): EntityResolution<T>? {
        if (reference == null) return null
        val normalizedReference = normalize(reference)
        if (normalizedReference.isBlank()) return EntityResolution.NotFound<T>(reference)
        val matches = candidates.filter { candidate ->
            normalize(nameSelector(candidate)) == normalizedReference
        }
        return when (matches.size) {
            0 -> EntityResolution.NotFound<T>(reference)
            1 -> EntityResolution.Matched(matches.first())
            else -> EntityResolution.Ambiguous(
                reference = reference,
                candidates = matches
            )
        }
    }
    private fun normalize(value: String): String {
        val withoutAccents = Normalizer.normalize(
            value,
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")

        return withoutAccents
            .lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }
}