package com.dialcadev.dialcash.features.incomes.di

import com.dialcadev.dialcash.features.incomes.data.repositories.IncomeSourceRepositoryImpl
import com.dialcadev.dialcash.features.incomes.domain.repositories.IncomeSourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class IncomeModule {

    @Binds
    abstract fun bindIncomeSourceRepository(
        impl: IncomeSourceRepositoryImpl
    ): IncomeSourceRepository
}
