
package com.dialcadev.dialcash.features.transactions.domain.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class TransactionTypeTest {

    @Test
    fun `fromCode returns correct transaction types`() {
        assertEquals(TransactionType.INCOME, TransactionType.fromCode("income"))
        assertEquals(TransactionType.EXPENSE, TransactionType.fromCode("expense"))
        assertEquals(TransactionType.TRANSFER, TransactionType.fromCode("transfer"))
    }

    @Test
    fun `fromCode accepts uppercase codes`() {
        assertEquals(TransactionType.INCOME, TransactionType.fromCode("INCOME"))
        assertEquals(TransactionType.EXPENSE, TransactionType.fromCode("EXPENSE"))
        assertEquals(TransactionType.TRANSFER, TransactionType.fromCode("TRANSFER"))
    }

    @Test
    fun `fromCode rejects unknown codes`() {
        try {
            TransactionType.fromCode("unknown")
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // Expected
        }
    }

    @Test
    fun `fromCodeOrNull returns null for unknown or blank codes`() {
        assertNull(TransactionType.fromCodeOrNull("unknown"))
        assertNull(TransactionType.fromCodeOrNull(""))
        assertNull(TransactionType.fromCodeOrNull("   "))
        assertNull(TransactionType.fromCodeOrNull(null))
    }

    @Test
    fun `fromCodeOrNull accepts valid codes`() {
        assertEquals(TransactionType.INCOME, TransactionType.fromCodeOrNull("income"))
        assertEquals(TransactionType.EXPENSE, TransactionType.fromCodeOrNull("expense"))
        assertEquals(TransactionType.TRANSFER, TransactionType.fromCodeOrNull("transfer"))
    }
}
