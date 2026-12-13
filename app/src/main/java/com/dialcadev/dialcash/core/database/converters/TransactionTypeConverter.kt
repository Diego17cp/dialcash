package com.dialcadev.dialcash.core.database.converters

import androidx.room.TypeConverter
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType

class TransactionTypeConverter {
    @TypeConverter
    fun toCode(value: TransactionType): String {
        return value.code
    }
    @TypeConverter
    fun fromCode(value: String): TransactionType {
        return TransactionType.fromCode(value)
    }
}