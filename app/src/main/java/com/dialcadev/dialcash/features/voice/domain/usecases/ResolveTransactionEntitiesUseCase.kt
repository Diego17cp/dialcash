package com.dialcadev.dialcash.features.voice.domain.usecases

import com.dialcadev.dialcash.features.accounts.domain.usecases.GetAllAccountsUseCase
import com.dialcadev.dialcash.features.incomegroups.domain.usecases.GetAllIncomeGroupsUseCase
import com.dialcadev.dialcash.features.voice.domain.nlu.NluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.ResolvedNluResult
import com.dialcadev.dialcash.features.voice.domain.resolution.TransactionEntityResolver
import com.dialcadev.dialcash.features.voice.domain.resolution.TransactionEntitiesResolver
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ResolveTransactionEntitiesUseCase @Inject constructor(
    private val getAllAccountsUseCase: GetAllAccountsUseCase,
    private val getAllIncomeGroupsUseCase: GetAllIncomeGroupsUseCase,
    private val entityResolver: TransactionEntityResolver
): TransactionEntitiesResolver {
    override suspend operator fun invoke(
        result: NluResult
    ): ResolvedNluResult {
        val entities = result.entities
        val needsAccounts = listOf(
            entities.account,
            entities.sourceAccount,
            entities.destinationAccount
        ).any { it != null }
        val needsIncomeGroups = entities.incomeGroup != null
        val accounts = if (needsAccounts) getAllAccountsUseCase().first() else emptyList()

        val incomeGroups = if (needsIncomeGroups) getAllIncomeGroupsUseCase().first() else emptyList()

        return entityResolver.resolve(
            result = result,
            accounts = accounts,
            incomeGroups = incomeGroups
        )
    }
}