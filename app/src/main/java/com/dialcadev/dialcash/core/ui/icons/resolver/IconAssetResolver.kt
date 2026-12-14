package com.dialcadev.dialcash.core.ui.icons.resolver

import androidx.annotation.DrawableRes
import com.dialcadev.dialcash.core.ui.icons.catalog.IconAssetCatalog

object IconAssetResolver {
    @DrawableRes
    fun resolve(
        key: String,
        fallbackKey: String
    ): Int? {
        return IconAssetCatalog.getDrawable(key)
            ?: IconAssetCatalog.getDrawable(fallbackKey)
    }
}