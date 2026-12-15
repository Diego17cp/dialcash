package com.dialcadev.dialcash.features.goals.domain.repositories

import com.dialcadev.dialcash.features.goals.domain.models.GoalContribution
import kotlinx.coroutines.flow.Flow

interface GoalContributionRepository {

    suspend fun insertContribution(contribution: GoalContribution): Long

    suspend fun updateContribution(contribution: GoalContribution): Int

    suspend fun deleteContribution(contribution: GoalContribution): Int

    suspend fun getContributionById(contributionId: Int): GoalContribution?

    fun getContributionsByGoalId(goalId: Int): Flow<List<GoalContribution>>
}
