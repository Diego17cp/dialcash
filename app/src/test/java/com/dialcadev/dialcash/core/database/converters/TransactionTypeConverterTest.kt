
package com.dialcadev.dialcash.core.database.converters

import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTypeConverterTest {

    private val converter = TransactionTypeConverter()

    @Test
    fun `toCode serializes transaction types using canonical codes`() {
        assertEquals("income", converter.toCode(TransactionType.INCOME))
        assertEquals("expense", converter.toCode(TransactionType.EXPENSE))
        assertEquals("transfer", converter.toCode(TransactionType.TRANSFER))
    }

    @Test
    fun `fromCode deserializes valid transaction codes`() {
        assertEquals(TransactionType.INCOME, converter.fromCode("income"))
        assertEquals(TransactionType.EXPENSE, converter.fromCode("expense"))
        assertEquals(TransactionType.TRANSFER, converter.fromCode("transfer"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `fromCode rejects unknown transaction codes`() {
        converter.fromCode("unknown")
    }
}
