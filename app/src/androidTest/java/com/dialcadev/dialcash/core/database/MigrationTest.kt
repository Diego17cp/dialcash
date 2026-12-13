package com.dialcadev.dialcash.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dialcadev.dialcash.core.database.migrations.MIGRATION_3_4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDB::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate3To4_preservesExistingDataAndValidatesSchema() {
        val databaseName = "migration-test"

        // 1. Crear una base de datos con el esquema v3.
        helper.createDatabase(databaseName, 3).apply {

            // 2. Insertar datos que ya existían antes de la migración.
            execSQL(
                """
                INSERT INTO accounts (id, name, type, balance)
                VALUES (1, 'Cash', 'cash', 1000.0)
                """.trimIndent()
            )

            execSQL(
                """
                INSERT INTO transactions (
                    id,
                    account_id,
                    type,
                    amount,
                    date,
                    description
                )
                VALUES (
                    1,
                    1,
                    'expense',
                    50.0,
                    1765584000000,
                    'Migration test'
                )
                """.trimIndent()
            )

            close()
        }

        // 3. Ejecutar la migración y validar el esquema contra 4.json.
        val db = helper.runMigrationsAndValidate(
            databaseName,
            4,
            true,
            MIGRATION_3_4
        )

        // 4. Comprobar que la cuenta sobrevivió.
        db.query(
            "SELECT name, balance FROM accounts WHERE id = 1"
        ).use { cursor ->
            assertEquals(true, cursor.moveToFirst())
            assertEquals("Cash", cursor.getString(0))
            assertEquals(1000.0, cursor.getDouble(1), 0.001)
        }

        // 5. Comprobar que la transacción sobrevivió.
        db.query(
            """
            SELECT account_id, type, amount, description,
                   expense_category_id, income_source_id, template_id
            FROM transactions
            WHERE id = 1
            """.trimIndent()
        ).use { cursor ->
            assertEquals(true, cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
            assertEquals("expense", cursor.getString(1))
            assertEquals(50.0, cursor.getDouble(2), 0.001)
            assertEquals("Migration test", cursor.getString(3))

            // Los campos nuevos deben quedar NULL en transacciones antiguas.
            assertFalse(cursor.getString(4) != null)
            assertFalse(cursor.getString(5) != null)
            assertFalse(cursor.getString(6) != null)
        }

        // 6. Comprobar que no existen referencias foráneas inválidas.
        db.query("PRAGMA foreign_key_check").use { cursor ->
            assertFalse(
                "La migración dejó referencias foráneas inválidas",
                cursor.moveToFirst()
            )
        }

        db.close()
    }
}
