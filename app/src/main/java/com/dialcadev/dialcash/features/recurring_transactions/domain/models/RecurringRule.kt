package com.dialcadev.dialcash.features.recurring_transactions.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recurring_rules",
    foreignKeys = [
        ForeignKey(
            entity = TransactionTemplate::class,
            parentColumns = ["id"],
            childColumns = ["template_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["template_id"]),
        Index(value = ["status", "start_date", "end_date"])
    ]
)
data class RecurringRule(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "template_id")
    val templateId: Int,

    val frequency: RecurrencyFrequency, // "daily" | "weekly" | "monthly" | "yearly"

    @ColumnInfo(name = "interval")
    val interval: Int = 1,

    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int? = null,

    @ColumnInfo(name = "month_day_policy")
    val monthDayPolicy: MonthDayPolicy = MonthDayPolicy.LAST_DAY, // "last_day" | "skip"

    @ColumnInfo(name = "start_date")
    val startDate: Long,

    @ColumnInfo(name = "end_date")
    val endDate: Long? = null,

    val status: RecurringRuleStatus = RecurringRuleStatus.ACTIVE, // "active" | "paused" | "cancelled"

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null,

    @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
    val updatedAt: String? = null
)
