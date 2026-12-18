package com.dialcadev.dialcash.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dialcadev.dialcash.core.database.converters.GoalTypeConverters
import com.dialcadev.dialcash.core.database.converters.RecurringTransactionTypeConverters
import com.dialcadev.dialcash.core.database.converters.TransactionTypeConverter
import com.dialcadev.dialcash.core.database.converters.IconTypeConverter
import com.dialcadev.dialcash.core.database.migrations.MIGRATION_3_4
import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.transactions.domain.models.Transaction
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.checkpoints.domain.models.Checkpoint
import com.dialcadev.dialcash.features.accounts.data.dao.AccountDao
import com.dialcadev.dialcash.features.expense_categories.domain.models.ExpenseCategory
import com.dialcadev.dialcash.features.checkpoints.data.dao.CheckpointDao
import com.dialcadev.dialcash.features.goals.domain.models.GoalContribution
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoal
import com.dialcadev.dialcash.features.transactions.data.dao.TransactionDao
import com.dialcadev.dialcash.features.incomegroups.data.dao.IncomeGroupDao
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSource
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringOccurrence
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRule
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.RecurringRuleWeekday
import com.dialcadev.dialcash.features.recurring_transactions.domain.models.TransactionTemplate
import com.dialcadev.dialcash.features.expense_categories.data.seeding.ExpenseCategorySeeder
import com.dialcadev.dialcash.features.expense_categories.data.dao.ExpenseCategoryDao
import com.dialcadev.dialcash.features.goals.data.dao.GoalContributionDao
import com.dialcadev.dialcash.features.goals.data.dao.SavingGoalDao
import com.dialcadev.dialcash.features.income_sources.data.dao.IncomeSourceDao
import com.dialcadev.dialcash.features.recurring_transactions.data.dao.RecurringRuleDao
import com.dialcadev.dialcash.features.recurring_transactions.data.dao.RecurringOccurrenceDao
import com.dialcadev.dialcash.features.recurring_transactions.data.dao.TransactionTemplateDao

@Database(
    entities = [
        Account::class,
        Transaction::class,
        IncomeGroup::class,
        Checkpoint::class,
        ExpenseCategory::class,
        IncomeSource::class,
        GoalContribution::class,
        SavingGoal::class,
        TransactionTemplate::class,
        RecurringRule::class,
        RecurringRuleWeekday::class,
        RecurringOccurrence::class
    ],
    version = 4,
    exportSchema = true
)

@TypeConverters(
    TransactionTypeConverter::class,
    GoalTypeConverters::class,
    RecurringTransactionTypeConverters::class,
    IconTypeConverter::class
)

abstract class AppDB : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun incomeGroupDao(): IncomeGroupDao
    abstract fun checkpointDao(): CheckpointDao
    abstract fun expenseCategoryDao(): ExpenseCategoryDao
    abstract fun incomeSourceDao(): IncomeSourceDao
    abstract fun savingGoalDao(): SavingGoalDao
    abstract fun goalContributionDao(): GoalContributionDao
    abstract fun transactionTemplateDao(): TransactionTemplateDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun recurringOccurrenceDao(): RecurringOccurrenceDao

    companion object {
        private val DATABASE_CALLBACK = object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                ExpenseCategorySeeder.seed(db)
            }
        }
        @Volatile
        private var INSTANCE: AppDB? = null
        fun getInstance(context: Context): AppDB {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDB::class.java,
                    "dialcash_db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .addCallback(DATABASE_CALLBACK)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}