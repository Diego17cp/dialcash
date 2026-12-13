package com.dialcadev.dialcash.features.recurring_transactions.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "recurring_rule_weekdays",
    primaryKeys = [
        "recurring_rule_id",
        "weekday"
    ],
    foreignKeys = [
        ForeignKey(
            entity = RecurringRule::class,
            parentColumns = ["id"],
            childColumns = ["recurring_rule_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
)
data class RecurringRuleWeekday(
    @ColumnInfo(name = "recurring_rule_id")
    val recurringRuleId: Int,

    val weekday: Int, // 1-7
)
