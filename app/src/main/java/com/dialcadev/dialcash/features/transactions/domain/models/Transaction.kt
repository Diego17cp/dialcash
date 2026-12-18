package com.dialcadev.dialcash.features.transactions.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate

@Entity(
    tableName = "transactions", foreignKeys = [
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = IncomeGroup::class,
            parentColumns = ["id"],
            childColumns = ["related_income_id"],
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
        ),
        ForeignKey(
            entity = TransactionTemplate::class,
            parentColumns = ["id"],
            childColumns = ["template_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["account_id"]),
        Index(value = ["related_income_id"]),
        Index(value = ["transfer_account_id"]),
        Index(value = ["expense_category_id"]),
        Index(value = ["income_source_id"]),
        Index(value = ["template_id"])
    ]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "account_id")
    val accountId: Int,
    val type: TransactionType, // "income" | "expense" | "transfer"
    val amount: Double,
    val date: Long = System.currentTimeMillis(), // Timestamp in milliseconds
    val description: String? = null,

    @ColumnInfo(name = "related_income_id")
    val relatedIncomeId: Int? = null, // For expenses linked to an income group

    @ColumnInfo(name = "transfer_account_id")
    val transferAccountId: Int? = null, // For transfers, the other account involved

    @ColumnInfo(name = "expense_category_id")
    val expenseCategoryId: Int? = null, // For expenses, the category associated

    @ColumnInfo(name = "income_source_id")
    val incomeSourceId: Int? = null, // For incomes, the source associated

    @ColumnInfo(name = "template_id")
    val templateId: Int? = null, // For recurring transactions, the associated template

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null
)