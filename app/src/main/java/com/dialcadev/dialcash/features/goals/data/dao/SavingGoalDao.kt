package com.dialcadev.dialcash.features.goals.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoal
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingGoalDao {

    @Insert
    suspend fun insert(goal: SavingGoal): Long

    @Update
    suspend fun update(goal: SavingGoal): Int

    @Delete
    suspend fun delete(goal: SavingGoal): Int

    @Query("""
        SELECT * FROM saving_goals
        ORDER BY created_at DESC
    """)
    fun getAll(): Flow<List<SavingGoal>>

    @Query("""
        SELECT * FROM saving_goals
        WHERE status = :status
        ORDER BY created_at DESC
    """)
    fun getByStatus(status: SavingGoalStatus): Flow<List<SavingGoal>>

    @Query("""
        SELECT * FROM saving_goals
        WHERE id = :goalId
        LIMIT 1
    """)
    suspend fun getById(goalId: Int): SavingGoal?
}
