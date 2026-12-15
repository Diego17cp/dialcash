package com.dialcadev.dialcash.core.di

import android.content.Context
import com.dialcadev.dialcash.core.database.AppDB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDB {
        return AppDB.getInstance(context)
    }

    @Provides
    fun provideAccountDao(db: AppDB) = db.accountDao()

    @Provides
    fun provideTransactionDao(db: AppDB) = db.transactionDao()

    @Provides
    fun provideIncomeGroupDao(db: AppDB) = db.incomeGroupDao()

    @Provides
    fun provideCheckpointDao(db: AppDB) = db.checkpointDao()

    @Provides
    fun provideExpenseCategoryDao(db: AppDB) = db.expenseCategoryDao()

    @Provides
    fun provideIncomeSourceDao(db: AppDB) = db.incomeSourceDao()

    @Provides
    fun provideSavingGoalDao(db: AppDB) = db.savingGoalDao()

    @Provides
    fun provideGoalContributionDao(db: AppDB) = db.goalContributionDao()

    @Provides
    fun provideTransactionTemplateDao(db: AppDB) = db.transactionTemplateDao()

    @Provides
    fun provideRecurringRuleDao(db: AppDB) = db.recurringRuleDao()

    @Provides
    fun provideRecurringOccurrenceDao(db: AppDB) = db.recurringOccurrenceDao()
}