package com.dialcadev.dialcash.features.goals.data.repositories

import com.dialcadev.dialcash.features.goals.data.dao.SavingGoalDao
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoal
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus
import com.dialcadev.dialcash.features.goals.domain.repositories.SavingGoalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SavingGoalRepositoryImpl @Inject constructor(
    private val savingGoalDao: SavingGoalDao
) : SavingGoalRepository {

    override suspend fun insertGoal(goal: SavingGoal): Long =
        savingGoalDao.insert(goal)

    override suspend fun updateGoal(goal: SavingGoal): Int =
        savingGoalDao.update(goal)

    override suspend fun deleteGoal(goal: SavingGoal): Int =
        savingGoalDao.delete(goal)

    override fun getAllGoals(): Flow<List<SavingGoal>> =
        savingGoalDao.getAll()

    override fun getGoalsByStatus(status: SavingGoalStatus): Flow<List<SavingGoal>> =
        savingGoalDao.getByStatus(status)

    override suspend fun getGoalById(goalId: Int): SavingGoal? =
        savingGoalDao.getById(goalId)
}
