package com.dialcadev.dialcash.features.goals.data.repositories

import com.dialcadev.dialcash.features.goals.data.dao.GoalContributionDao
import com.dialcadev.dialcash.features.goals.domain.models.GoalContribution
import com.dialcadev.dialcash.features.goals.domain.repositories.GoalContributionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GoalContributionRepositoryImpl @Inject constructor(
    private val goalContributionDao: GoalContributionDao
) : GoalContributionRepository {

    override suspend fun insertContribution(
        contribution: GoalContribution
    ): Long = goalContributionDao.insert(contribution)

    override suspend fun updateContribution(
        contribution: GoalContribution
    ): Int = goalContributionDao.update(contribution)

    override suspend fun deleteContribution(
        contribution: GoalContribution
    ): Int = goalContributionDao.delete(contribution)

    override suspend fun getContributionById(
        contributionId: Int
    ): GoalContribution? = goalContributionDao.getById(contributionId)

    override fun getContributionsByGoalId(
        goalId: Int
    ): Flow<List<GoalContribution>> = goalContributionDao.getByGoalId(goalId)
}
