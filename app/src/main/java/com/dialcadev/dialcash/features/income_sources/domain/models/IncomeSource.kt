package com.dialcadev.dialcash.features.income_sources.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dialcadev.dialcash.core.models.IconType

@Entity(tableName = "income_sources")
data class IncomeSource (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,

    @ColumnInfo(name = "icon_type")
    val iconType: IconType, // "asset" | "emoji"

    @ColumnInfo(name = "icon_value")
    val iconValue: String,

    val color: String? = null,

    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: String? = null
)