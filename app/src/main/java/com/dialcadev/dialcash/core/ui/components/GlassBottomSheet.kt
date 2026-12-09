package com.dialcadev.dialcash.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.dialcadev.dialcash.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    showDragHandle: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    val surfaceColor = colorResource(id = R.color.surface)
    val tintColor = if (isDark) Color(0xFF121212) else Color(0xFFF6F8FA)
    val blurAlpha = if (isDark) 0.70f else 0.80f
    val fallbackBgColor = if (isDark) Color(0xFF161616).copy(alpha = 0.90f) else Color(0xFFFAFAFA).copy(alpha = 0.95f)

    val borderColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.12f)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = shape,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.40f),
        dragHandle = null,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    shadowElevation = 24f
                    spotShadowColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.18f)
                    ambientShadowColor = Color.Black.copy(alpha = if (isDark) 0.25f else 0.08f)
                    clip = true
                    this.shape = shape
                }
                .clip(shape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeEffect(
                            state = hazeState,
                            style = HazeStyle(
                                tint = HazeTint(tintColor.copy(alpha = blurAlpha)),
                                blurRadius = 25.dp,
                                noiseFactor = 0.02f
                            )
                        )
                    } else {
                        Modifier.background(fallbackBgColor, shape)
                    }
                )
                .border(
                    width = 0.5.dp,
                    color = borderColor,
                    shape = shape
                )
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                if (showDragHandle) {
                    GlassBottomSheetDragHandle()
                    Spacer(modifier = Modifier.height(16.dp))
                }
                content()
            }
        }
    }
}

@Composable
fun GlassBottomSheetDragHandle(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val handleColor = if (isDark) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(handleColor)
        )
    }
}