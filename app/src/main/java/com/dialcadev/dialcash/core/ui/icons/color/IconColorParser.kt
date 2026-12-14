package com.dialcadev.dialcash.core.ui.icons.color

import androidx.compose.ui.graphics.Color

object IconColorParser {
    fun parse(value: String?): Color? {
        if (value == null) return null
        
        val normalized = value
            .trim()
            .removePrefix("#")
            .uppercase()
        
        return runCatching {
            when (normalized.length) {
                6 -> Color(
                    android.graphics.Color.parseColor("#$normalized")
                )
                8 -> Color(
                    android.graphics.Color.parseColor("#$normalized")
                )
                else -> null
            }
        }.getOrNull()
    }
}