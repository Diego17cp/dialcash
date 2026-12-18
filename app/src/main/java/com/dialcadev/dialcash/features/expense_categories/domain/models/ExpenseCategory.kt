package com.dialcadev.dialcash.features.expense_categories.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.dialcadev.dialcash.core.models.IconType

@Entity(
    tableName = "expense_categories",
    indices = [
        Index(value = ["system_key"], unique = true)
    ]
)
data class ExpenseCategory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,

    @ColumnInfo(name = "icon_type")
    val iconType: IconType, // "asset" | "emoji"

    @ColumnInfo(name = "icon_value")
    val iconValue: String,

    val color: String? = null,

    @ColumnInfo(name = "is_system")
    val isSystem: Boolean = false,

    @ColumnInfo(name = "system_key")
    val systemKey: String? = null,
    
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null
)