package com.dialcadev.dialcash.core.models

enum class IconType(val code: String) {
    ASSET("asset"),
    EMOJI("emoji");

    companion object {
        fun fromCode(code: String): IconType {
            return entries.firstOrNull {
                it.code.equals(code, ignoreCase = true)
            } ?: throw IllegalArgumentException("Unknown IconType code: $code")
        }
    }
}