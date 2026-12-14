package com.dialcadev.dialcash.features.goals.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dialcadev.dialcash.core.models.IconType

@Entity(tableName = "saving_goals")
data class SavingGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val description: String? = null,

    @ColumnInfo(name = "target_amount")
    val targetAmount: Double,

    @ColumnInfo(name="target_date")
    val targetDate: Long? = null,

    @ColumnInfo(name = "icon_type")
    val iconType: IconType, // "asset" | "emoji"

    @ColumnInfo(name = "icon_value")
    val iconValue: String,

    val color: String? = null,

    val status: SavingGoalStatus = SavingGoalStatus.ACTIVE, // "active" | "paused" | "cancelled" // completed state must be memory dynamic

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null,

    @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
    val updatedAt: String? = null
)
