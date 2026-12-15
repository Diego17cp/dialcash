package com.dialcadev.dialcash.features.recurring_transactions.di

import com.dialcadev.dialcash.features.recurring_transactions.data.repositories.RecurringRuleRepositoryImpl
import com.dialcadev.dialcash.features.recurring_transactions.data.repositories.RecurringOccurrenceRepositoryImpl
import com.dialcadev.dialcash.features.recurring_transactions.data.repositories.TransactionTemplateRepositoryImpl
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.RecurringRuleRepository
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.RecurringOccurrenceRepository
import com.dialcadev.dialcash.features.recurring_transactions.domain.repositories.TransactionTemplateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RecurringTransactionModule {

    @Binds
    abstract fun bindRecurringRuleRepository(
        impl: RecurringRuleRepositoryImpl
    ): RecurringRuleRepository

    @Binds
    abstract fun bindRecurringOccurrenceRepository(
        impl: RecurringOccurrenceRepositoryImpl
    ): RecurringOccurrenceRepository

    @Binds
    abstract fun bindTransactionTemplateRepository(
        impl: TransactionTemplateRepositoryImpl
    ): TransactionTemplateRepository
}