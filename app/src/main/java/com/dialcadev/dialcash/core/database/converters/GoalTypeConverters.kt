package com.dialcadev.dialcash.core.database.converters

import androidx.room.TypeConverter
import com.dialcadev.dialcash.features.goals.domain.models.GoalContributionType
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalStatus

class GoalTypeConverters {
    @TypeConverter
    fun savingGoalStatusToCode(value: SavingGoalStatus): String {
        return value.code
    }
    @TypeConverter
    fun codeToSavingGoalStatus(value: String): SavingGoalStatus {
        return SavingGoalStatus.fromCode(value)
    }
    @TypeConverter
    fun goalContributionTypeToCode(value: GoalContributionType): String {
        return value.code
    }

    @TypeConverter
    fun codeToGoalContributionType(value: String): GoalContributionType {
        return GoalContributionType.fromCode(value)
    }
}