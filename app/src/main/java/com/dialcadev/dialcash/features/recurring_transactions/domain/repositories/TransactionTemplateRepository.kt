package com.dialcadev.dialcash.features.recurring_transactions.domain.repositories

import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate
import kotlinx.coroutines.flow.Flow

interface TransactionTemplateRepository {

    suspend fun insertTemplate(template: TransactionTemplate): Long

    suspend fun updateTemplate(template: TransactionTemplate): Int

    suspend fun deleteTemplate(template: TransactionTemplate): Int

    suspend fun getTemplateById(templateId: Int): TransactionTemplate?

    fun getAllActiveTemplates(): Flow<List<TransactionTemplate>>

    fun getAllTemplates(): Flow<List<TransactionTemplate>>

    suspend fun archiveTemplate(templateId: Int): Int

    suspend fun unarchiveTemplate(templateId: Int): Int
}
