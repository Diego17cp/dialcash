package com.dialcadev.dialcash.features.expense_categories.data.seeding

import androidx.sqlite.db.SupportSQLiteDatabase

object ExpenseCategorySeeder {
    private const val INSERT_CATEGORY = """
        INSERT OR IGNORE INTO expense_categories (
            name,
            icon_type,
            icon_value,
            color,
            is_system,
            system_key,
            is_archived
        )
        VALUES (?, ?, ?, ?, 1, ?, 0)
    """
    
    fun seed(database: SupportSQLiteDatabase) {
        database.beginTransaction()
        
        try {
            ExpenseCategorySeedCatalog.categories.forEach { seed ->
                database.execSQL(
                    INSERT_CATEGORY,
                    arrayOf(
                        seed.name,
                        seed.iconType.code,
                        seed.iconValue,
                        seed.color,
                        seed.key
                    )
                )
            }
            database.setTransactionSuccessful()
        } finally {
            database.endTransaction()
        }
    }
}