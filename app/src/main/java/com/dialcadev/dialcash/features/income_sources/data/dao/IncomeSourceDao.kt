package com.dialcadev.dialcash.features.income_sources.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeSourceDao {

    @Insert
    suspend fun insert(source: IncomeSource): Long

    @Update
    suspend fun update(source: IncomeSource): Int

    @Delete
    suspend fun delete(source: IncomeSource): Int

    @Query("""
        SELECT * FROM income_sources
        WHERE is_archived = 0
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAllActive(): Flow<List<IncomeSource>>

    @Query("""
        SELECT * FROM income_sources
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getAll(): Flow<List<IncomeSource>>

    @Query("""
        SELECT * FROM income_sources
        WHERE id = :sourceId
        LIMIT 1
    """)
    suspend fun getById(sourceId: Int): IncomeSource?

    @Query("""
        UPDATE income_sources
        SET is_archived = 1
        WHERE id = :sourceId
    """)
    suspend fun archive(sourceId: Int): Int

    @Query("""
        UPDATE income_sources
        SET is_archived = 0
        WHERE id = :sourceId
    """)
    suspend fun unarchive(sourceId: Int): Int
}
