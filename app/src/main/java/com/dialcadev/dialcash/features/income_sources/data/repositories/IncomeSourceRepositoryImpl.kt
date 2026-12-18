package com.dialcadev.dialcash.features.income_sources.data.repositories

import com.dialcadev.dialcash.features.income_sources.data.dao.IncomeSourceDao
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import com.dialcadev.dialcash.features.income_sources.domain.repositories.IncomeSourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IncomeSourceRepositoryImpl @Inject constructor(
    private val incomeSourceDao: IncomeSourceDao
) : IncomeSourceRepository {

    override suspend fun insertSource(source: IncomeSource): Long =
        incomeSourceDao.insert(source)

    override suspend fun updateSource(source: IncomeSource): Int =
        incomeSourceDao.update(source)

    override suspend fun deleteSource(source: IncomeSource): Int =
        incomeSourceDao.delete(source)

    override fun getAllActiveSources(): Flow<List<IncomeSource>> =
        incomeSourceDao.getAllActive()

    override fun getAllSources(): Flow<List<IncomeSource>> =
        incomeSourceDao.getAll()

    override suspend fun getSourceById(sourceId: Int): IncomeSource? =
        incomeSourceDao.getById(sourceId)

    override suspend fun archiveSource(sourceId: Int): Int =
        incomeSourceDao.archive(sourceId)

    override suspend fun unarchiveSource(sourceId: Int): Int =
        incomeSourceDao.unarchive(sourceId)
}
