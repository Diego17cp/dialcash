package com.dialcadev.dialcash.core.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE expense_categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                icon_type TEXT NOT NULL,
                icon_value TEXT NOT NULL,
                color TEXT,
                is_system INTEGER NOT NULL,
                system_key TEXT,
                is_archived INTEGER NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_expense_categories_system_key
            ON expense_categories(system_key)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE income_sources (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                icon_type TEXT NOT NULL,
                icon_value TEXT NOT NULL,
                color TEXT,
                is_archived INTEGER NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE transaction_templates (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                default_amount REAL NOT NULL,
                description TEXT,
                account_id INTEGER,
                transfer_account_id INTEGER,
                expense_category_id INTEGER,
                income_source_id INTEGER,
                is_archived INTEGER NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP,
                
                FOREIGN KEY (account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                FOREIGN KEY (transfer_account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                FOREIGN KEY (expense_category_id)
                    REFERENCES expense_categories(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                FOREIGN KEY (income_source_id)
                    REFERENCES income_sources(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL
             )
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_transaction_templates_account_id
            ON transaction_templates(account_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_transaction_templates_transfer_account_id
            ON transaction_templates(transfer_account_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_transaction_templates_expense_category_id
            ON transaction_templates(expense_category_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_transaction_templates_income_source_id
            ON transaction_templates(income_source_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE transactions_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                account_id INTEGER NOT NULL,
                type TEXT NOT NULL,
                amount REAL NOT NULL,
                date INTEGER NOT NULL,
                description TEXT,
                related_income_id INTEGER,
                transfer_account_id INTEGER,
                expense_category_id INTEGER,
                income_source_id INTEGER,
                template_id INTEGER,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,

                FOREIGN KEY (account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE,

                FOREIGN KEY (related_income_id)
                    REFERENCES income_groups(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,

                FOREIGN KEY (transfer_account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,

                FOREIGN KEY (expense_category_id)
                    REFERENCES expense_categories(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,

                FOREIGN KEY (income_source_id)
                    REFERENCES income_sources(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                FOREIGN KEY (template_id)
                    REFERENCES transaction_templates(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL
            )
        """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO transactions_new (
                id,
                account_id,
                type,
                amount,
                date,
                description,
                related_income_id,
                transfer_account_id,
                created_at
            )
            SELECT
                id,
                account_id,
                type,
                amount,
                date,
                description,
                related_income_id,
                transfer_account_id,
                created_at
            FROM transactions
        """.trimIndent()
        )

        db.execSQL("DROP TABLE transactions")

        db.execSQL(
            """
            ALTER TABLE transactions_new
            RENAME TO transactions
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_account_id
            ON transactions(account_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_related_income_id
            ON transactions(related_income_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_transfer_account_id
            ON transactions(transfer_account_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_expense_category_id
            ON transactions(expense_category_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_income_source_id
            ON transactions(income_source_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_transactions_template_id
            ON transactions(template_id)
        """.trimIndent()
        )

        db.execSQL(
            """
                CREATE TABLE recurring_rules (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    template_id INTEGER NOT NULL,
                    frequency TEXT NOT NULL,
                    interval INTEGER NOT NULL,
                    day_of_month INTEGER,
                    month_day_policy TEXT NOT NULL,
                    start_date INTEGER NOT NULL,
                    end_date INTEGER,
                    status TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    updated_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    
                    FOREIGN KEY (template_id)
                    REFERENCES transaction_templates(id)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT
                )
            """.trimIndent()
        )
        db.execSQL(
            """
                CREATE INDEX index_recurring_rules_template_id
                ON recurring_rules(template_id)
            """.trimIndent()
        )
        db.execSQL(
            """
                CREATE INDEX index_recurring_rules_status_start_date_end_date
                ON recurring_rules(status, start_date, end_date)
            """.trimIndent()
        )

        db.execSQL(
            """
                CREATE TABLE recurring_rule_weekdays (
                    recurring_rule_id INTEGER NOT NULL,
                    weekday INTEGER NOT NULL,
                    
                    PRIMARY KEY (recurring_rule_id, weekday),
                    
                    FOREIGN KEY (recurring_rule_id)
                    REFERENCES recurring_rules(id)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
                )
            """.trimIndent()
        )

        db.execSQL(
            """
                CREATE TABLE recurring_occurrences (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    recurring_rule_id INTEGER NOT NULL,
                    scheduled_date INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    description TEXT,
                    account_id INTEGER,
                    transfer_account_id INTEGER,
                    expense_category_id INTEGER,
                    income_source_id INTEGER,
                    transaction_id INTEGER,
                    status TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    resolved_at TEXT,
                    
                    FOREIGN KEY (recurring_rule_id)
                    REFERENCES recurring_rules(id)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT,
                    
                    FOREIGN KEY (transaction_id)
                    REFERENCES transactions(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                    FOREIGN KEY (account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                    FOREIGN KEY (transfer_account_id)
                    REFERENCES accounts(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                    FOREIGN KEY (expense_category_id)
                    REFERENCES expense_categories(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL,
                    
                    FOREIGN KEY (income_source_id)
                    REFERENCES income_sources(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL
                )
                
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_recurring_occurrences_recurring_rule_id_scheduled_date
            ON recurring_occurrences(recurring_rule_id, scheduled_date)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_recurring_occurrences_transaction_id
            ON recurring_occurrences(transaction_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_recurring_occurrences_account_id
            ON recurring_occurrences(account_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_recurring_occurrences_transfer_account_id
            ON recurring_occurrences(transfer_account_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_recurring_occurrences_expense_category_id
            ON recurring_occurrences(expense_category_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_recurring_occurrences_income_source_id
            ON recurring_occurrences(income_source_id)
        """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX index_recurring_occurrences_status_scheduled_date
            ON recurring_occurrences(status, scheduled_date)
        """.trimIndent()
        )


        db.execSQL(
            """
            CREATE TABLE saving_goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                description TEXT,
                target_amount REAL NOT NULL,
                target_date INTEGER,
                icon_type TEXT NOT NULL,
                icon_value TEXT NOT NULL,
                color TEXT,
                status TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE goal_contributions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                goal_id INTEGER NOT NULL,
                transaction_id INTEGER,
                amount REAL NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                description TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,

                FOREIGN KEY (goal_id)
                    REFERENCES saving_goals(id)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE,

                FOREIGN KEY (transaction_id)
                    REFERENCES transactions(id)
                    ON UPDATE NO ACTION
                    ON DELETE SET_NULL
            )
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_goal_contributions_goal_id
            ON goal_contributions(goal_id)
        """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX index_goal_contributions_transaction_id
            ON goal_contributions(transaction_id)
        """.trimIndent()
        )
    }
}