package com.dialcadev.dialcash.core.ui.icons.renderer

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.dialcadev.dialcash.core.ui.icons.color.IconColorParser
import com.dialcadev.dialcash.core.models.IconType
import com.dialcadev.dialcash.core.ui.icons.resolver.IconAssetResolver
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape

@Composable
fun IconRenderer(
    iconType: IconType,
    iconValue: String,
    color: String?,
    fallbackAssetKey: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = 24.dp
) {
    val iconColor = IconColorParser.parse(color)
    val semanticsModifier = Modifier.semantics {
        this.contentDescription = contentDescription ?: when (iconType) {
            IconType.ASSET -> "Icon asset: $iconValue"
            IconType.EMOJI -> "Icon emoji: $iconValue"
        }
    }
    
    when (iconType) {
        IconType.ASSET -> {
            val drawableRes = IconAssetResolver.resolve(
                key = iconValue,
                fallbackKey = fallbackAssetKey
            )
            if (drawableRes != null) {
                AssetIcon(
                    drawableRes = drawableRes,
                    color = iconColor ?: LocalContentColor.current,
                    modifier = modifier
                        .size(size)
                        .then(semanticsModifier)
                )
            } else {
                IconPlaceholder(
                    modifier = modifier
                        .size(size)
                        .then(semanticsModifier)
                )
            }
        }
        
        IconType.EMOJI -> {
            if (iconValue.isNotBlank()) {
                val fontSize = with(LocalDensity.current) {
                    (size * 0.8f).toSp()
                }
                
                Box(
                    modifier = modifier
                        .size(size)
                        .background(
                            color = iconColor?.copy(alpha = 0.15f) ?: Color.Transparent,
                            shape = CircleShape
                        )
                        .then(semanticsModifier),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = iconValue,
                        fontSize = fontSize,
                        maxLines = 1,
                    )
                }
            } else {
                IconPlaceholder(
                    modifier = modifier
                        .size(size)
                        .then(semanticsModifier)
                )
            }
        }
    }
}

@Composable
private fun AssetIcon(
    @DrawableRes drawableRes: Int,
    color: Color,
    modifier: Modifier
) {
    Image(
        painter = painterResource(drawableRes),
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = modifier
    )
}

@Composable
private fun IconPlaceholder(
    modifier: Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}