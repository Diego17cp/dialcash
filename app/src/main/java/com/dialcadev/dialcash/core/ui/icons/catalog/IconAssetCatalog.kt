package com.dialcadev.dialcash.core.ui.icons.catalog

import androidx.annotation.DrawableRes
import com.dialcadev.dialcash.R

object IconAssetCatalog {
    private val assets: Map<String, Int> = mapOf(
        // "food" to R.drawable.ic_food,
        // "groceries" to R.drawable.ic_groceries,
        // "transport" to R.drawable.ic_transport,
    )
    
    @DrawableRes
    fun getDrawable(key: String): Int? = assets[key]
    fun contains(key: String): Boolean = assets.containsKey(key)
}