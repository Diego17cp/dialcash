package com.dialcadev.dialcash.features.goals.di

import com.dialcadev.dialcash.features.goals.data.repositories.SavingGoalRepositoryImpl
import com.dialcadev.dialcash.features.goals.data.repositories.GoalContributionRepositoryImpl
import com.dialcadev.dialcash.features.goals.domain.repositories.SavingGoalRepository
import com.dialcadev.dialcash.features.goals.domain.repositories.GoalContributionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GoalModule {

    @Binds
    abstract fun bindSavingGoalRepository(
        impl: SavingGoalRepositoryImpl
    ): SavingGoalRepository
    
    @Binds
    abstract fun bindGoalContributionRepository(
        impl: GoalContributionRepositoryImpl
    ): GoalContributionRepository
}
