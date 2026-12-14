package com.dialcadev.dialcash.core.ui.icons.model

interface IconCatalog {
    val defaultKey: String
    val options: List<IconOption>
    
    fun contains(key: String): Boolean =
        options.any { it.key == key }
}