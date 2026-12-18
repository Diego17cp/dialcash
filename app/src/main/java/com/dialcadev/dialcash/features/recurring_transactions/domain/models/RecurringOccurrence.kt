package com.dialcadev.dialcash.features.recurring_transactions.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import com.dialcadev.dialcash.features.transactions.domain.models.Transaction
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType

@Entity(
    tableName = "recurring_occurrences",
    foreignKeys = [
        ForeignKey(
            entity = RecurringRule::class,
            parentColumns = ["id"],
            childColumns = ["recurring_rule_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Transaction::class,
            parentColumns = ["id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["transfer_account_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ExpenseCategory::class,
            parentColumns = ["id"],
            childColumns = ["expense_category_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = IncomeSource::class,
            parentColumns = ["id"],
            childColumns = ["income_source_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(
            value = ["recurring_rule_id", "scheduled_date"],
            unique = true
        ),
        Index(value = ["transaction_id"], unique = true),
        Index(value = ["account_id"]),
        Index(value = ["transfer_account_id"]),
        Index(value = ["expense_category_id"]),
        Index(value = ["income_source_id"]),
        Index(value = ["status", "scheduled_date"]),
    ]
)
data class RecurringOccurrence(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "recurring_rule_id")
    val recurringRuleId: Int,

    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: Long,

    val name: String,
    val type: TransactionType, // "income" | "expense" | "transfer"
    val amount: Double,
    val description: String? = null,

    @ColumnInfo(name = "account_id")
    val accountId: Int? = null,

    @ColumnInfo(name = "transfer_account_id")
    val transferAccountId: Int? = null,

    @ColumnInfo(name = "expense_category_id")
    val expenseCategoryId: Int? = null,

    @ColumnInfo(name = "income_source_id")
    val incomeSourceId: Int? = null,

    @ColumnInfo(name = "transaction_id")
    val transactionId: Int? = null,

    val status: RecurringOccurrenceStatus = RecurringOccurrenceStatus.PENDING, // "pending" | "confirmed" | "skipped"

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null,

    @ColumnInfo(name = "resolved_at")
    val resolvedAt: String? = null
)
