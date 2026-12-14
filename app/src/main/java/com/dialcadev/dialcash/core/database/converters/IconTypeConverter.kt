package com.dialcadev.dialcash.core.database.converters

import androidx.room.TypeConverter
import com.dialcadev.dialcash.core.models.IconType

class IconTypeConverter {
    @TypeConverter
    fun toCode(value: IconType): String {
        return value.code
    }

    @TypeConverter
    fun fromCode(code: String): IconType {
        return IconType.fromCode(code)
    }
}