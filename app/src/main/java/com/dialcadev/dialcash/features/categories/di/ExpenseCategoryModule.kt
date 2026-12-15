package com.dialcadev.dialcash.features.categories.di

import com.dialcadev.dialcash.features.categories.data.repositories.ExpenseCategoryRepositoryImpl
import com.dialcadev.dialcash.features.categories.domain.repositories.ExpenseCategoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ExpenseCategoryModule {
    @Binds
    abstract fun bindExpenseCategoryRepository(
        impl: ExpenseCategoryRepositoryImpl
    ): ExpenseCategoryRepository
}