package com.dialcadev.dialcash.features.recurring_transactions.data.repositories

import com.dialcadev.dialcash.features.recurring_transactions.data.dao.TransactionTemplateDao
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.TransactionTemplateRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionTemplateRepositoryImpl @Inject constructor(
    private val transactionTemplateDao: TransactionTemplateDao
) : TransactionTemplateRepository {

    override suspend fun insertTemplate(template: TransactionTemplate): Long =
        transactionTemplateDao.insert(template)

    override suspend fun updateTemplate(template: TransactionTemplate): Int =
        transactionTemplateDao.update(template)

    override suspend fun deleteTemplate(template: TransactionTemplate): Int =
        transactionTemplateDao.delete(template)

    override suspend fun getTemplateById(templateId: Int): TransactionTemplate? =
        transactionTemplateDao.getById(templateId)

    override fun getAllActiveTemplates(): Flow<List<TransactionTemplate>> =
        transactionTemplateDao.getAllActive()

    override fun getAllTemplates(): Flow<List<TransactionTemplate>> =
        transactionTemplateDao.getAll()

    override suspend fun archiveTemplate(templateId: Int): Int =
        transactionTemplateDao.archive(templateId)

    override suspend fun unarchiveTemplate(templateId: Int): Int =
        transactionTemplateDao.unarchive(templateId)
}
