
package com.dialcadev.dialcash.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionTypeRoomTest {

    private lateinit var database: AppDB

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDB::class.java
        ).build()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun transactionType_isPersistedAndRestoredCorrectly() = runBlocking {
        val accountId = database.accountDao().insert(
            name = "Test account",
            type = "cash",
            balance = 1000.0
        ).toInt()

        val transactionTypes = listOf(
            TransactionType.INCOME,
            TransactionType.EXPENSE,
            TransactionType.TRANSFER
        )

        transactionTypes.forEachIndexed { index, expectedType ->
            val transactionId = database.transactionDao().insert(
                amount = 100.0,
                type = expectedType,
                description = "Test $expectedType",
                date = 1_000L + index,
                accountId = accountId,
                transferAccountId = null,
                relatedIncomeId = null
            ).toInt()

            assertTrue(transactionId > 0)

            val restoredTransaction =
                database.transactionDao().getTransactionById(transactionId)

            assertTrue(
                "Transaction $expectedType should exist",
                restoredTransaction != null
            )

            assertEquals(
                "Transaction type should be restored as $expectedType",
                expectedType,
                restoredTransaction?.type
            )
        }
    }
}
