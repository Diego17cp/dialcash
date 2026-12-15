package com.dialcadev.dialcash.features.goals.domain.repositories

import com.dialcadev.dialcash.features.goals.domain.models.SavingGoal
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus
import kotlinx.coroutines.flow.Flow

interface SavingGoalRepository {

    suspend fun insertGoal(goal: SavingGoal): Long

    suspend fun updateGoal(goal: SavingGoal): Int

    suspend fun deleteGoal(goal: SavingGoal): Int

    fun getAllGoals(): Flow<List<SavingGoal>>

    fun getGoalsByStatus(status: SavingGoalStatus): Flow<List<SavingGoal>>

    suspend fun getGoalById(goalId: Int): SavingGoal?
}
