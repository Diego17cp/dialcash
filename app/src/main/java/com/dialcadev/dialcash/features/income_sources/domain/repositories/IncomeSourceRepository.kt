package com.dialcadev.dialcash.features.income_sources.domain.repositories

import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import kotlinx.coroutines.flow.Flow

interface IncomeSourceRepository {

    suspend fun insertSource(source: IncomeSource): Long

    suspend fun updateSource(source: IncomeSource): Int

    suspend fun deleteSource(source: IncomeSource): Int

    fun getAllActiveSources(): Flow<List<IncomeSource>>

    fun getAllSources(): Flow<List<IncomeSource>>

    suspend fun getSourceById(sourceId: Int): IncomeSource?

    suspend fun archiveSource(sourceId: Int): Int

    suspend fun unarchiveSource(sourceId: Int): Int
}
