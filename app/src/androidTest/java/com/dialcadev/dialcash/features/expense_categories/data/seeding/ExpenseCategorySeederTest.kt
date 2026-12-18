
package com.dialcadev.dialcash.features.expense_categories.data.seeding

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dialcadev.dialcash.core.database.AppDB
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseCategorySeederTest {

    @Test
    fun seed_insertsAllSystemCategories() {
        val database = createDatabase()

        try {
            val sqlite = database.openHelper.writableDatabase

            ExpenseCategorySeeder.seed(sqlite)

            assertEquals(
                ExpenseCategorySeedCatalog.categories.size,
                countCategories(sqlite)
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun seed_isIdempotent() {
        val database = createDatabase()

        try {
            val sqlite = database.openHelper.writableDatabase

            ExpenseCategorySeeder.seed(sqlite)
            ExpenseCategorySeeder.seed(sqlite)

            assertEquals(
                ExpenseCategorySeedCatalog.categories.size,
                countCategories(sqlite)
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun seed_doesNotOverwriteCustomizedOrArchivedCategories() {
        val database = createDatabase()

        try {
            val sqlite = database.openHelper.writableDatabase

            ExpenseCategorySeeder.seed(sqlite)

            sqlite.execSQL(
                """
                UPDATE expense_categories
                SET name = ?, color = ?, is_archived = 1
                WHERE system_key = ?
                """.trimIndent(),
                arrayOf(
                    "Transporte personalizado",
                    "#123456",
                    "transport"
                )
            )

            ExpenseCategorySeeder.seed(sqlite)

            sqlite.query(
                """
                SELECT name, color, is_archived
                FROM expense_categories
                WHERE system_key = 'transport'
                """.trimIndent()
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())

                assertEquals(
                    "Transporte personalizado",
                    cursor.getString(0)
                )

                assertEquals(
                    "#123456",
                    cursor.getString(1)
                )

                assertEquals(1, cursor.getInt(2))
            }

            assertEquals(
                ExpenseCategorySeedCatalog.categories.size,
                countCategories(sqlite)
            )
        } finally {
            database.close()
        }
    }

    private fun createDatabase(): AppDB {
        val context = ApplicationProvider.getApplicationContext<Context>()

        return Room.inMemoryDatabaseBuilder(
            context,
            AppDB::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    private fun countCategories(database: SupportSQLiteDatabase): Int {
        return database.query(
            "SELECT COUNT(*) FROM expense_categories"
        ).use { cursor ->
            check(cursor.moveToFirst())
            cursor.getInt(0)
        }
    }
}
