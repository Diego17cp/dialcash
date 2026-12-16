package com.dialcadev.dialcash.features.goals.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.goals.domain.models.GoalContribution
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalContributionDao {

    @Insert
    suspend fun insert(contribution: GoalContribution): Long

    @Update
    suspend fun update(contribution: GoalContribution): Int

    @Delete
    suspend fun delete(contribution: GoalContribution): Int

    @Query(
        """
        SELECT * FROM goal_contributions
        WHERE id = :contributionId
        LIMIT 1
    """
    )
    suspend fun getById(contributionId: Int): GoalContribution?

    @Query(
        """
        SELECT * FROM goal_contributions
        WHERE goal_id = :goalId
        ORDER BY date DESC, id DESC
    """
    )
    fun getByGoalId(goalId: Int): Flow<List<GoalContribution>>

    @Query("SELECT * FROM goal_contributions ORDER BY id ASC")
    fun getAll(): Flow<List<GoalContribution>>
}
