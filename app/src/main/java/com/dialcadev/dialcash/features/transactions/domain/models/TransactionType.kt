package com.dialcadev.dialcash.features.transactions.domain.models

enum class TransactionType(val code: String) {
    INCOME("income"),
    EXPENSE("expense"),
    TRANSFER("transfer");

    companion object {
        fun fromCode(code: String): TransactionType {
            return entries.firstOrNull {
                it.code.equals(code, ignoreCase = true)
            } ?: throw IllegalArgumentException(
                "Unknown transaction type: $code"
            )
        }

        fun fromCodeOrNull(code: String?): TransactionType? {
            if (code.isNullOrBlank()) return null

            return entries.firstOrNull {
                it.code.equals(code, ignoreCase = true)
            }
        }
    }
}